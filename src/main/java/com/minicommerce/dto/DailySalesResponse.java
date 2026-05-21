package com.minicommerce.dto;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class DailySalesResponse {
    private LocalDate date;
    private BigDecimal revenue;
}
