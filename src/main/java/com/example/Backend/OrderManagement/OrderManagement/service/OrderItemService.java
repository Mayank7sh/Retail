package com.example.Backend.OrderManagement.OrderManagement.service;

import com.example.Backend.OrderManagement.InventoryandWarehouse.model.Inventory;
import com.example.Backend.OrderManagement.InventoryandWarehouse.repository.InventoryRepository;
import com.example.Backend.OrderManagement.OrderManagement.model.Order;
import com.example.Backend.OrderManagement.OrderManagement.model.OrderItem;
import com.example.Backend.OrderManagement.OrderManagement.repository.OrderItemRepository;
import com.example.Backend.OrderManagement.OrderManagement.repository.OrderRepository;
import com.example.Backend.PromotionAndDiscount.promotion.model.LoyaltyAccount;
import com.example.Backend.PromotionAndDiscount.promotion.service.LoyaltyService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class OrderItemService implements OrderItemServiceInt {

    private final InventoryRepository invent;
    private final OrderItemRepository repo;
    private final OrderRepository orderRepository;
    private final LoyaltyService loyaltyService;

    public OrderItemService(InventoryRepository invent, OrderItemRepository repo, OrderRepository orderRepository, LoyaltyService loyaltyService) {
        this.invent = invent;
        this.repo = repo;
        this.orderRepository = orderRepository;
        this.loyaltyService = loyaltyService;
    }

    public OrderItem createOrderItem(OrderItem item) {
        Order order = orderRepository.findById(item.getOrder().getOrderId())
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (order.getShipment() != null) {
            throw new RuntimeException("Cannot add items after shipment is created");
        }

        item.setOrder(order);
        item.setLineTotal(item.getQuantity() * item.getUnitPrice());
        OrderItem savedItem = repo.save(item);

        // Deduct inventory
        Inventory inventory = findInventory(item.getProductVariantId());
        if (inventory.getQuantityOnHand() < item.getQuantity()) {
            throw new RuntimeException("Insufficient stock");
        }
        inventory.setQuantityOnHand(inventory.getQuantityOnHand() - item.getQuantity());
        invent.save(inventory);

        recalculateOrderTotal(order);
        return savedItem;
    }

    public List<OrderItem> getAllOrderItems() {
        return repo.findAll();
    }

    public OrderItem getOrderItemById(Long id) {
        return repo.findById(id).orElseThrow(() -> new RuntimeException("OrderItem not found"));
    }

    /**
     * Updates an order item. Recalculates lineTotal from the new qty × price,
     * adjusts inventory for the quantity delta, and refreshes the order total.
     */
    public OrderItem updateOrderItem(Long id, OrderItem item) {
        OrderItem existing = getOrderItemById(id);
        int oldQty = existing.getQuantity();
        int newQty = item.getQuantity();
        int delta  = newQty - oldQty;          // positive = need more stock, negative = release stock

        if (delta > 0) {
            Inventory inventory = findInventory(existing.getProductVariantId());
            if (inventory.getQuantityOnHand() < delta) {
                throw new RuntimeException("Insufficient stock for quantity increase");
            }
            inventory.setQuantityOnHand(inventory.getQuantityOnHand() - delta);
            invent.save(inventory);
        } else if (delta < 0) {
            Inventory inventory = findInventory(existing.getProductVariantId());
            inventory.setQuantityOnHand(inventory.getQuantityOnHand() + Math.abs(delta));
            invent.save(inventory);
        }

        item.setOrderItemId(id);
        item.setOrder(existing.getOrder());
        item.setLineTotal(newQty * item.getUnitPrice());      // recalculate line total
        OrderItem savedItem = repo.save(item);

        recalculateOrderTotal(existing.getOrder());
        return savedItem;
    }

    /**
     * Deletes an order item, restocks its inventory, and refreshes the order total.
     */
    public void deleteOrderItem(Long id) {
        OrderItem item = getOrderItemById(id);
        Order order = item.getOrder();

        // Restock inventory
        try {
            Inventory inventory = findInventory(item.getProductVariantId());
            inventory.setQuantityOnHand(inventory.getQuantityOnHand() + item.getQuantity());
            invent.save(inventory);
        } catch (RuntimeException e) {
            // Inventory record missing — log and continue with deletion
        }

        repo.deleteById(id);
        recalculateOrderTotal(order);
    }

    public List<OrderItem> getItemsByOrderId(Long orderId) {
        return repo.findByOrderOrderId(orderId);
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private Inventory findInventory(Long variantId) {
        return invent.findByProductVariant_VariantId(variantId)
                .stream().findFirst()
                .orElseThrow(() -> new RuntimeException("Inventory not found for variant: " + variantId));
    }

    /**
     * Recalculates the order subtotal, applies the customer's tier-based discount,
     * and saves the order. Called after any item create / update / delete.
     */
    private void recalculateOrderTotal(Order order) {
        double subtotal = repo.findByOrderOrderId(order.getOrderId())
                .stream().mapToDouble(OrderItem::getLineTotal).sum();

        double discountPercent = 0.0;
        Optional<LoyaltyAccount> loyaltyOpt =
                loyaltyService.findAccount(order.getCustomer().getId());
        if (loyaltyOpt.isPresent()) {
            discountPercent = loyaltyService.getTierDiscountPercent(
                    loyaltyOpt.get().getTierLevel());
        }

        double discountAmount = subtotal * discountPercent / 100.0;
        order.setDiscountApplied(discountAmount);
        order.setTotalAmount(subtotal - discountAmount);
        orderRepository.save(order);
    }
}
