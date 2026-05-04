package com.wildlife.service;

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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("活动节律服务测试")
class ActivityPatternServiceTest {

    @Mock
    private ActivityPatternAnalysisMapper activityPatternMapper;

    @Mock
    private SpeciesIdentificationMapper identificationMapper;

    @Mock
    private WildlifeImageMapper wildlifeImageMapper;

    @Mock
    private SpeciesMapper speciesMapper;

    @InjectMocks
    private ActivityPatternService activityPatternService;

    private Species species;
    private SpeciesIdentification id1;
    private SpeciesIdentification id2;
    private WildlifeImage image1;
    private WildlifeImage image2;

    @BeforeEach
    void setUp() {
        species = new Species();
        species.setId(1L);
        species.setCommonName("东北虎");
        species.setScientificName("Panthera tigris altaica");

        id1 = new SpeciesIdentification();
        id1.setId(1L);
        id1.setSpeciesId(1L);
        id1.setImageId(100L);
        id1.setVerified(com.wildlife.common.enums.Verified.YES);

        id2 = new SpeciesIdentification();
        id2.setId(2L);
        id2.setSpeciesId(1L);
        id2.setImageId(200L);
        id2.setVerified(com.wildlife.common.enums.Verified.YES);

        image1 = new WildlifeImage();
        image1.setId(100L);
        image1.setCaptureDate(LocalDate.now().minusDays(40));
        image1.setCaptureTime(LocalTime.of(8, 0, 0));

        image2 = new WildlifeImage();
        image2.setId(200L);
        image2.setCaptureDate(LocalDate.now().minusDays(5));
        image2.setCaptureTime(LocalTime.of(22, 0, 0));
    }

    @Test
    @DisplayName("测试活动节律分析 - 有足够数据")
    void testAnalyzeActivityPattern_SufficientData() {
        List<SpeciesIdentification> identifications = new ArrayList<>();
        identifications.add(id1);
        identifications.add(id2);

        List<WildlifeImage> images = new ArrayList<>();
        images.add(image1);
        images.add(image2);

        Map<String, Object> activityData = new HashMap<>();
        activityData.put("total_count", 100L);
        activityData.put("diurnal_count", 30L);
        activityData.put("nocturnal_count", 50L);
        activityData.put("crepuscular_count", 20L);

        List<Map<String, Object>> hourlyData = new ArrayList<>();
        Map<String, Object> hour8 = new HashMap<>();
        hour8.put("hour", 8);
        hour8.put("count", 10);
        hourlyData.add(hour8);

        Map<String, Object> hour22 = new HashMap<>();
        hour22.put("hour", 22);
        hour22.put("count", 15);
        hourlyData.add(hour22);

        when(identificationMapper.selectList(any())).thenReturn(identifications);
        when(wildlifeImageMapper.selectBatchIds(any())).thenReturn(images);
        when(activityPatternMapper.calculateActivityPattern(1L)).thenReturn(activityData);
        when(activityPatternMapper.getHourlyDistribution(1L)).thenReturn(hourlyData);
        when(activityPatternMapper.insert(any())).thenReturn(1);

        ActivityPatternAnalysis result = activityPatternService.analyzeActivityPattern(1L, 1L, 1L);

        assertNotNull(result);
        assertEquals(100, result.getTotalDetections());
        assertEquals(30.0, result.getDiurnalPercent(), 0.1);
        assertEquals(50.0, result.getNocturnalPercent(), 0.1);
        assertEquals(20.0, result.getCrepuscularPercent(), 0.1);
        assertEquals(22, result.getPeakActivityHour());

        verify(activityPatternMapper, times(1)).insert(any());
    }

    @Test
    @DisplayName("测试活动节律分析 - 数据不足")
    void testAnalyzeActivityPattern_InsufficientData() {
        List<SpeciesIdentification> identifications = new ArrayList<>();
        identifications.add(id1);

        List<WildlifeImage> images = new ArrayList<>();
        image2.setCaptureDate(LocalDate.now().minusDays(10));
        images.add(image1);
        images.add(image2);

        when(identificationMapper.selectList(any())).thenReturn(identifications);
        when(wildlifeImageMapper.selectBatchIds(any())).thenReturn(images);

        assertThrows(BusinessException.class, () -> {
            activityPatternService.analyzeActivityPattern(1L, 1L, 1L);
        });

        verify(activityPatternMapper, never()).calculateActivityPattern(anyLong());
        verify(activityPatternMapper, never()).insert(any());
    }

    @Test
    @DisplayName("测试活动节律分析 - 没有识别记录")
    void testAnalyzeActivityPattern_NoIdentifications() {
        when(identificationMapper.selectList(any())).thenReturn(new ArrayList<>());

        assertThrows(BusinessException.class, () -> {
            activityPatternService.analyzeActivityPattern(1L, 1L, 1L);
        });
    }

