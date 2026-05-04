package com.wildlife.service;

import com.wildlife.common.enums.ConservationStatus;
import com.wildlife.common.enums.Verified;
import com.wildlife.entity.Species;
import com.wildlife.entity.SpeciesIdentification;
import com.wildlife.entity.User;
import com.wildlife.mapper.*;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("通知服务测试")
class NotificationServiceTest {

    @Mock
    private SpeciesIdentificationMapper identificationMapper;

    @Mock
    private SpeciesMapper speciesMapper;

    @Mock
    private CameraStationMapper stationMapper;

    @Mock
    private SurveyProjectMapper projectMapper;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private NotificationService notificationService;

    private Species endangeredSpecies;
    private Species vulnerableSpecies;
    private Species leastConcernSpecies;
    private SpeciesIdentification identification;
    private User projectManager;
    private User fieldWorker;

    @BeforeEach
    void setUp() {
        endangeredSpecies = new Species();
        endangeredSpecies.setId(1L);
        endangeredSpecies.setCommonName("东北虎");
        endangeredSpecies.setScientificName("Panthera tigris altaica");
        endangeredSpecies.setConservationStatus(ConservationStatus.EN);

        vulnerableSpecies = new Species();
        vulnerableSpecies.setId(2L);
        vulnerableSpecies.setCommonName("大熊猫");
        vulnerableSpecies.setScientificName("Ailuropoda melanoleuca");
        vulnerableSpecies.setConservationStatus(ConservationStatus.VU);

        leastConcernSpecies = new Species();
        leastConcernSpecies.setId(3L);
        leastConcernSpecies.setCommonName("野猪");
        leastConcernSpecies.setScientificName("Sus scrofa");
        leastConcernSpecies.setConservationStatus(ConservationStatus.LC);

        identification = new SpeciesIdentification();
        identification.setId(1L);
        identification.setSpeciesId(1L);
        identification.setImageId(100L);
        identification.setVerified(Verified.YES);

        projectManager = new User();
        projectManager.setId(1L);
        projectManager.setUsername("manager");
        projectManager.setEmail("manager@example.com");
        projectManager.setRole("PROJECT_MANAGER");
        projectManager.setEnabled(true);

        fieldWorker = new User();
        fieldWorker.setId(2L);
        fieldWorker.setUsername("worker");
        fieldWorker.setEmail("worker@example.com");
        fieldWorker.setRole("FIELD_WORKER");
        fieldWorker.setEnabled(true);
    }

    @Test
    @DisplayName("测试高优先级识别检查 - 濒危物种应触发通知")
    void testCheckHighPriorityIdentifications_EndangeredSpecies_ShouldNotify() {
        List<SpeciesIdentification> recentIdentifications = new ArrayList<>();
        recentIdentifications.add(identification);

        List<User> managers = new ArrayList<>();
        managers.add(projectManager);

        when(identificationMapper.findRecentHighPriorityIdentifications()).thenReturn(recentIdentifications);
        when(speciesMapper.selectById(1L)).thenReturn(endangeredSpecies);
        when(userMapper.selectList(any())).thenReturn(managers);

        notificationService.checkHighPriorityIdentifications();

        verify(identificationMapper, times(1)).findRecentHighPriorityIdentifications();
        verify(speciesMapper, times(1)).selectById(1L);
        verify(userMapper, times(1)).selectList(any());
    }

    @Test
    @DisplayName("测试高优先级识别检查 - 非濒危物种不应触发通知")
    void testCheckHighPriorityIdentifications_LeastConcernSpecies_ShouldNotNotify() {
        identification.setSpeciesId(3L);
        List<SpeciesIdentification> recentIdentifications = new ArrayList<>();
        recentIdentifications.add(identification);

        when(identificationMapper.findRecentHighPriorityIdentifications()).thenReturn(recentIdentifications);
        when(speciesMapper.selectById(3L)).thenReturn(leastConcernSpecies);

        notificationService.checkHighPriorityIdentifications();

        verify(identificationMapper, times(1)).findRecentHighPriorityIdentifications();
        verify(speciesMapper, times(1)).selectById(3L);
        verify(userMapper, never()).selectList(any());
    }

    @Test
    @DisplayName("测试高优先级识别检查 - 空列表")
    void testCheckHighPriorityIdentifications_EmptyList() {
        when(identificationMapper.findRecentHighPriorityIdentifications()).thenReturn(new ArrayList<>());

        notificationService.checkHighPriorityIdentifications();

        verify(identificationMapper, times(1)).findRecentHighPriorityIdentifications();
        verify(speciesMapper, never()).selectById(any());
        verify(userMapper, never()).selectList(any());
    }

