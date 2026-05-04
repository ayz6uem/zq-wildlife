package com.wildlife.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.wildlife.entity.CameraStation;
import com.wildlife.entity.StationVisit;
import com.wildlife.mapper.CameraStationMapper;
import com.wildlife.mapper.StationVisitMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class StationMaintenanceService {

    private final CameraStationMapper stationMapper;
    private final StationVisitMapper visitMapper;
    private final NotificationService notificationService;

    private static final int MAINTENANCE_THRESHOLD_DAYS = 30;

    @Scheduled(cron = "0 0 8 * * ?")
    @Transactional
    public void checkStationsNeedingMaintenance() {
        log.info("Checking stations for maintenance at {}", LocalDate.now());

        List<CameraStation> stations = stationMapper.findStationsNeedingMaintenance();

        for (CameraStation station : stations) {
            if (!Boolean.TRUE.equals(station.getNeedsMaintenance())) {
                markStationForMaintenance(station);
            }
        }
    }

    @Transactional
    public void markStationForMaintenance(CameraStation station) {
        station.setNeedsMaintenance(true);
        stationMapper.updateById(station);

        log.warn("Station {} marked for maintenance (last check: {})",
                station.getStationCode(), station.getLastCheckDate());

        notificationService.notifyStationNeedsMaintenance(station.getId());
    }

    @Transactional
    public void recordMaintenanceVisit(StationVisit visit) {
        visitMapper.insert(visit);

        CameraStation station = stationMapper.selectById(visit.getStationId());
        if (station != null) {
            station.setLastCheckDate(visit.getVisitDate());
            station.setNeedsMaintenance(false);
            stationMapper.updateById(station);
        }
    }

    public boolean isMaintenanceNeeded(CameraStation station) {
        if (station.getLastCheckDate() == null) {
            return true;
        }

        LocalDate threshold = LocalDate.now().minusDays(MAINTENANCE_THRESHOLD_DAYS);
        return station.getLastCheckDate().isBefore(threshold);
    }

    public List<CameraStation> getStationsNeedingMaintenance() {
        return stationMapper.selectList(
                new LambdaQueryWrapper<CameraStation>()
                        .eq(CameraStation::getNeedsMaintenance, true)
                        .eq(CameraStation::getDeleted, false)
        );
    }

    @Transactional
    public void updateLastCheckDate(Long stationId, LocalDate checkDate) {
        CameraStation station = stationMapper.selectById(stationId);
        if (station != null) {
            station.setLastCheckDate(checkDate);
            station.setNeedsMaintenance(false);
            stationMapper.updateById(station);
        }
    }
}
