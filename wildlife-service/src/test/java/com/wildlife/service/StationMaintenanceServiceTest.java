package com.wildlife.service;

import com.wildlife.common.enums.StationStatus;
import com.wildlife.entity.CameraStation;
import com.wildlife.entity.StationVisit;
import com.wildlife.mapper.CameraStationMapper;
import com.wildlife.mapper.StationVisitMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("站点维护服务测试")
class StationMaintenanceServiceTest {

    @Mock
    private CameraStationMapper stationMapper;

    @Mock
    private StationVisitMapper visitMapper;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private StationMaintenanceService maintenanceService;

    private CameraStation station1;
    private CameraStation station2;
    private CameraStation station3;

    @BeforeEach
    void setUp() {
        station1 = new CameraStation();
        station1.setId(1L);
        station1.setStationCode("STN-001");
        station1.setStatus(StationStatus.ACTIVE);
        station1.setLastCheckDate(LocalDate.now().minusDays(31));
        station1.setNeedsMaintenance(false);
        station1.setDeleted(false);

        station2 = new CameraStation();
        station2.setId(2L);
        station2.setStationCode("STN-002");
        station2.setStatus(StationStatus.ACTIVE);
        station2.setLastCheckDate(LocalDate.now().minusDays(15));
        station2.setNeedsMaintenance(false);
        station2.setDeleted(false);

        station3 = new CameraStation();
        station3.setId(3L);
        station3.setStationCode("STN-003");
        station3.setStatus(StationStatus.ACTIVE);
        station3.setLastCheckDate(null);
        station3.setNeedsMaintenance(false);
        station3.setDeleted(false);
    }

    @Test
    @DisplayName("测试检查站点是否需要维护 - 超过30天需要维护")
    void testIsMaintenanceNeeded_Over30Days_ShouldReturnTrue() {
        boolean result = maintenanceService.isMaintenanceNeeded(station1);

        assertTrue(result);
    }

    @Test
    @DisplayName("测试检查站点是否需要维护 - 15天不需要维护")
    void testIsMaintenanceNeeded_15Days_ShouldReturnFalse() {
        boolean result = maintenanceService.isMaintenanceNeeded(station2);

        assertFalse(result);
    }

    @Test
    @DisplayName("测试检查站点是否需要维护 - 没有上次检查日期需要维护")
    void testIsMaintenanceNeeded_NullDate_ShouldReturnTrue() {
        boolean result = maintenanceService.isMaintenanceNeeded(station3);

        assertTrue(result);
    }

    @Test
    @DisplayName("测试标记站点需要维护")
    void testMarkStationForMaintenance() {
        when(stationMapper.updateById(any())).thenReturn(1);

        maintenanceService.markStationForMaintenance(station1);

        assertTrue(station1.getNeedsMaintenance());
        verify(stationMapper, times(1)).updateById(station1);
        verify(notificationService, times(1)).notifyStationNeedsMaintenance(1L);
    }

    @Test
    @DisplayName("测试记录维护巡检")
    void testRecordMaintenanceVisit() {
        StationVisit visit = new StationVisit();
        visit.setStationId(1L);
        visit.setVisitDate(LocalDate.now());

        when(visitMapper.insert(any())).thenReturn(1);
        when(stationMapper.selectById(1L)).thenReturn(station1);
        when(stationMapper.updateById(any())).thenReturn(1);

        maintenanceService.recordMaintenanceVisit(visit);

        verify(visitMapper, times(1)).insert(visit);
        verify(stationMapper, times(1)).selectById(1L);
        verify(stationMapper, times(1)).updateById(station1);
        assertEquals(LocalDate.now(), station1.getLastCheckDate());
        assertFalse(station1.getNeedsMaintenance());
    }

    @Test
    @DisplayName("测试获取需要维护的站点列表")
    void testGetStationsNeedingMaintenance() {
        List<CameraStation> stations = new ArrayList<>();
        stations.add(station1);

        when(stationMapper.selectList(any())).thenReturn(stations);

        List<CameraStation> result = maintenanceService.getStationsNeedingMaintenance();

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(stationMapper, times(1)).selectList(any());
    }

    @Test
    @DisplayName("测试更新上次检查日期")
    void testUpdateLastCheckDate() {
        LocalDate checkDate = LocalDate.now();

        when(stationMapper.selectById(1L)).thenReturn(station1);
        when(stationMapper.updateById(any())).thenReturn(1);

        maintenanceService.updateLastCheckDate(1L, checkDate);

        verify(stationMapper, times(1)).selectById(1L);
        verify(stationMapper, times(1)).updateById(station1);
        assertEquals(checkDate, station1.getLastCheckDate());
        assertFalse(station1.getNeedsMaintenance());
    }

    @Test
    @DisplayName("测试更新上次检查日期 - 站点不存在")
    void testUpdateLastCheckDate_StationNotFound() {
        LocalDate checkDate = LocalDate.now();

        when(stationMapper.selectById(999L)).thenReturn(null);

        maintenanceService.updateLastCheckDate(999L, checkDate);

        verify(stationMapper, times(1)).selectById(999L);
        verify(stationMapper, never()).updateById(any());
    }

    @Test
    @DisplayName("测试检查需要维护的站点定时任务")
    void testCheckStationsNeedingMaintenance() {
        List<CameraStation> stations = new ArrayList<>();
        stations.add(station1);

        when(stationMapper.findStationsNeedingMaintenance()).thenReturn(stations);
        when(stationMapper.updateById(any())).thenReturn(1);

        maintenanceService.checkStationsNeedingMaintenance();

        verify(stationMapper, times(1)).findStationsNeedingMaintenance();
        verify(stationMapper, times(1)).updateById(station1);
        verify(notificationService, times(1)).notifyStationNeedsMaintenance(1L);
        assertTrue(station1.getNeedsMaintenance());
    }

    @Test
    @DisplayName("测试检查需要维护的站点定时任务 - 已经标记为需要维护")
    void testCheckStationsNeedingMaintenance_AlreadyMarked() {
        station1.setNeedsMaintenance(true);

        List<CameraStation> stations = new ArrayList<>();
        stations.add(station1);

        when(stationMapper.findStationsNeedingMaintenance()).thenReturn(stations);

        maintenanceService.checkStationsNeedingMaintenance();

        verify(stationMapper, times(1)).findStationsNeedingMaintenance();
        verify(stationMapper, never()).updateById(any());
        verify(notificationService, never()).notifyStationNeedsMaintenance(anyLong());
    }
}
