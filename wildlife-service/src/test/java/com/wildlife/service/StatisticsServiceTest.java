package com.wildlife.service;

import com.wildlife.common.enums.ConservationStatus;
import com.wildlife.dto.StatisticsDTO;
import com.wildlife.entity.Species;
import com.wildlife.entity.SpeciesIdentification;
import com.wildlife.mapper.ActivityPatternAnalysisMapper;
import com.wildlife.mapper.SpeciesIdentificationMapper;
import com.wildlife.mapper.SpeciesMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("统计服务测试")
class StatisticsServiceTest {

    @Mock
    private SpeciesIdentificationMapper identificationMapper;

    @Mock
    private SpeciesMapper speciesMapper;

    @Mock
    private ActivityPatternAnalysisMapper activityPatternMapper;

    @InjectMocks
    private StatisticsService statisticsService;

    private Species species1;
    private Species species2;
    private SpeciesIdentification id1;
    private SpeciesIdentification id2;
    private SpeciesIdentification id3;

    @BeforeEach
    void setUp() {
        species1 = new Species();
        species1.setId(1L);
        species1.setCommonName("东北虎");
        species1.setScientificName("Panthera tigris altaica");
        species1.setConservationStatus(ConservationStatus.EN);

        species2 = new Species();
        species2.setId(2L);
        species2.setCommonName("野猪");
        species2.setScientificName("Sus scrofa");
        species2.setConservationStatus(ConservationStatus.LC);

        id1 = new SpeciesIdentification();
        id1.setId(1L);
        id1.setSpeciesId(1L);
        id1.setIndividualCount(2);
        id1.setVerified(com.wildlife.common.enums.Verified.YES);

        id2 = new SpeciesIdentification();
        id2.setId(2L);
        id2.setSpeciesId(2L);
        id2.setIndividualCount(3);
        id2.setVerified(com.wildlife.common.enums.Verified.YES);

        id3 = new SpeciesIdentification();
        id3.setId(3L);
        id3.setSpeciesId(1L);
        id3.setIndividualCount(1);
        id3.setVerified(com.wildlife.common.enums.Verified.YES);
    }

    @Test
    @DisplayName("测试物种丰富度计算 - 多个物种")
    void testCalculateSpeciesRichness_MultipleSpecies() {
        List<SpeciesIdentification> identifications = new ArrayList<>();
        identifications.add(id1);
        identifications.add(id2);
        identifications.add(id3);

        when(identificationMapper.selectList(any())).thenReturn(identifications);
        when(speciesMapper.selectById(1L)).thenReturn(species1);
        when(speciesMapper.selectById(2L)).thenReturn(species2);

        StatisticsDTO.SpeciesRichnessDTO result = statisticsService.calculateSpeciesRichness(null);

        assertNotNull(result);
        assertEquals(2, result.getSpeciesCount());
        assertEquals(6, result.getTotalIndividuals());

        assertTrue(result.getShannonWienerIndex() > 0);
        assertTrue(result.getSimpsonIndex() > 0);
        assertTrue(result.getPielouEvenness() > 0);

        assertTrue(result.getSpeciesAbundance().containsKey("东北虎"));
        assertTrue(result.getSpeciesAbundance().containsKey("野猪"));
        assertEquals(3, result.getSpeciesAbundance().get("东北虎"));
        assertEquals(3, result.getSpeciesAbundance().get("野猪"));
    }

    @Test
    @DisplayName("测试物种丰富度计算 - 空数据")
    void testCalculateSpeciesRichness_EmptyData() {
        when(identificationMapper.selectList(any())).thenReturn(new ArrayList<>());

        StatisticsDTO.SpeciesRichnessDTO result = statisticsService.calculateSpeciesRichness(null);

        assertNotNull(result);
        assertEquals(0, result.getSpeciesCount());
        assertEquals(0, result.getTotalIndividuals());
        assertEquals(0.0, result.getShannonWienerIndex());
        assertEquals(0.0, result.getSimpsonIndex());
        assertEquals(0.0, result.getPielouEvenness());
    }

