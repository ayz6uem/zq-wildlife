package com.wildlife.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.wildlife.common.enums.IdentificationMethod;
import com.wildlife.common.enums.Verified;
import com.wildlife.common.exception.BusinessException;
import com.wildlife.entity.Species;
import com.wildlife.entity.SpeciesIdentification;
import com.wildlife.entity.WildlifeImage;
import com.wildlife.mapper.SpeciesIdentificationMapper;
import com.wildlife.mapper.SpeciesMapper;
import com.wildlife.mapper.WildlifeImageMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class IdentificationVerificationService {

    private final SpeciesIdentificationMapper identificationMapper;
    private final WildlifeImageMapper imageMapper;
    private final SpeciesMapper speciesMapper;
    private final NotificationService notificationService;

    @Transactional
    public SpeciesIdentification submitIdentification(SpeciesIdentification identification, Long userId) {
        WildlifeImage image = imageMapper.selectById(identification.getImageId());
        if (image == null) {
            throw new BusinessException("图像不存在");
        }

        Species species = speciesMapper.selectById(identification.getSpeciesId());
        if (species == null) {
            throw new BusinessException("物种不存在");
        }

        if (identification.getIdentificationMethod() == null) {
            identification.setIdentificationMethod(IdentificationMethod.HUMAN);
        }

        identification.setCommonName(species.getCommonName());
        identification.setScientificName(species.getScientificName());
        identification.setIdentifiedBy(userId.toString());
        identification.setIdentifiedAt(LocalDateTime.now());

        if (IdentificationMethod.AI_ASSISTED.equals(identification.getIdentificationMethod())) {
            identification.setVerified(Verified.NO);
        } else {
            identification.setVerified(Verified.YES);
            identification.setVerifiedBy(userId.toString());
            identification.setVerifiedAt(LocalDateTime.now());
        }

        identificationMapper.insert(identification);

        image.setHasIdentification(true);
        imageMapper.updateById(image);

        if (Verified.YES.equals(identification.getVerified())) {
            notificationService.notifyOnIdentification(identification, species);
        }

        log.info("Identification submitted for image {}: {} by user {}",
                image.getId(), species.getCommonName(), userId);

        return identification;
    }

    @Transactional
    public SpeciesIdentification verifyIdentification(Long identificationId, Long verifierId, boolean isVerified) {
        SpeciesIdentification identification = identificationMapper.selectById(identificationId);
        if (identification == null) {
            throw new BusinessException("识别记录不存在");
        }

        if (Verified.YES.equals(identification.getVerified())) {
            throw new BusinessException("该识别记录已经审核过");
        }

        if (isVerified) {
            identification.setVerified(Verified.YES);
            identification.setVerifiedBy(verifierId.toString());
            identification.setVerifiedAt(LocalDateTime.now());

            Species species = speciesMapper.selectById(identification.getSpeciesId());
            if (species != null) {
                notificationService.notifyOnIdentification(identification, species);
            }
        } else {
            identification.setVerified(Verified.NO);
            identification.setNotes("审核不通过 - 需要重新识别");
        }

        identificationMapper.updateById(identification);

        log.info("Identification {} verified by user {}: {}",
                identificationId, verifierId, isVerified ? "APPROVED" : "REJECTED");

        return identification;
    }

    public boolean hasHumanVerification(Long imageId) {
        int verifiedCount = identificationMapper.countVerifiedByImageId(imageId);
        return verifiedCount > 0;
    }

    public List<SpeciesIdentification> getPendingVerifications() {
        return identificationMapper.selectList(
                new LambdaQueryWrapper<SpeciesIdentification>()
                        .eq(SpeciesIdentification::getVerified, Verified.NO)
                        .eq(SpeciesIdentification::getDeleted, false)
                        .orderByAsc(SpeciesIdentification::getCreatedAt)
        );
    }

    public List<SpeciesIdentification> getIdentificationsByImage(Long imageId) {
        return identificationMapper.findByImageId(imageId);
    }
}
