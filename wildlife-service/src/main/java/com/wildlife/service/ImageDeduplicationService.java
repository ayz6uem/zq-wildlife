package com.wildlife.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wildlife.entity.WildlifeImage;
import com.wildlife.mapper.WildlifeImageMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ImageDeduplicationService {

    private final WildlifeImageMapper wildlifeImageMapper;

    @Transactional
    public String generateImageGroup(WildlifeImage image) {
        LocalTime startTime = image.getCaptureTime().withNano(0);
        LocalTime endTime = startTime.plusSeconds(1);

        List<WildlifeImage> sameSecondImages = wildlifeImageMapper.findImagesInSameSecond(
                image.getStationId(),
                image.getCaptureDate(),
                startTime,
                endTime
        );

        if (sameSecondImages.isEmpty()) {
            return generateNewGroupId();
        }

        return sameSecondImages.get(0).getImageGroup();
    }

    @Transactional
    public void deduplicateAndGroup(WildlifeImage image) {
        String imageGroup = generateImageGroup(image);
        image.setImageGroup(imageGroup);

        log.info("Image {} assigned to group: {}", image.getFileName(), imageGroup);
    }

    public List<WildlifeImage> getImageGroup(String groupId) {
        return wildlifeImageMapper.selectList(
                new LambdaQueryWrapper<WildlifeImage>()
                        .eq(WildlifeImage::getImageGroup, groupId)
                        .orderByAsc(WildlifeImage::getCaptureTime)
        );
    }

    private String generateNewGroupId() {
        return "GRP_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
    }

    public boolean isDuplicate(WildlifeImage image1, WildlifeImage image2) {
        if (!image1.getStationId().equals(image2.getStationId())) {
            return false;
        }
        if (!image1.getCaptureDate().equals(image2.getCaptureDate())) {
            return false;
        }

        LocalTime time1 = image1.getCaptureTime().withNano(0);
        LocalTime time2 = image2.getCaptureTime().withNano(0);

        return Math.abs(time1.toSecondOfDay() - time2.toSecondOfDay()) <= 1;
    }
}