    @Test
    @DisplayName("测试物种丰富度计算 - 单个物种")
    void testCalculateSpeciesRichness_SingleSpecies() {
        List<SpeciesIdentification> identifications = new ArrayList<>();
        identifications.add(id1);
        identifications.add(id3);

        when(identificationMapper.selectList(any())).thenReturn(identifications);
        when(speciesMapper.selectById(1L)).thenReturn(species1);

        StatisticsDTO.SpeciesRichnessDTO result = statisticsService.calculateSpeciesRichness(null);

        assertNotNull(result);
        assertEquals(1, result.getSpeciesCount());
        assertEquals(3, result.getTotalIndividuals());
        assertEquals(0.0, result.getPielouEvenness());
    }

    @Test
    @DisplayName("测试相对丰度计算")
    void testCalculateRelativeAbundance() {
        List<SpeciesIdentification> identifications = new ArrayList<>();
        identifications.add(id1);
        identifications.add(id2);
        identifications.add(id3);

        when(identificationMapper.selectList(any())).thenReturn(identifications);
        when(speciesMapper.selectById(1L)).thenReturn(species1);
        when(speciesMapper.selectById(2L)).thenReturn(species2);

        List<StatisticsDTO.RelativeAbundanceDTO> result = statisticsService.calculateRelativeAbundance(null);

        assertNotNull(result);
        assertEquals(2, result.size());

        StatisticsDTO.RelativeAbundanceDTO dto1 = result.get(0);
        StatisticsDTO.RelativeAbundanceDTO dto2 = result.get(1);

        assertTrue(dto1.getDetectionCount() >= dto2.getDetectionCount());

        assertEquals(2, dto1.getDetectionCount() + dto2.getDetectionCount());
        assertEquals(100.0, dto1.getRelativeAbundance().add(dto2.getRelativeAbundance()).doubleValue(), 0.1);
    }

    @Test
    @DisplayName("测试相对丰度计算 - 空数据")
    void testCalculateRelativeAbundance_EmptyData() {
        when(identificationMapper.selectList(any())).thenReturn(new ArrayList<>());

        List<StatisticsDTO.RelativeAbundanceDTO> result = statisticsService.calculateRelativeAbundance(null);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("测试保护物种统计")
    void testGetProtectedSpeciesStatistics() {
        List<Species> endangeredSpecies = new ArrayList<>();
        endangeredSpecies.add(species1);

        List<SpeciesIdentification> identifications = new ArrayList<>();
        identifications.add(id1);
        identifications.add(id3);

        when(speciesMapper.findEndangeredSpecies()).thenReturn(endangeredSpecies);
        when(identificationMapper.selectList(any())).thenReturn(identifications);

        List<StatisticsDTO.ProtectedSpeciesDTO> result = statisticsService.getProtectedSpeciesStatistics();

        assertNotNull(result);
        assertEquals(1, result.size());

        StatisticsDTO.ProtectedSpeciesDTO dto = result.get(0);
        assertEquals(1L, dto.getSpeciesId());
        assertEquals("东北虎", dto.getCommonName());
        assertEquals("EN", dto.getConservationStatus());
        assertEquals(2, dto.getDetectionCount());
    }

    @Test
    @DisplayName("测试保护物种统计 - 无检测数据")
    void testGetProtectedSpeciesStatistics_NoDetections() {
        List<Species> endangeredSpecies = new ArrayList<>();
        endangeredSpecies.add(species1);

        when(speciesMapper.findEndangeredSpecies()).thenReturn(endangeredSpecies);
        when(identificationMapper.selectList(any())).thenReturn(new ArrayList<>());

        List<StatisticsDTO.ProtectedSpeciesDTO> result = statisticsService.getProtectedSpeciesStatistics();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("测试保护物种统计 - 无濒危物种")
    void testGetProtectedSpeciesStatistics_NoEndangeredSpecies() {
        when(speciesMapper.findEndangeredSpecies()).thenReturn(new ArrayList<>());

        List<StatisticsDTO.ProtectedSpeciesDTO> result = statisticsService.getProtectedSpeciesStatistics();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(identificationMapper, never()).selectList(any());
    }
}
