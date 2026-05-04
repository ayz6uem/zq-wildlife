package com.wildlife.service;

import com.wildlife.entity.WildlifeImage;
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
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("图像去重服务测试")
class ImageDeduplicationServiceTest {

    @Mock
    private WildlifeImageMapper wildlifeImageMapper;

    @InjectMocks
    private ImageDeduplicationService imageDeduplicationService;

    private WildlifeImage image1;
    private WildlifeImage image2;
    private WildlifeImage image3;

    @BeforeEach
    void setUp() {
        image1 = new WildlifeImage();
        image1.setId(1L);
        image1.setStationId(1L);
        image1.setFileName("IMG_001.jpg");
        image1.setCaptureDate(LocalDate.of(2024, 1, 15));
        image1.setCaptureTime(LocalTime.of(10, 30, 0));
        image1.setImageGroup("GRP_TEST001");

        image2 = new WildlifeImage();
        image2.setId(2L);
        image2.setStationId(1L);
        image2.setFileName("IMG_002.jpg");
        image2.setCaptureDate(LocalDate.of(2024, 1, 15));
        image2.setCaptureTime(LocalTime.of(10, 30, 0).withNano(500000000));

        image3 = new WildlifeImage();
        image3.setId(3L);
        image3.setStationId(1L);
        image3.setFileName("IMG_003.jpg");
        image3.setCaptureDate(LocalDate.of(2024, 1, 15));
        image3.setCaptureTime(LocalTime.of(10, 35, 0));
    }

    @Test
    @DisplayName("测试图像去重 - 同一秒内的图像应使用相同的组ID")
    void testGenerateImageGroup_SameSecondImages() {
        List<WildlifeImage> existingImages = new ArrayList<>();
        existingImages.add(image1);

        when(wildlifeImageMapper.findImagesInSameSecond(
                eq(1L),
                eq(LocalDate.of(2024, 1, 15)),
                any(LocalTime.class),
                any(LocalTime.class)
        )).thenReturn(existingImages);

        String groupId = imageDeduplicationService.generateImageGroup(image2);

        assertEquals("GRP_TEST001", groupId);
        verify(wildlifeImageMapper, times(1)).findImagesInSameSecond(
                eq(1L),
                eq(LocalDate.of(2024, 1, 15)),
                any(LocalTime.class),
                any(LocalTime.class)
        );
    }

    @Test
    @DisplayName("测试图像去重 - 没有重复图像时应生成新组ID")
    void testGenerateImageGroup_NewGroup() {
        when(wildlifeImageMapper.findImagesInSameSecond(
                eq(1L),
                eq(LocalDate.of(2024, 1, 15)),
                any(LocalTime.class),
                any(LocalTime.class)
        )).thenReturn(new ArrayList<>());

        String groupId = imageDeduplicationService.generateImageGroup(image3);

        assertNotNull(groupId);
        assertTrue(groupId.startsWith("GRP_"));
        assertEquals(16, groupId.length());
    }

    @Test
    @DisplayName("测试重复判断 - 同一站点同一秒内应为重复")
    void testIsDuplicate_SameStationSameSecond() {
        image2.setCaptureTime(image1.getCaptureTime().withNano(500000000));

        boolean result = imageDeduplicationService.isDuplicate(image1, image2);

        assertTrue(result);
    }

    @Test
    @DisplayName("测试重复判断 - 不同站点不应为重复")
    void testIsDuplicate_DifferentStation() {
        image2.setStationId(2L);

        boolean result = imageDeduplicationService.isDuplicate(image1, image2);

        assertFalse(result);
    }

    @Test
    @DisplayName("测试重复判断 - 不同日期不应为重复")
    void testIsDuplicate_DifferentDate() {
        image2.setCaptureDate(LocalDate.of(2024, 1, 16));

        boolean result = imageDeduplicationService.isDuplicate(image1, image2);

        assertFalse(result);
    }

    @Test
    @DisplayName("测试重复判断 - 超过1秒不应为重复")
    void testIsDuplicate_MoreThanOneSecond() {
        image2.setCaptureTime(LocalTime.of(10, 30, 2));

        boolean result = imageDeduplicationService.isDuplicate(image1, image2);

        assertFalse(result);
    }

    @Test
    @DisplayName("测试获取图像组")
    void testGetImageGroup() {
        List<WildlifeImage> expectedImages = new ArrayList<>();
        expectedImages.add(image1);
        expectedImages.add(image2);

        when(wildlifeImageMapper.selectList(any())).thenReturn(expectedImages);

        List<WildlifeImage> result = imageDeduplicationService.getImageGroup("GRP_TEST001");

        assertEquals(2, result.size());
        verify(wildlifeImageMapper, times(1)).selectList(any());
    }

    @Test
    @DisplayName("测试去重分组 - 应正确设置图像组")
    void testDeduplicateAndGroup() {
        List<WildlifeImage> existingImages = new ArrayList<>();
        existingImages.add(image1);

        when(wildlifeImageMapper.findImagesInSameSecond(
                eq(1L),
                eq(LocalDate.of(2024, 1, 15)),
                any(LocalTime.class),
                any(LocalTime.class)
        )).thenReturn(existingImages);

        imageDeduplicationService.deduplicateAndGroup(image2);

        assertEquals("GRP_TEST001", image2.getImageGroup());
    }
}
