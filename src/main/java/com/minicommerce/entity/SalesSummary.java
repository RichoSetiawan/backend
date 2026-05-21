package com.minicommerce.entity;

import javax.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "sales_summary")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SalesSummary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private LocalDate date;

    @Column(precision = 15, scale = 2)
    private BigDecimal totalRevenue;

    private Integer totalOrders;

    private String topProduct;
}
