package com.minicommerce.repository;

import com.minicommerce.entity.SalesSummary;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface SalesSummaryRepository extends JpaRepository<SalesSummary, Long> {
    Optional<SalesSummary> findByDate(LocalDate date);
    List<SalesSummary> findTop30ByOrderByDateDesc();
}
