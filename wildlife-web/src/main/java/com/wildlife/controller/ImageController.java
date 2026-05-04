package com.wildlife.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wildlife.common.enums.Verified;
import com.wildlife.common.result.Result;
import com.wildlife.dto.IdentificationDTO;
import com.wildlife.entity.SpeciesIdentification;
import com.wildlife.entity.WildlifeImage;
import com.wildlife.mapper.SpeciesIdentificationMapper;
import com.wildlife.mapper.WildlifeImageMapper;
import com.wildlife.security.UserPrincipal;
import com.wildlife.service.IdentificationVerificationService;
import com.wildlife.service.ImageDeduplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/images")
@RequiredArgsConstructor
public class ImageController {

    private final WildlifeImageMapper imageMapper;
    private final SpeciesIdentificationMapper identificationMapper;
    private final IdentificationVerificationService identificationService;
    private final ImageDeduplicationService deduplicationService;

    @GetMapping
    public ResponseEntity<Result<Page<WildlifeImage>>> listImages(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Long stationId,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate,
            @RequestParam(required = false) Long speciesId,
            @RequestParam(required = false) Boolean hasIdentification) {
        Page<WildlifeImage> pageObj = new Page<>(page, size);
        LambdaQueryWrapper<WildlifeImage> wrapper = new LambdaQueryWrapper<WildlifeImage>()
                .eq(WildlifeImage::getDeleted, false)
                .orderByDesc(WildlifeImage::getCaptureDate, WildlifeImage::getCaptureTime);

        if (stationId != null) {
            wrapper.eq(WildlifeImage::getStationId, stationId);
        }
        if (startDate != null) {
            wrapper.ge(WildlifeImage::getCaptureDate, startDate);
        }
        if (endDate != null) {
            wrapper.le(WildlifeImage::getCaptureDate, endDate);
        }
        if (hasIdentification != null) {
            wrapper.eq(WildlifeImage::getHasIdentification, hasIdentification);
        }

        Page<WildlifeImage> result = imageMapper.selectPage(pageObj, wrapper);
        return ResponseEntity.ok(Result.success(result));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Result<WildlifeImage>> getImage(@PathVariable Long id) {
        WildlifeImage image = imageMapper.selectById(id);
        if (image == null || Boolean.TRUE.equals(image.getDeleted())) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(Result.success(image));
    }

    @PostMapping
    public ResponseEntity<Result<WildlifeImage>> uploadImage(@Valid @RequestBody com.wildlife.dto.ImageDTO dto) {
        WildlifeImage image = new WildlifeImage();
        image.setDeploymentId(dto.getDeploymentId());
        image.setStationId(dto.getStationId());
        image.setFileName(dto.getFileName());
        image.setFilePath(dto.getFilePath());
        image.setThumbnailPath(dto.getThumbnailPath());
        image.setCaptureDate(dto.getCaptureDate());
        image.setCaptureTime(dto.getCaptureTime());
        image.setFileSize(dto.getFileSize());
        image.setImageType(dto.getImageType());
        image.setDurationSeconds(dto.getDurationSeconds());
        image.setTemperature(dto.getTemperature());
        image.setMoonPhase(dto.getMoonPhase());
        image.setTriggerType(dto.getTriggerType());
        image.setHasIdentification(false);
        image.setDeleted(false);

        if (image.getCaptureDate() != null && image.getCaptureTime() != null) {
            deduplicationService.deduplicateAndGroup(image);
        }

        imageMapper.insert(image);
        return ResponseEntity.ok(Result.success(image));
    }

    @PostMapping("/{id}/identifications")
    public ResponseEntity<Result<SpeciesIdentification>> submitIdentification(
            @PathVariable Long id,
            @Valid @RequestBody IdentificationDTO dto,
            @AuthenticationPrincipal UserPrincipal principal) {
        WildlifeImage image = imageMapper.selectById(id);
        if (image == null || Boolean.TRUE.equals(image.getDeleted())) {
            return ResponseEntity.notFound().build();
        }

        SpeciesIdentification identification = new SpeciesIdentification();
        identification.setImageId(id);
        identification.setSpeciesId(dto.getSpeciesId());
        identification.setIndividualCount(dto.getIndividualCount());
        identification.setAgeClass(dto.getAgeClass());
        identification.setSex(dto.getSex());
        identification.setBehavior(dto.getBehavior());
        identification.setIdentificationMethod(dto.getIdentificationMethod());
        identification.setConfidence(dto.getConfidence());
        identification.setNotes(dto.getNotes());

        SpeciesIdentification saved = identificationService.submitIdentification(identification, principal.getUserId());
        return ResponseEntity.ok(Result.success(saved));
    }

    @GetMapping("/batch-pending")
    public ResponseEntity<Result<List<WildlifeImage>>> getPendingIdentifications() {
        List<WildlifeImage> images = imageMapper.selectList(
                new LambdaQueryWrapper<WildlifeImage>()
                        .eq(WildlifeImage::getHasIdentification, false)
                        .eq(WildlifeImage::getDeleted, false)
                        .orderByDesc(WildlifeImage::getCaptureDate, WildlifeImage::getCaptureTime)
                        .last("LIMIT 100")
        );
        return ResponseEntity.ok(Result.success(images));
    }

    @GetMapping("/{id}/identifications")
    public ResponseEntity<Result<List<SpeciesIdentification>>> getImageIdentifications(@PathVariable Long id) {
        List<SpeciesIdentification> identifications = identificationMapper.selectList(
                new LambdaQueryWrapper<SpeciesIdentification>()
                        .eq(SpeciesIdentification::getImageId, id)
                        .eq(SpeciesIdentification::getDeleted, false)
                        .orderByDesc(SpeciesIdentification::getCreatedAt)
        );
        return ResponseEntity.ok(Result.success(identifications));
    }
}
