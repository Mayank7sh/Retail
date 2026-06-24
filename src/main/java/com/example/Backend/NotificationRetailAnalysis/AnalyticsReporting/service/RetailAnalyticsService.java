package com.example.Backend.NotificationRetailAnalysis.AnalyticsReporting.service;

import com.example.Backend.NotificationRetailAnalysis.AnalyticsReporting.model.RetailAnalytics;
import com.example.Backend.NotificationRetailAnalysis.AnalyticsReporting.repository.RetailAnalyticsRepository;
import com.example.Backend.OrderManagement.InventoryandWarehouse.repository.InventoryRepository;
import com.example.Backend.OrderManagement.OrderManagement.model.Order;
import com.example.Backend.OrderManagement.OrderManagement.model.OrderItem;
import com.example.Backend.OrderManagement.OrderManagement.enums.OrderItemStatus;
import com.example.Backend.OrderManagement.OrderManagement.repository.OrderRepository;
import com.example.Backend.OrderManagement.OrderManagement.repository.OrderItemRepository;
import com.example.Backend.ProductCatalog.model.Category;
import com.example.Backend.ProductCatalog.model.Product;
import com.example.Backend.ProductCatalog.model.ProductVariant;
import com.example.Backend.ProductCatalog.repository.CategoryRepository;
import com.example.Backend.ProductCatalog.repository.ProductRepository;
import com.example.Backend.ProductCatalog.repository.ProductVariantRepository;
import com.example.Backend.PromotionAndDiscount.returns.repository.ReturnRequestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class RetailAnalyticsService {

    @Autowired
    private RetailAnalyticsRepository repo;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private ReturnRequestRepository returnRequestRepository;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductVariantRepository productVariantRepository;

    public RetailAnalytics generateReport(String scope, String name) {

        BigDecimal oRevenue = BigDecimal.ZERO;
        long oCount = 0;
        int rCount = 0;
        int totalStock = 0;

        scope = scope.toLowerCase();

        boolean isValidChannel = scope.equals("channel") &&
                ("Online".equals(name) || "InStore".equals(name) || "App".equals(name));
        boolean isValidStore = scope.equals("store");
        boolean isValidCategory = scope.equals("category");

        List<Order> orders;

        if (isValidChannel) {
            orders = orderRepository.findAll().stream()
                    .filter(o -> o.getChannel() != null && o.getChannel().name().equals(name))
                    .toList();
        } else {
            orders = orderRepository.findAll();
        }

        if (isValidCategory && name != null) {
            Category category = categoryRepository.findAll().stream()
                    .filter(c -> c.getCategoryName().equals(name))
                    .findFirst().orElseThrow(() -> new RuntimeException("Category not found"));

            List<Product> products = productRepository.findByCategory_CategoryId(category.getCategoryId());
            for (Product p : products) {
                List<ProductVariant> variants = productVariantRepository.findByProduct_ProductId(p.getProductId());
                for (ProductVariant pv : variants) {
                    totalStock += inventoryRepository.findByProductVariant_VariantId(pv.getVariantId())
                            .stream().mapToInt(i -> i.getQuantityOnHand()).sum();
                    List<OrderItem> items = orderItemRepository.findAll().stream()
                            .filter(oi -> oi.getProductVariantId().equals(pv.getVariantId()))
                            .toList();
                    for (OrderItem oi : items) {
                        if (oi.getStatus() == OrderItemStatus.Confirmed || oi.getStatus() == OrderItemStatus.Ordered) {
                            oRevenue = oRevenue.add(BigDecimal.valueOf(oi.getLineTotal()));
                            oCount++;
                        }
                        if (oi.getStatus() == OrderItemStatus.Returned) {
                            rCount++;
                        }
                    }
                }
            }
        } else {
            for (Order o : orders) {
                List<OrderItem> items = orderItemRepository.findByOrderOrderId(o.getOrderId());
                for (OrderItem oi : items) {
                    oRevenue = oRevenue.add(BigDecimal.valueOf(oi.getLineTotal()));
                    oCount++;
                }
            }
            rCount = returnRequestRepository.findAll().size();
            totalStock = inventoryRepository.findAll().stream()
                    .mapToInt(i -> i.getQuantityOnHand()).sum();
        }

        BigDecimal aov = oCount > 0 ? oRevenue.divide(BigDecimal.valueOf(oCount), 2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
        BigDecimal returnRate = oCount > 0 ? BigDecimal.valueOf(rCount * 100.0 / oCount) : BigDecimal.ZERO;
        BigDecimal stockTurnover = totalStock > 0 ? oRevenue.divide(BigDecimal.valueOf(totalStock), 2, RoundingMode.HALF_UP) : BigDecimal.ZERO;

        RetailAnalytics ra = new RetailAnalytics();
        if (isValidChannel) ra.setScope(RetailAnalytics.Scope.CHANNEL);
        else if (isValidStore) ra.setScope(RetailAnalytics.Scope.STORE);
        else if (isValidCategory) ra.setScope(RetailAnalytics.Scope.CATEGORY);
        else ra.setScope(RetailAnalytics.Scope.PERIOD);

        RetailAnalytics.ReportMetrics metrics = new RetailAnalytics.ReportMetrics();
        metrics.setAvgOrderValue(aov);
        metrics.setOrderCount((int) oCount);
        metrics.setReturnRate(returnRate);
        metrics.setRevenue(oRevenue);
        metrics.setStockTurnover(stockTurnover);
        ra.setMetrics(metrics);

        return repo.save(ra);
    }

    public RetailAnalytics generateReportByPeriod(String scope, String start, String end) {

        BigDecimal oRevenue = BigDecimal.ZERO;
        long oCount = 0;
        int rCount = 0;
        int totalStock = 0;

        boolean isValidPeriod = scope.equalsIgnoreCase("period");

        if (isValidPeriod) {

            java.time.LocalDate startDate = java.time.LocalDate.parse(start);
            java.time.LocalDate endDate = java.time.LocalDate.parse(end);

            java.time.LocalDateTime startTime = startDate.atStartOfDay();
            java.time.LocalDateTime endTime = endDate.atTime(23, 59, 59);


            List<Order> orders =
                    orderRepository.findByOrderDateBetween(startTime, endTime);

            for (Order o : orders) {
                List<OrderItem> items = orderItemRepository.findByOrderOrderId(o.getOrderId());

                for (OrderItem oi : items) {


                    if (oi.getStatus() == OrderItemStatus.Confirmed ||
                            oi.getStatus() == OrderItemStatus.Ordered) {

                        oRevenue = oRevenue.add(BigDecimal.valueOf(oi.getLineTotal()));
                        oCount++;
                    }

                    if (oi.getStatus() == OrderItemStatus.Returned) {
                        rCount++;
                    }
                }
            }


            totalStock = inventoryRepository.findAll().stream()
                    .mapToInt(i -> i.getQuantityOnHand())
                    .sum();


            BigDecimal aov = oCount > 0
                    ? oRevenue.divide(BigDecimal.valueOf(oCount), 2, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;

            BigDecimal returnRate = oCount > 0
                    ? BigDecimal.valueOf(rCount * 100.0 / oCount)
                    : BigDecimal.ZERO;

            BigDecimal stockTurnover = totalStock > 0
                    ? oRevenue.divide(BigDecimal.valueOf(totalStock), 2, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;


            RetailAnalytics ra = new RetailAnalytics();
            ra.setScope(RetailAnalytics.Scope.PERIOD);

            RetailAnalytics.ReportMetrics metrics = new RetailAnalytics.ReportMetrics();
            metrics.setAvgOrderValue(aov);
            metrics.setOrderCount((int) oCount);
            metrics.setReturnRate(returnRate);
            metrics.setRevenue(oRevenue);
            metrics.setStockTurnover(stockTurnover);

            ra.setMetrics(metrics);

            return repo.save(ra);
        }


        throw new RuntimeException("Invalid scope for period report");
    }
}
