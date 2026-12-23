package com.zosh.service.impl;

import com.zosh.domain.UserRole;
import com.zosh.modal.Order;
import com.zosh.payload.StoreAnalysis.*;
import com.zosh.repository.*;
import com.zosh.service.StoreAnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StoreAnalyticsServiceImpl implements StoreAnalyticsService {

    private final BranchRepository branchRepository;
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final RefundRepository refundRepository;
    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;

    @Override
    public StoreOverviewDTO getStoreOverview(Long storeAdminId) {
        List<UserRole> roles = new ArrayList<>();
        roles.add(UserRole.ROLE_STORE_MANAGER);
        roles.add(UserRole.ROLE_CUSTOMER);
        roles.add(UserRole.ROLE_BRANCH_CASHIER);
        roles.add(UserRole.ROLE_BRANCH_MANAGER);

        return StoreOverviewDTO.builder()
                .totalBranches(branchRepository.countByStoreAdminId(storeAdminId))
                .totalSales(orderRepository.sumTotalSalesByStoreAdmin(storeAdminId).orElse(Double.valueOf(0)))
                .totalOrders(orderRepository.countByStoreAdminId(storeAdminId))
                .totalEmployees(userRepository.countByStoreAdminIdAndRoles(storeAdminId,roles))
                .totalCustomers(customerRepository.countByStoreAdminId(storeAdminId))
                .totalRefunds(refundRepository.countByStoreAdminId(storeAdminId))
                .totalProducts(productRepository.countByStoreAdminId(storeAdminId))
//                .topBranchName(branchRepository.findTopBranchBySales(storeAdminId))
                .build();
    }

    @Override
    public TimeSeriesDataDTO getSalesTrends(Long storeAdminId, String period) {
        LocalDateTime end = LocalDateTime.now();
        LocalDateTime start;
        List<TimeSeriesPointDTO> points = new ArrayList<>();

        if ("daily".equalsIgnoreCase(period)) {
            // Last 7 days
            start = end.minusDays(6);
            points = getDailySalesGraph(storeAdminId);
        } else if ("weekly".equalsIgnoreCase(period)) {
            // Last 12 weeks - group by week starting Monday
            start = end.minusWeeks(12);
            List<Order> orders = orderRepository.findAllByStoreAdminAndCreatedAtBetween(storeAdminId, start, end);
            
            // Group by week (Monday of each week)
            Map<LocalDateTime, Double> weeklyGrouped = new java.util.LinkedHashMap<>();
            for (Order order : orders) {
                // Get Monday of the week
                LocalDateTime monday = order.getCreatedAt().toLocalDate()
                        .minusDays(order.getCreatedAt().getDayOfWeek().getValue() - 1)
                        .atStartOfDay();
                weeklyGrouped.merge(monday, 
                    order.getTotalAmount() != null ? order.getTotalAmount().doubleValue() : 0.0, 
                    Double::sum);
            }
            
            points = weeklyGrouped.entrySet().stream()
                    .sorted(Map.Entry.comparingByKey())
                    .map(entry -> TimeSeriesPointDTO.builder()
                            .date(entry.getKey())
                            .totalAmount(entry.getValue())
                            .build())
                    .collect(Collectors.toList());
            
            System.out.println("📊 Weekly trends - Orders: " + orders.size() + ", Weeks: " + points.size());
        } else if ("monthly".equalsIgnoreCase(period)) {
            // Last 12 months
            start = end.minusMonths(12);
            points = getMonthlySalesGraph(storeAdminId);
            System.out.println("📊 Monthly trends - Points: " + points.size());
        }

        System.out.println("📊 Sales trends for period: " + period + " - Data points: " + points.size());
        return TimeSeriesDataDTO.builder()
                .period(period)
                .points(points)
                .build();
    }

    @Override
    public List<TimeSeriesPointDTO> getMonthlySalesGraph(Long storeAdminId) {
        LocalDateTime end = LocalDateTime.now();
        LocalDateTime start = end.minusDays(365);

        List<Order> orders = orderRepository.findAllByStoreAdminAndCreatedAtBetween(storeAdminId, start, end);

        Map<YearMonth, Double> grouped = orders.stream()
                .collect(Collectors.groupingBy(
                        order -> YearMonth.from(order.getCreatedAt()),  // Group by Year-Month
                        Collectors.summingDouble(order ->
                                order.getTotalAmount() != null ? order.getTotalAmount().doubleValue() : 0.0
                        )
                ));

        List<TimeSeriesPointDTO> result = grouped.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> TimeSeriesPointDTO.builder()
                        .date(entry.getKey().atDay(1).atStartOfDay())
                        .totalAmount(entry.getValue())
                        .build())
                .collect(Collectors.toList());
        
        System.out.println("📊 Monthly sales - Total orders: " + orders.size() + ", Months: " + result.size());
        return result;
    }

    @Override
    public List<TimeSeriesPointDTO> getDailySalesGraph(Long storeAdminId) {
//        return null;
        LocalDateTime end = LocalDateTime.now();
        LocalDateTime start = end.minusDays(6);
        List<TimeSeriesPointDTO> result = orderRepository.getDailySales(storeAdminId, start, end);
        System.out.println("📊 Daily sales - Data points: " + result.size());
        return result;
    }

    @Override
    public List<CategorySalesDTO> getSalesByCategory(Long storeAdminId) {
        return productRepository.getSalesGroupedByCategory(storeAdminId);
    }

    @Override
    public List<PaymentInsightDTO> getSalesByPaymentMethod(Long storeAdminId) {
        return orderRepository.getSalesByPaymentMethod(storeAdminId);
    }

    @Override
    public List<BranchSalesDTO> getSalesByBranch(Long storeAdminId) {
        return orderRepository.getSalesByBranch(storeAdminId);
    }

    @Override
    public List<PaymentInsightDTO> getPaymentBreakdown(Long storeAdminId) {
        return orderRepository.getSalesByPaymentMethod(storeAdminId);
    }

    @Override
    public BranchPerformanceDTO getBranchPerformance(Long storeAdminId) {
        return BranchPerformanceDTO.builder()
                .branchSales(orderRepository.getSalesByBranch(storeAdminId))
                .newBranchesThisMonth(branchRepository.countNewBranchesThisMonth(storeAdminId))
//                .topBranch(branchRepository.findTopBranchBySales(storeAdminId))
                .build();
    }

    @Override
    public StoreAlertDTO getStoreAlerts(Long storeAdminId) {
        LocalDateTime sevenDaysAgo = LocalDateTime.now().minusDays(7);
        userRepository.findInactiveCashiers(storeAdminId, sevenDaysAgo);

        return StoreAlertDTO.builder()
                .lowStockAlerts(productRepository.findLowStockProducts(storeAdminId))
                .noSalesToday(branchRepository.findBranchesWithNoSalesToday(storeAdminId))
                .refundSpikeAlerts(refundRepository.findRefundSpikes(storeAdminId))
                .inactiveCashiers(userRepository.findInactiveCashiers(storeAdminId, sevenDaysAgo))
                .build();
    }
}
