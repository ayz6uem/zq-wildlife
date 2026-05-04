package com.wildlife.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wildlife.common.exception.BusinessException;
import com.wildlife.dto.ActivityPatternDTO;
import com.wildlife.entity.ActivityPatternAnalysis;
import com.wildlife.entity.Species;
import com.wildlife.entity.SpeciesIdentification;
import com.wildlife.entity.WildlifeImage;
import com.wildlife.mapper.ActivityPatternAnalysisMapper;
import com.wildlife.mapper.SpeciesIdentificationMapper;
import com.wildlife.mapper.SpeciesMapper;
import com.wildlife.mapper.WildlifeImageMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class ActivityPatternService {

    private final ActivityPatternAnalysisMapper activityPatternMapper;
    private final SpeciesIdentificationMapper identificationMapper;
    private final WildlifeImageMapper wildlifeImageMapper;
    private final SpeciesMapper speciesMapper;

    private static final int MINIMUM_DATA_DAYS = 30;

    @Transactional
    public ActivityPatternAnalysis analyzeActivityPattern(Long speciesId, Long projectId, Long stationId) {
        if (!hasSufficientData(speciesId, projectId, stationId)) {
            throw new BusinessException("活动节律分析需要至少 " + MINIMUM_DATA_DAYS + " 天的连续数据");
        }

        Map<String, Object> activityData = activityPatternMapper.calculateActivityPattern(speciesId);
        List<Map<String, Object>> hourlyDistribution = activityPatternMapper.getHourlyDistribution(speciesId);

        long totalCount = ((Number) activityData.getOrDefault("total_count", 0L)).longValue();
        long diurnalCount = ((Number) activityData.getOrDefault("diurnal_count", 0L)).longValue();
        long nocturnalCount = ((Number) activityData.getOrDefault("nocturnal_count", 0L)).longValue();
        long crepuscularCount = ((Number) activityData.getOrDefault("crepuscular_count", 0L)).longValue();

        ActivityPatternAnalysis analysis = new ActivityPatternAnalysis();
        analysis.setSpeciesId(speciesId);
        analysis.setProjectId(projectId);
        analysis.setStationId(stationId);
        analysis.setTotalDetections((int) totalCount);

        if (totalCount > 0) {
            analysis.setDiurnalPercent(round((double) diurnalCount / totalCount * 100));
            analysis.setNocturnalPercent(round((double) nocturnalCount / totalCount * 100));
            analysis.setCrepuscularPercent(round((double) crepuscularCount / totalCount * 100));
        } else {
            analysis.setDiurnalPercent(0.0);
            analysis.setNocturnalPercent(0.0);
            analysis.setCrepuscularPercent(0.0);
        }

        int peakHour = findPeakHour(hourlyDistribution);
        analysis.setPeakActivityHour(peakHour);

        Map<String, Object> seasonalPattern = calculateSeasonalPattern(speciesId);
        analysis.setSeasonalPattern(com.wildlife.common.util.JsonUtils.toJson(seasonalPattern));
        analysis.setAnalyzedAt(LocalDateTime.now());

        activityPatternMapper.insert(analysis);
        return analysis;
    }

    public ActivityPatternDTO getActivityPatternDTO(Long speciesId) {
        Species species = speciesMapper.selectById(speciesId);
        if (species == null) {
            throw new BusinessException("物种不存在");
        }

        List<Map<String, Object>> hourlyData = activityPatternMapper.getHourlyDistribution(speciesId);
        Map<String, Object> activitySummary = activityPatternMapper.calculateActivityPattern(speciesId);

        ActivityPatternDTO dto = new ActivityPatternDTO();
        dto.setSpeciesId(speciesId);
        dto.setSpeciesName(species.getCommonName());

        long totalCount = ((Number) activitySummary.getOrDefault("total_count", 0L)).longValue();
        dto.setTotalDetections((int) totalCount);

        if (totalCount > 0) {
            long diurnalCount = ((Number) activitySummary.getOrDefault("diurnal_count", 0L)).longValue();
            long nocturnalCount = ((Number) activitySummary.getOrDefault("nocturnal_count", 0L)).longValue();
            long crepuscularCount = ((Number) activitySummary.getOrDefault("crepuscular_count", 0L)).longValue();

            dto.setDiurnalPercent(round((double) diurnalCount / totalCount * 100));
            dto.setNocturnalPercent(round((double) nocturnalCount / totalCount * 100));
            dto.setCrepuscularPercent(round((double) crepuscularCount / totalCount * 100));
        }

        List<Integer> hourlyDistribution = new ArrayList<>(Collections.nCopies(24, 0));
        int peakHour = 0;
        int maxCount = 0;

        for (Map<String, Object> entry : hourlyData) {
            int hour = ((Number) entry.get("hour")).intValue();
            int count = ((Number) entry.get("count")).intValue();
            if (hour >= 0 && hour < 24) {
                hourlyDistribution.set(hour, count);
                if (count > maxCount) {
                    maxCount = count;
                    peakHour = hour;
                }
            }
        }

        dto.setPeakActivityHour(peakHour);
        dto.setHourlyDistribution(hourlyDistribution);

        return dto;
    }

    private boolean hasSufficientData(Long speciesId, Long projectId, Long stationId) {
        List<SpeciesIdentification> identifications = identificationMapper.selectList(
                new LambdaQueryWrapper<SpeciesIdentification>()
                        .eq(SpeciesIdentification::getSpeciesId, speciesId)
                        .eq(SpeciesIdentification::getVerified, com.wildlife.common.enums.Verified.YES)
        );

        if (identifications.isEmpty()) {
            return false;
        }

        Set<Long> imageIds = identifications.stream()
                .map(SpeciesIdentification::getImageId)
                .collect(java.util.stream.Collectors.toSet());

        if (imageIds.isEmpty()) {
            return false;
        }

        List<WildlifeImage> images = wildlifeImageMapper.selectBatchIds(imageIds);
        if (images.isEmpty()) {
            return false;
        }

        LocalDate minDate = images.stream()
                .map(WildlifeImage::getCaptureDate)
                .filter(Objects::nonNull)
                .min(LocalDate::compareTo)
                .orElse(null);

        LocalDate maxDate = images.stream()
                .map(WildlifeImage::getCaptureDate)
                .filter(Objects::nonNull)
                .max(LocalDate::compareTo)
                .orElse(null);

        if (minDate == null || maxDate == null) {
            return false;
        }

        long daysBetween = java.time.temporal.ChronoUnit.DAYS.between(minDate, maxDate);
        return daysBetween >= MINIMUM_DATA_DAYS;
    }

    private int findPeakHour(List<Map<String, Object>> hourlyDistribution) {
        int peakHour = 0;
        int maxCount = 0;

        for (Map<String, Object> entry : hourlyDistribution) {
            int hour = ((Number) entry.get("hour")).intValue();
            int count = ((Number) entry.get("count")).intValue();
            if (count > maxCount) {
                maxCount = count;
                peakHour = hour;
            }
        }

        return peakHour;
    }

    private Map<String, Object> calculateSeasonalPattern(Long speciesId) {
        Map<String, Object> pattern = new LinkedHashMap<>();
        pattern.put("spring", 0);
        pattern.put("summer", 0);
        pattern.put("autumn", 0);
        pattern.put("winter", 0);
        return pattern;
    }

    private double round(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }
}
