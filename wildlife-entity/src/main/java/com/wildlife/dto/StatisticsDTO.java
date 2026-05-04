package com.wildlife.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
public class StatisticsDTO {

    @Data
    public static class SpeciesRichnessDTO {
        private Double shannonWienerIndex;
        private Double simpsonIndex;
        private Double pielouEvenness;
        private Integer speciesCount;
        private Integer totalIndividuals;
        private Map<String, Integer> speciesAbundance;
    }

    @Data
    public static class RelativeAbundanceDTO {
        private Long speciesId;
        private String commonName;
        private String scientificName;
        private Integer detectionCount;
        private BigDecimal relativeAbundance;
        private Integer stationCount;
    }

    @Data
    public static class ProtectedSpeciesDTO {
        private Long speciesId;
        private String commonName;
        private String conservationStatus;
        private Integer detectionCount;
        private List<String> stationCodes;
        private List<String> recentDates;
    }

    @Data
    public static class SeasonalTrendDTO {
        private String season;
        private Integer year;
        private Map<String, Integer> speciesCounts;
        private Long totalDetections;
    }

    @Data
    public static class SimilarityDTO {
        private String station1;
        private String station2;
        private Double jaccardIndex;
        private Double sorensenIndex;
        private Integer commonSpecies;
        private Integer totalSpecies;
    }
}
