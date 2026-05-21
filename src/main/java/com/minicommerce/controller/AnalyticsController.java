package com.minicommerce.controller;

import com.minicommerce.dto.AnalyticsSummaryResponse;
import com.minicommerce.dto.DailySalesResponse;
import com.minicommerce.dto.InsightResponse;
import com.minicommerce.service.AnalyticsService;
import com.minicommerce.service.GeminiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
@Tag(name = "Analytics", description = "OLAP analytics dan AI insight — khusus ADMIN")
@SecurityRequirement(name = "bearerAuth")
public class AnalyticsController {

    private final AnalyticsService analyticsService;
    private final GeminiService geminiService;

    @GetMapping("/summary")
    @Operation(
        summary = "Ringkasan analytics [ADMIN]",
        description = "Menampilkan total revenue, total orders, dan produk terlaris dari OLTP secara realtime."
    )
    public ResponseEntity<AnalyticsSummaryResponse> summary() {
        return ResponseEntity.ok(analyticsService.getSummary());
    }

    @GetMapping("/daily-sales")
    @Operation(
        summary = "Penjualan harian [ADMIN]",
        description = "Data revenue per hari dari tabel OLAP sales_summary (30 hari terakhir)."
    )
    public ResponseEntity<List<DailySalesResponse>> dailySales() {
        return ResponseEntity.ok(analyticsService.getDailySales());
    }

    @GetMapping("/insight")
    @Operation(
        summary = "AI Insight via Gemini [ADMIN]",
        description = "Mengirim data analytics ke Google Gemini API dan mendapatkan business insight dalam Bahasa Indonesia. Membutuhkan GEMINI_API_KEY."
    )
    public ResponseEntity<InsightResponse> insight() {
        return ResponseEntity.ok(geminiService.generateInsight());
    }
}
