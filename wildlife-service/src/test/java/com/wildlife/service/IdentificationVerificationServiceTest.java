package com.wildlife.service;

import com.wildlife.common.enums.ConservationStatus;
import com.wildlife.common.enums.IdentificationMethod;
import com.wildlife.common.enums.Verified;
import com.wildlife.common.exception.BusinessException;
import com.wildlife.entity.Species;
import com.wildlife.entity.SpeciesIdentification;
import com.wildlife.entity.WildlifeImage;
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

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("物种识别审核服务测试")
class IdentificationVerificationServiceTest {

    @Mock
    private SpeciesIdentificationMapper identificationMapper;

    @Mock
    private WildlifeImageMapper imageMapper;

    @Mock
    private SpeciesMapper speciesMapper;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private IdentificationVerificationService identificationService;

    private WildlifeImage image;
    private Species species;
    private SpeciesIdentification identification;

    @BeforeEach
    void setUp() {
        image = new WildlifeImage();
        image.setId(1L);
        image.setHasIdentification(false);
        image.setDeleted(false);

        species = new Species();
        species.setId(1L);
        species.setCommonName("东北虎");
        species.setScientificName("Panthera tigris altaica");
        species.setConservationStatus(ConservationStatus.EN);

        identification = new SpeciesIdentification();
        identification.setId(1L);
        identification.setImageId(1L);
        identification.setSpeciesId(1L);
        identification.setIndividualCount(2);
        identification.setIdentificationMethod(IdentificationMethod.HUMAN);
        identification.setVerified(Verified.NO);
    }

    @Test
    @DisplayName("测试提交识别 - 人工识别应自动审核通过")
    void testSubmitIdentification_HumanMethod_ShouldBeVerified() {
        when(imageMapper.selectById(1L)).thenReturn(image);
        when(speciesMapper.selectById(1L)).thenReturn(species);
        when(identificationMapper.insert(any())).thenReturn(1);

        SpeciesIdentification result = identificationService.submitIdentification(identification, 100L);

        assertNotNull(result);
        assertEquals(Verified.YES, result.getVerified());
        assertEquals("东北虎", result.getCommonName());
        assertEquals("Panthera tigris altaica", result.getScientificName());
        assertEquals("100", result.getIdentifiedBy());
        assertNotNull(result.getIdentifiedAt());
        assertNotNull(result.getVerifiedBy());
        assertNotNull(result.getVerifiedAt());

        verify(imageMapper, times(1)).updateById(image);
        assertTrue(image.getHasIdentification());
        verify(notificationService, times(1)).notifyOnIdentification(any(), any());
    }

    @Test
    @DisplayName("测试提交识别 - AI辅助识别需要人工审核")
    void testSubmitIdentification_AiAssistedMethod_ShouldNotBeVerified() {
        identification.setIdentificationMethod(IdentificationMethod.AI_ASSISTED);

        when(imageMapper.selectById(1L)).thenReturn(image);
        when(speciesMapper.selectById(1L)).thenReturn(species);
        when(identificationMapper.insert(any())).thenReturn(1);

        SpeciesIdentification result = identificationService.submitIdentification(identification, 100L);

        assertNotNull(result);
        assertEquals(Verified.NO, result.getVerified());
        assertEquals("100", result.getIdentifiedBy());
        assertNull(result.getVerifiedBy());
        assertNull(result.getVerifiedAt());

        verify(imageMapper, times(1)).updateById(image);
        verify(notificationService, never()).notifyOnIdentification(any(), any());
    }

    @Test
    @DisplayName("测试提交识别 - 图像不存在应抛出异常")
    void testSubmitIdentification_ImageNotFound_ShouldThrowException() {
        when(imageMapper.selectById(1L)).thenReturn(null);

        assertThrows(BusinessException.class, () -> {
            identificationService.submitIdentification(identification, 100L);
        });

        verify(speciesMapper, never()).selectById(anyLong());
        verify(identificationMapper, never()).insert(any());
    }

