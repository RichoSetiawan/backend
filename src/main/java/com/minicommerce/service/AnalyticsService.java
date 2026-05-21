package com.minicommerce.service;

import com.minicommerce.dto.AnalyticsSummaryResponse;
import com.minicommerce.dto.DailySalesResponse;
import com.minicommerce.entity.SalesSummary;
import com.minicommerce.repository.OrderRepository;
import com.minicommerce.repository.SalesSummaryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final OrderRepository orderRepository;
    private final SalesSummaryRepository summaryRepository;

    public AnalyticsSummaryResponse getSummary() {
        AnalyticsSummaryResponse res = new AnalyticsSummaryResponse();
        BigDecimal revenue = orderRepository.sumTotalRevenue();
        res.setTotalRevenue(revenue != null ? revenue : BigDecimal.ZERO);
        res.setTotalOrders(orderRepository.countAllOrders());
        res.setTopProduct(getTopProduct());
        return res;
    }

    public List<DailySalesResponse> getDailySales() {
        return summaryRepository.findTop30ByOrderByDateDesc().stream()
                .map(s -> {
                    DailySalesResponse res = new DailySalesResponse();
                    res.setDate(s.getDate());
                    res.setRevenue(s.getTotalRevenue());
                    return res;
                })
                .collect(Collectors.toList());
    }

    public String getTopProduct() {
        List<String> tops = orderRepository.findTopProductNames();
        return (tops != null && !tops.isEmpty()) ? tops.get(0) : null;
    }

    /**
     * OLAP aggregation — triggered after every completed order.
     */
    @Transactional
    public void refreshDailySummary() {
        List<Object[]> rawData = orderRepository.findDailySales();
        String topProduct = getTopProduct();

        for (Object[] row : rawData) {
            LocalDate date = ((Date) row[0]).toLocalDate();
            BigDecimal revenue = new BigDecimal(row[1].toString());

            SalesSummary summary = summaryRepository.findByDate(date)
                    .orElse(SalesSummary.builder().date(date).build());

            summary.setTotalRevenue(revenue);
            summary.setTopProduct(topProduct);

            long count = orderRepository.findByDateRange(
                    date.atStartOfDay(),
                    date.plusDays(1).atStartOfDay()
            ).size();
            summary.setTotalOrders((int) count);

            summaryRepository.save(summary);
        }
    }
}
