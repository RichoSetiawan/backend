package com.minicommerce.dto;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class AnalyticsSummaryResponse {
    private BigDecimal totalRevenue;
    private Long totalOrders;
    private String topProduct;
}
