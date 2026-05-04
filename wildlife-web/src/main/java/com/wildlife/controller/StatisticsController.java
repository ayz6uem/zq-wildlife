package com.wildlife.controller;

import com.wildlife.common.result.Result;
import com.wildlife.dto.StatisticsDTO;
import com.wildlife.service.ExportService;
import com.wildlife.service.StatisticsService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
public class StatisticsController {

    private final StatisticsService statisticsService;
    private final ExportService exportService;

    @GetMapping("/species-richness")
    public ResponseEntity<Result<StatisticsDTO.SpeciesRichnessDTO>> getSpeciesRichness(
            @RequestParam(required = false) Long projectId) {
        StatisticsDTO.SpeciesRichnessDTO result = statisticsService.calculateSpeciesRichness(projectId);
        return ResponseEntity.ok(Result.success(result));
    }

    @GetMapping("/relative-abundance")
    public ResponseEntity<Result<List<StatisticsDTO.RelativeAbundanceDTO>>> getRelativeAbundance(
            @RequestParam(required = false) Long projectId) {
        List<StatisticsDTO.RelativeAbundanceDTO> result = statisticsService.calculateRelativeAbundance(projectId);
        return ResponseEntity.ok(Result.success(result));
    }

    @GetMapping("/protected-species")
    public ResponseEntity<Result<List<StatisticsDTO.ProtectedSpeciesDTO>>> getProtectedSpeciesStatistics() {
        List<StatisticsDTO.ProtectedSpeciesDTO> result = statisticsService.getProtectedSpeciesStatistics();
        return ResponseEntity.ok(Result.success(result));
    }

    @GetMapping("/export")
    public void exportData(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) Long stationId,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate,
            HttpServletResponse response) throws IOException {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");

        String fileName = switch (type) {
            case "stations" -> "站点数据_" + LocalDate.now();
            case "species" -> "物种目录_" + LocalDate.now();
            default -> "图像数据_" + LocalDate.now();
        };

        response.setHeader("Content-disposition", "attachment;filename=" + URLEncoder.encode(fileName, StandardCharsets.UTF_8) + ".xlsx");

        switch (type) {
            case "stations" -> exportService.exportStationData(response.getOutputStream(), projectId);
            case "species" -> exportService.exportSpeciesData(response.getOutputStream());
            default -> exportService.exportImageData(response.getOutputStream(), projectId, stationId, startDate, endDate);
        }
    }
}
