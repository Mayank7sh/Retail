package com.example.Backend.OrderManagement.OrderManagement.service;

import com.example.Backend.NotificationRetailAnalysis.Notifications.Repo.NotificationRepo;
import com.example.Backend.OrderManagement.InventoryandWarehouse.model.Inventory;
import com.example.Backend.OrderManagement.InventoryandWarehouse.repository.InventoryRepository;
import com.example.Backend.OrderManagement.OrderManagement.enums.OrderStatus;
import com.example.Backend.OrderManagement.OrderManagement.model.Order;
import com.example.Backend.OrderManagement.OrderManagement.model.OrderItem;
import com.example.Backend.OrderManagement.OrderManagement.repository.OrderItemRepository;
import com.example.Backend.OrderManagement.OrderManagement.repository.OrderRepository;
import com.example.Backend.PromotionAndDiscount.promotion.service.LoyaltyService;
import com.example.Backend.NotificationRetailAnalysis.Notifications.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import com.example.Backend.UserIdentity.repository.UserRepository;
import com.example.Backend.UserIdentity.model.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderService implements OrderServiceInt {

    private static final Logger logger = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository repository;
    private final OrderItemRepository orderItemRepository;
    private final InventoryRepository inventoryRepository;
    private final LoyaltyService loyaltyService;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public OrderService(OrderRepository repository,
                        OrderItemRepository orderItemRepository,
                        InventoryRepository inventoryRepository,
                        LoyaltyService loyaltyService,
                        UserRepository userRepository,
                        NotificationService notificationService) {
        this.repository = repository;
        this.orderItemRepository = orderItemRepository;
        this.inventoryRepository = inventoryRepository;
        this.loyaltyService = loyaltyService;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    @Value("${loyalty.points.per.rupee:0.1}")
    private double pointsPerRupee;

    public Order createOrder(Order order) {
        return repository.save(order);
    }

    public List<Order> getAllOrders() {
        return repository.findAll();
    }

    public Order getOrderById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
    }

    public Order updateOrder(Long id, Order order) {
        Order existing = getOrderById(id);
        order.setOrderId(existing.getOrderId());
        return repository.save(order);
    }

    /**
     * Updates the order status with two automatic side-effects:
     *
     * <ul>
     *   <li><b>DELIVERED</b> — awards loyalty points to the customer
     *       (total × loyalty.points.per.rupee). If no loyalty account exists, silently skipped.</li>
     *   <li><b>CANCELLED</b> — restocks inventory for every item in the order
     *       (only if the order was not already Delivered, since delivered items are with the customer).
     *       Use the Returns flow to handle post-delivery reversals.</li>
     * </ul>
     */
    public Order updateOrderStatus(Long id, OrderStatus status) {
        Order order = getOrderById(id);
        OrderStatus previousStatus = order.getStatus();
        // Send notification only when status actually changes
        if (previousStatus == null || !previousStatus.equals(status)) {
            try {
                String msg = null;
                if (status == OrderStatus.Pending) msg = "Your order is pending.";
                else if (status == OrderStatus.Confirmed) msg = "Your order is confirmed.";
                else if (status == OrderStatus.Packed) msg = "Your order is packed.";
                else if (status == OrderStatus.Shipped) msg = "Your order has been shipped.";
                else if (status == OrderStatus.Delivered) msg = "Your order has been delivered.";
                else if (status == OrderStatus.Cancelled) msg = "Your order has been cancelled.";

                if (msg != null && order.getCustomer() != null) {
                    notificationService.sendNotification(order.getCustomer(), msg);
                    logger.info("Sent notification to customer {}: {}", order.getCustomer().getId(), msg);
                }
            } catch (Exception e) {
                logger.warn("Failed to send order status notification for order {}: {}", id, e.getMessage());
            }
        }

        order.setStatus(status);
        Order saved = repository.save(order);

        // ── Auto-award loyalty points on delivery ─────────────────────────
        if (status == OrderStatus.Delivered
                && order.getTotalAmount() != null
                && order.getTotalAmount() > 0) {

            int pointsEarned = (int)(order.getTotalAmount() * pointsPerRupee);
            if (pointsEarned > 0) {
                try {
                    loyaltyService.addPoints(order.getCustomer().getId(), pointsEarned);
                    logger.info("Awarded {} loyalty points to customer {} for order {}",
                            pointsEarned, order.getCustomer().getId(), id);
                } catch (RuntimeException e) {
                    logger.debug("No loyalty account for customer {} — skipping points award",
                            order.getCustomer().getId());
                }
            }
        }

        // ── Auto-restock inventory when order is cancelled ────────────────
        if (status == OrderStatus.Cancelled
                && previousStatus != OrderStatus.Delivered) {

            List<OrderItem> items = orderItemRepository.findByOrderOrderId(id);
            for (OrderItem item : items) {
                try {
                    List<Inventory> inventoryList = inventoryRepository
                            .findByProductVariant_VariantId(item.getProductVariantId());
                    if (!inventoryList.isEmpty()) {
                        Inventory inventory = inventoryList.get(0);
                        inventory.setQuantityOnHand(
                                inventory.getQuantityOnHand() + item.getQuantity());
                        inventoryRepository.save(inventory);
                        logger.info("Restocked {} units of variant {} for cancelled order {}",
                                item.getQuantity(), item.getProductVariantId(), id);
                    }
                } catch (Exception e) {
                    logger.error("Failed to restock variant {} on cancel: {}",
                            item.getProductVariantId(), e.getMessage());
                }
            }
        }

        return saved;
    }

    public void deleteOrder(Long id) {
        repository.deleteById(id);
    }

    public List<Order> getOrdersByCustomer(Integer customerId) {
        // Owner check: allow if requester is the same customer or has Admin role
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new SecurityException("Unauthenticated");
        }

        // If admin, allow
        if (auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_Admin"))) {
            return repository.findByCustomer_Id(customerId);
        }

        // Auth principal contains email (see JwtAuthFilter)
        String principal = (auth.getPrincipal() instanceof String) ? (String)auth.getPrincipal() : null;
        if (principal != null) {
            // find user by email and compare id
            User u = userRepository.findByEmail(principal).orElse(null);
            if (u != null && u.getId() != null && u.getId().equals(customerId)) {
                return repository.findByCustomer_Id(customerId);
            }
        }

        throw new SecurityException("Forbidden: not owner or admin");
    }

    public List<Order> getOrdersByStatus(String status) {
        return repository.findByStatus(status);
    }
}
