package com.wildlife.service;

import com.wildlife.common.enums.ConservationStatus;
import com.wildlife.common.enums.Verified;
import com.wildlife.entity.Species;
import com.wildlife.entity.SpeciesIdentification;
import com.wildlife.entity.SurveyProject;
import com.wildlife.entity.User;
import com.wildlife.mapper.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final SpeciesIdentificationMapper identificationMapper;
    private final SpeciesMapper speciesMapper;
    private final CameraStationMapper stationMapper;
    private final SurveyProjectMapper projectMapper;
    private final UserMapper userMapper;

    private static final List<ConservationStatus> HIGH_PRIORITY_STATUSES =
            List.of(ConservationStatus.CR, ConservationStatus.EN);

    @Scheduled(cron = "0 0 * * * ?")
    public void checkHighPriorityIdentifications() {
        log.info("Starting high priority identification check at {}", LocalDateTime.now());

        List<SpeciesIdentification> recentIdentifications =
                identificationMapper.findRecentHighPriorityIdentifications();

        for (SpeciesIdentification identification : recentIdentifications) {
            Species species = speciesMapper.selectById(identification.getSpeciesId());
            if (species != null && HIGH_PRIORITY_STATUSES.contains(species.getConservationStatus())) {
                notifyProjectManager(identification, species);
            }
        }
    }

    public void notifyOnIdentification(SpeciesIdentification identification, Species species) {
        if (HIGH_PRIORITY_STATUSES.contains(species.getConservationStatus())) {
            log.warn("High priority species detected: {} ({})",
                    species.getCommonName(), species.getConservationStatus());
            notifyProjectManager(identification, species);
        }
    }

    private void notifyProjectManager(SpeciesIdentification identification, Species species) {
        String message = String.format(
                "高保护等级物种出现通知：%s (%s) 在站点被检测到",
                species.getCommonName(),
                species.getConservationStatus().getDescription()
        );

        log.info("NOTIFICATION: {}", message);

        List<User> projectManagers = userMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<User>()
                        .eq(User::getRole, "PROJECT_MANAGER")
                        .eq(User::getEnabled, true)
        );

        for (User manager : projectManagers) {
            sendNotification(manager, message, species, identification);
        }
    }

    private void sendNotification(User user, String message, Species species, SpeciesIdentification identification) {
        log.info("Sending notification to user {} ({}) for species {} - {}",
                user.getUsername(), user.getEmail(), species.getCommonName(), message);
    }

    public void notifyStationNeedsMaintenance(Long stationId) {
        String message = String.format("站点 %d 超过30天未检查，需要维护", stationId);
        log.warn("Maintenance notification: {}", message);

        List<User> fieldWorkers = userMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<User>()
                        .in(User::getRole, "FIELD_WORKER", "PROJECT_MANAGER")
                        .eq(User::getEnabled, true)
        );

        for (User worker : fieldWorkers) {
            log.info("Sending maintenance notification to user {}", worker.getUsername());
        }
    }
}
