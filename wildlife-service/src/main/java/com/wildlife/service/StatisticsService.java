package com.wildlife.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wildlife.common.enums.ConservationStatus;
import com.wildlife.dto.StatisticsDTO;
import com.wildlife.entity.Species;
import com.wildlife.entity.SpeciesIdentification;
import com.wildlife.mapper.ActivityPatternAnalysisMapper;
import com.wildlife.mapper.SpeciesIdentificationMapper;
import com.wildlife.mapper.SpeciesMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class StatisticsService {

    private final SpeciesIdentificationMapper identificationMapper;
    private final SpeciesMapper speciesMapper;
    private final ActivityPatternAnalysisMapper activityPatternMapper;

    public StatisticsDTO.SpeciesRichnessDTO calculateSpeciesRichness(Long projectId) {
        List<SpeciesIdentification> identifications;
        if (projectId != null) {
            identifications = identificationMapper.selectList(
                    new LambdaQueryWrapper<SpeciesIdentification>()
                            .eq(SpeciesIdentification::getVerified, com.wildlife.common.enums.Verified.YES)
            );
        } else {
            identifications = identificationMapper.selectList(
                    new LambdaQueryWrapper<SpeciesIdentification>()
                            .eq(SpeciesIdentification::getVerified, com.wildlife.common.enums.Verified.YES)
            );
        }

        Map<Long, Integer> speciesAbundance = identifications.stream()
                .filter(id -> id.getSpeciesId() != null)
                .collect(Collectors.groupingBy(
                        SpeciesIdentification::getSpeciesId,
                        Collectors.summingInt(id -> id.getIndividualCount() != null ? id.getIndividualCount() : 1)
                ));

        int totalIndividuals = speciesAbundance.values().stream().mapToInt(Integer::intValue).sum();
        int speciesCount = speciesAbundance.size();

        double shannonWiener = calculateShannonWienerIndex(speciesAbundance, totalIndividuals);
        double simpson = calculateSimpsonIndex(speciesAbundance, totalIndividuals);
        double pielouEvenness = calculatePielouEvenness(shannonWiener, speciesCount);

        Map<String, Integer> namedAbundance = new LinkedHashMap<>();
        for (Map.Entry<Long, Integer> entry : speciesAbundance.entrySet()) {
            Species species = speciesMapper.selectById(entry.getKey());
            String name = species != null ? species.getCommonName() : "Unknown_" + entry.getKey();
            namedAbundance.put(name, entry.getValue());
        }

        StatisticsDTO.SpeciesRichnessDTO result = new StatisticsDTO.SpeciesRichnessDTO();
        result.setShannonWienerIndex(round(shannonWiener, 4));
        result.setSimpsonIndex(round(simpson, 4));
        result.setPielouEvenness(round(pielouEvenness, 4));
        result.setSpeciesCount(speciesCount);
        result.setTotalIndividuals(totalIndividuals);
        result.setSpeciesAbundance(namedAbundance);

        return result;
    }

    private double calculateShannonWienerIndex(Map<Long, Integer> abundance, int total) {
        if (total == 0) return 0.0;
        return abundance.values().stream()
                .mapToDouble(count -> {
                    double p = (double) count / total;
                    return -p * Math.log(p);
                })
                .sum();
    }

    private double calculateSimpsonIndex(Map<Long, Integer> abundance, int total) {
        if (total <= 1) return 0.0;
        double sum = abundance.values().stream()
                .mapToDouble(count -> (double) count * (count - 1))
                .sum();
        return 1 - (sum / ((double) total * (total - 1)));
    }

    private double calculatePielouEvenness(double shannonWiener, int speciesCount) {
        if (speciesCount <= 1) return 0.0;
        return shannonWiener / Math.log(speciesCount);
    }

    private double round(double value, int places) {
        return BigDecimal.valueOf(value).setScale(places, RoundingMode.HALF_UP).doubleValue();
    }

    public List<StatisticsDTO.RelativeAbundanceDTO> calculateRelativeAbundance(Long projectId) {
        List<SpeciesIdentification> identifications = identificationMapper.selectList(
                new LambdaQueryWrapper<SpeciesIdentification>()
                        .eq(SpeciesIdentification::getVerified, com.wildlife.common.enums.Verified.YES)
        );

        Map<Long, Long> detectionCounts = identifications.stream()
                .filter(id -> id.getSpeciesId() != null)
                .collect(Collectors.groupingBy(
                        SpeciesIdentification::getSpeciesId,
                        Collectors.counting()
                ));

        Map<Long, Set<Long>> stationSets = new HashMap<>();
        for (SpeciesIdentification id : identifications) {
            if (id.getSpeciesId() != null) {
                stationSets.computeIfAbsent(id.getSpeciesId(), k -> new HashSet<>())
                        .add(id.getImageId());
            }
        }

        long totalDetections = detectionCounts.values().stream().mapToLong(Long::longValue).sum();

        List<StatisticsDTO.RelativeAbundanceDTO> results = new ArrayList<>();
        for (Map.Entry<Long, Long> entry : detectionCounts.entrySet()) {
            Species species = speciesMapper.selectById(entry.getKey());
            if (species != null) {
                StatisticsDTO.RelativeAbundanceDTO dto = new StatisticsDTO.RelativeAbundanceDTO();
                dto.setSpeciesId(species.getId());
                dto.setCommonName(species.getCommonName());
                dto.setScientificName(species.getScientificName());
                dto.setDetectionCount(entry.getValue().intValue());
                dto.setRelativeAbundance(BigDecimal.valueOf(entry.getValue())
                        .divide(BigDecimal.valueOf(totalDetections), 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100)));
                dto.setStationCount(stationSets.getOrDefault(entry.getKey(), Collections.emptySet()).size());
                results.add(dto);
            }
        }

        results.sort((a, b) -> b.getDetectionCount().compareTo(a.getDetectionCount()));
        return results;
    }

    public List<StatisticsDTO.ProtectedSpeciesDTO> getProtectedSpeciesStatistics() {
        List<Species> endangeredSpecies = speciesMapper.findEndangeredSpecies();
        List<StatisticsDTO.ProtectedSpeciesDTO> results = new ArrayList<>();

        for (Species species : endangeredSpecies) {
            List<SpeciesIdentification> identifications = identificationMapper.selectList(
                    new LambdaQueryWrapper<SpeciesIdentification>()
                            .eq(SpeciesIdentification::getSpeciesId, species.getId())
                            .orderByDesc(SpeciesIdentification::getCreatedAt)
            );

            if (!identifications.isEmpty()) {
                StatisticsDTO.ProtectedSpeciesDTO dto = new StatisticsDTO.ProtectedSpeciesDTO();
                dto.setSpeciesId(species.getId());
                dto.setCommonName(species.getCommonName());
                dto.setConservationStatus(species.getConservationStatus().name());
                dto.setDetectionCount(identifications.size());
                results.add(dto);
            }
        }

        return results;
    }
}