    @Test
    @DisplayName("测试识别通知 - 濒危物种应触发通知")
    void testNotifyOnIdentification_EndangeredSpecies_ShouldNotify() {
        List<User> managers = new ArrayList<>();
        managers.add(projectManager);

        when(userMapper.selectList(any())).thenReturn(managers);

        notificationService.notifyOnIdentification(identification, endangeredSpecies);

        verify(userMapper, times(1)).selectList(any());
    }

    @Test
    @DisplayName("测试识别通知 - 无危物种不应触发通知")
    void testNotifyOnIdentification_LeastConcernSpecies_ShouldNotNotify() {
        notificationService.notifyOnIdentification(identification, leastConcernSpecies);

        verify(userMapper, never()).selectList(any());
    }

    @Test
    @DisplayName("测试识别通知 - 易危物种不应触发通知")
    void testNotifyOnIdentification_VulnerableSpecies_ShouldNotNotify() {
        notificationService.notifyOnIdentification(identification, vulnerableSpecies);

        verify(userMapper, never()).selectList(any());
    }

    @Test
    @DisplayName("测试站点维护通知")
    void testNotifyStationNeedsMaintenance() {
        List<User> workers = new ArrayList<>();
        workers.add(projectManager);
        workers.add(fieldWorker);

        when(userMapper.selectList(any())).thenReturn(workers);

        notificationService.notifyStationNeedsMaintenance(1L);

        verify(userMapper, times(1)).selectList(any());
    }

    @Test
    @DisplayName("测试站点维护通知 - 没有相关用户")
    void testNotifyStationNeedsMaintenance_NoUsers() {
        when(userMapper.selectList(any())).thenReturn(new ArrayList<>());

        notificationService.notifyStationNeedsMaintenance(1L);

        verify(userMapper, times(1)).selectList(any());
    }

    @Test
    @DisplayName("测试高优先级识别检查 - 物种不存在")
    void testCheckHighPriorityIdentifications_SpeciesNotFound() {
        List<SpeciesIdentification> recentIdentifications = new ArrayList<>();
        recentIdentifications.add(identification);

        when(identificationMapper.findRecentHighPriorityIdentifications()).thenReturn(recentIdentifications);
        when(speciesMapper.selectById(1L)).thenReturn(null);

        notificationService.checkHighPriorityIdentifications();

        verify(identificationMapper, times(1)).findRecentHighPriorityIdentifications();
        verify(speciesMapper, times(1)).selectById(1L);
        verify(userMapper, never()).selectList(any());
    }

    @Test
    @DisplayName("测试极危物种(CR)应触发通知")
    void testNotifyOnIdentification_CriticallyEndangered_ShouldNotify() {
        Species crSpecies = new Species();
        crSpecies.setId(4L);
        crSpecies.setCommonName("白鱀豚");
        crSpecies.setScientificName("Lipotes vexillifer");
        crSpecies.setConservationStatus(ConservationStatus.CR);

        List<User> managers = new ArrayList<>();
        managers.add(projectManager);

        when(userMapper.selectList(any())).thenReturn(managers);

        notificationService.notifyOnIdentification(identification, crSpecies);

        verify(userMapper, times(1)).selectList(any());
    }

    @Test
    @DisplayName("测试野外灭绝(EW)不应触发通知")
    void testNotifyOnIdentification_ExtinctInWild_ShouldNotNotify() {
        Species ewSpecies = new Species();
        ewSpecies.setId(5L);
        ewSpecies.setCommonName("麋鹿");
        ewSpecies.setScientificName("Elaphurus davidianus");
        ewSpecies.setConservationStatus(ConservationStatus.EW);

        notificationService.notifyOnIdentification(identification, ewSpecies);

        verify(userMapper, never()).selectList(any());
    }

    @Test
    @DisplayName("测试灭绝(EX)不应触发通知")
    void testNotifyOnIdentification_Extinct_ShouldNotNotify() {
        Species exSpecies = new Species();
        exSpecies.setId(6L);
        exSpecies.setCommonName("渡渡鸟");
        exSpecies.setScientificName("Raphus cucullatus");
        exSpecies.setConservationStatus(ConservationStatus.EX);

        notificationService.notifyOnIdentification(identification, exSpecies);

        verify(userMapper, never()).selectList(any());
    }
}