    @Test
    @DisplayName("测试获取活动节律DTO - 物种存在")
    void testGetActivityPatternDTO_SpeciesExists() {
        Map<String, Object> activityData = new HashMap<>();
        activityData.put("total_count", 100L);
        activityData.put("diurnal_count", 30L);
        activityData.put("nocturnal_count", 50L);
        activityData.put("crepuscular_count", 20L);

        List<Map<String, Object>> hourlyData = new ArrayList<>();
        for (int i = 0; i < 24; i++) {
            Map<String, Object> hour = new HashMap<>();
            hour.put("hour", i);
            hour.put("count", i * 2);
            hourlyData.add(hour);
        }

        when(speciesMapper.selectById(1L)).thenReturn(species);
        when(activityPatternMapper.getHourlyDistribution(1L)).thenReturn(hourlyData);
        when(activityPatternMapper.calculateActivityPattern(1L)).thenReturn(activityData);

        ActivityPatternDTO result = activityPatternService.getActivityPatternDTO(1L);

        assertNotNull(result);
        assertEquals(1L, result.getSpeciesId());
        assertEquals("东北虎", result.getSpeciesName());
        assertEquals(100, result.getTotalDetections());
        assertEquals(30.0, result.getDiurnalPercent(), 0.1);
        assertEquals(50.0, result.getNocturnalPercent(), 0.1);
        assertEquals(23, result.getPeakActivityHour());
        assertEquals(24, result.getHourlyDistribution().size());
    }

    @Test
    @DisplayName("测试获取活动节律DTO - 物种不存在")
    void testGetActivityPatternDTO_SpeciesNotFound() {
        when(speciesMapper.selectById(999L)).thenReturn(null);

        assertThrows(BusinessException.class, () -> {
            activityPatternService.getActivityPatternDTO(999L);
        });

        verify(activityPatternMapper, never()).getHourlyDistribution(anyLong());
    }

    @Test
    @DisplayName("测试活动节律分析 - 没有图像数据")
    void testAnalyzeActivityPattern_NoImages() {
        List<SpeciesIdentification> identifications = new ArrayList<>();
        identifications.add(id1);

        when(identificationMapper.selectList(any())).thenReturn(identifications);
        when(wildlifeImageMapper.selectBatchIds(any())).thenReturn(new ArrayList<>());

        assertThrows(BusinessException.class, () -> {
            activityPatternService.analyzeActivityPattern(1L, 1L, 1L);
        });
    }

    @Test
    @DisplayName("测试活动节律分析 - 图像日期为空")
    void testAnalyzeActivityPattern_NullDates() {
        List<SpeciesIdentification> identifications = new ArrayList<>();
        identifications.add(id1);

        WildlifeImage imageWithNoDate = new WildlifeImage();
        imageWithNoDate.setId(100L);
        imageWithNoDate.setCaptureDate(null);

        List<WildlifeImage> images = new ArrayList<>();
        images.add(imageWithNoDate);

        when(identificationMapper.selectList(any())).thenReturn(identifications);
        when(wildlifeImageMapper.selectBatchIds(any())).thenReturn(images);

        assertThrows(BusinessException.class, () -> {
            activityPatternService.analyzeActivityPattern(1L, 1L, 1L);
        });
    }

    @Test
    @DisplayName("测试活动节律分析 - 数据为零")
    void testAnalyzeActivityPattern_ZeroData() {
        List<SpeciesIdentification> identifications = new ArrayList<>();
        identifications.add(id1);
        identifications.add(id2);

        List<WildlifeImage> images = new ArrayList<>();
        images.add(image1);
        images.add(image2);

        Map<String, Object> activityData = new HashMap<>();
        activityData.put("total_count", 0L);
        activityData.put("diurnal_count", 0L);
        activityData.put("nocturnal_count", 0L);
        activityData.put("crepuscular_count", 0L);

        List<Map<String, Object>> hourlyData = new ArrayList<>();

        when(identificationMapper.selectList(any())).thenReturn(identifications);
        when(wildlifeImageMapper.selectBatchIds(any())).thenReturn(images);
        when(activityPatternMapper.calculateActivityPattern(1L)).thenReturn(activityData);
        when(activityPatternMapper.getHourlyDistribution(1L)).thenReturn(hourlyData);
        when(activityPatternMapper.insert(any())).thenReturn(1);

        ActivityPatternAnalysis result = activityPatternService.analyzeActivityPattern(1L, 1L, 1L);

        assertNotNull(result);
        assertEquals(0, result.getTotalDetections());
        assertEquals(0.0, result.getDiurnalPercent(), 0.1);
        assertEquals(0.0, result.getNocturnalPercent(), 0.1);
        assertEquals(0.0, result.getCrepuscularPercent(), 0.1);
    }
}