    @Test
    @DisplayName("测试提交识别 - 物种不存在应抛出异常")
    void testSubmitIdentification_SpeciesNotFound_ShouldThrowException() {
        when(imageMapper.selectById(1L)).thenReturn(image);
        when(speciesMapper.selectById(1L)).thenReturn(null);

        assertThrows(BusinessException.class, () -> {
            identificationService.submitIdentification(identification, 100L);
        });

        verify(identificationMapper, never()).insert(any());
    }

    @Test
    @DisplayName("测试审核识别 - 通过审核")
    void testVerifyIdentification_Approve() {
        identification.setIdentificationMethod(IdentificationMethod.AI_ASSISTED);
        identification.setVerified(Verified.NO);

        when(identificationMapper.selectById(1L)).thenReturn(identification);
        when(speciesMapper.selectById(1L)).thenReturn(species);
        when(identificationMapper.updateById(any())).thenReturn(1);

        SpeciesIdentification result = identificationService.verifyIdentification(1L, 200L, true);

        assertNotNull(result);
        assertEquals(Verified.YES, result.getVerified());
        assertEquals("200", result.getVerifiedBy());
        assertNotNull(result.getVerifiedAt());

        verify(notificationService, times(1)).notifyOnIdentification(any(), any());
    }

    @Test
    @DisplayName("测试审核识别 - 拒绝审核")
    void testVerifyIdentification_Reject() {
        identification.setIdentificationMethod(IdentificationMethod.AI_ASSISTED);
        identification.setVerified(Verified.NO);

        when(identificationMapper.selectById(1L)).thenReturn(identification);
        when(identificationMapper.updateById(any())).thenReturn(1);

        SpeciesIdentification result = identificationService.verifyIdentification(1L, 200L, false);

        assertNotNull(result);
        assertEquals(Verified.NO, result.getVerified());
        assertNull(result.getVerifiedBy());
        assertNull(result.getVerifiedAt());
        assertNotNull(result.getNotes());

        verify(notificationService, never()).notifyOnIdentification(any(), any());
    }

    @Test
    @DisplayName("测试审核识别 - 识别记录不存在应抛出异常")
    void testVerifyIdentification_NotFound_ShouldThrowException() {
        when(identificationMapper.selectById(1L)).thenReturn(null);

        assertThrows(BusinessException.class, () -> {
            identificationService.verifyIdentification(1L, 200L, true);
        });

        verify(identificationMapper, never()).updateById(any());
    }

    @Test
    @DisplayName("测试审核识别 - 已经审核过应抛出异常")
    void testVerifyIdentification_AlreadyVerified_ShouldThrowException() {
        identification.setVerified(Verified.YES);

        when(identificationMapper.selectById(1L)).thenReturn(identification);

        assertThrows(BusinessException.class, () -> {
            identificationService.verifyIdentification(1L, 200L, true);
        });

        verify(identificationMapper, never()).updateById(any());
    }

    @Test
    @DisplayName("测试检查是否有人工验证")
    void testHasHumanVerification() {
        when(identificationMapper.countVerifiedByImageId(1L)).thenReturn(1);

        boolean result = identificationService.hasHumanVerification(1L);

        assertTrue(result);
        verify(identificationMapper, times(1)).countVerifiedByImageId(1L);
    }

    @Test
    @DisplayName("测试检查是否有人工验证 - 没有验证")
    void testHasHumanVerification_NoVerification() {
        when(identificationMapper.countVerifiedByImageId(1L)).thenReturn(0);

        boolean result = identificationService.hasHumanVerification(1L);

        assertFalse(result);
    }

    @Test
    @DisplayName("测试获取待审核识别列表")
    void testGetPendingVerifications() {
        List<SpeciesIdentification> pendingList = new ArrayList<>();
        pendingList.add(identification);

        when(identificationMapper.selectList(any())).thenReturn(pendingList);

        List<SpeciesIdentification> result = identificationService.getPendingVerifications();

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(identificationMapper, times(1)).selectList(any());
    }

    @Test
    @DisplayName("测试获取图像的识别记录")
    void testGetIdentificationsByImage() {
        List<SpeciesIdentification> identifications = new ArrayList<>();
        identifications.add(identification);

        when(identificationMapper.findByImageId(1L)).thenReturn(identifications);

        List<SpeciesIdentification> result = identificationService.getIdentificationsByImage(1L);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(identificationMapper, times(1)).findByImageId(1L);
    }
}
