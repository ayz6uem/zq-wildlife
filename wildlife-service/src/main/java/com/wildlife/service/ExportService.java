package com.wildlife.service;

import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wildlife.entity.*;
import com.wildlife.excel.ImageExportData;
import com.wildlife.excel.SpeciesExportData;
import com.wildlife.excel.StationExportData;
import com.wildlife.mapper.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.OutputStream;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExportService {

    private final WildlifeImageMapper imageMapper;
    private final SpeciesIdentificationMapper identificationMapper;
    private final CameraStationMapper stationMapper;
    private final SurveyProjectMapper projectMapper;
    private final SpeciesMapper speciesMapper;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");

    public void exportImageData(OutputStream outputStream, Long projectId, Long stationId,
                                java.time.LocalDate startDate, java.time.LocalDate endDate) {
        List<WildlifeImage> images;
        LambdaQueryWrapper<WildlifeImage> queryWrapper = new LambdaQueryWrapper<WildlifeImage>()
                .eq(WildlifeImage::getDeleted, false)
                .orderByDesc(WildlifeImage::getCaptureDate, WildlifeImage::getCaptureTime);

        if (stationId != null) {
            queryWrapper.eq(WildlifeImage::getStationId, stationId);
        }
        if (startDate != null) {
            queryWrapper.ge(WildlifeImage::getCaptureDate, startDate);
        }
        if (endDate != null) {
            queryWrapper.le(WildlifeImage::getCaptureDate, endDate);
        }

        images = imageMapper.selectList(queryWrapper);

        List<Long> imageIds = images.stream()
                .map(WildlifeImage::getId)
                .collect(Collectors.toList());

        Map<Long, List<SpeciesIdentification>> identificationsMap = new java.util.HashMap<>();
        if (!imageIds.isEmpty()) {
            List<SpeciesIdentification> identifications = identificationMapper.selectList(
                    new LambdaQueryWrapper<SpeciesIdentification>()
                            .in(SpeciesIdentification::getImageId, imageIds)
                            .eq(SpeciesIdentification::getDeleted, false)
            );
            identificationsMap = identifications.stream()
                    .collect(Collectors.groupingBy(SpeciesIdentification::getImageId));
        }

        Map<Long, CameraStation> stationMap = stationMapper.selectList(
                        new LambdaQueryWrapper<CameraStation>().eq(CameraStation::getDeleted, false))
                .stream()
                .collect(Collectors.toMap(CameraStation::getId, s -> s));

        List<ImageExportData> exportData = new ArrayList<>();
        for (WildlifeImage image : images) {
            List<SpeciesIdentification> identifications = identificationsMap.getOrDefault(image.getId(), List.of());

            if (identifications.isEmpty()) {
                ImageExportData data = createExportData(image, null, stationMap);
                exportData.add(data);
            } else {
                for (SpeciesIdentification identification : identifications) {
                    ImageExportData data = createExportData(image, identification, stationMap);
                    exportData.add(data);
                }
            }
        }

        EasyExcel.write(outputStream, ImageExportData.class)
                .sheet("图像数据")
                .doWrite(exportData);

        log.info("Exported {} image records", exportData.size());
    }

    private ImageExportData createExportData(WildlifeImage image, SpeciesIdentification identification,
                                              Map<Long, CameraStation> stationMap) {
        ImageExportData data = new ImageExportData();

        CameraStation station = stationMap.get(image.getStationId());
        data.setStationCode(station != null ? station.getStationCode() : "Unknown");

        if (image.getCaptureDate() != null) {
            data.setCaptureDate(image.getCaptureDate().format(DATE_FORMATTER));
        }
        if (image.getCaptureTime() != null) {
            data.setCaptureTime(image.getCaptureTime().format(TIME_FORMATTER));
        }

        data.setFileName(image.getFileName());
        data.setTemperature(image.getTemperature());
        data.setMoonPhase(image.getMoonPhase() != null ? image.getMoonPhase().getDescription() : null);
        data.setTriggerType(image.getTriggerType() != null ? image.getTriggerType().getDescription() : null);

        if (identification != null) {
            data.setCommonName(identification.getCommonName());
            data.setScientificName(identification.getScientificName());
            data.setIndividualCount(identification.getIndividualCount());
            data.setAgeClass(identification.getAgeClass() != null ? identification.getAgeClass().getDescription() : null);
            data.setSex(identification.getSex() != null ? identification.getSex().getDescription() : null);
            data.setBehavior(identification.getBehavior() != null ? identification.getBehavior().getDescription() : null);
            data.setIdentificationMethod(identification.getIdentificationMethod() != null ?
                    identification.getIdentificationMethod().getDescription() : null);
            data.setConfidence(identification.getConfidence() != null ?
                    identification.getConfidence().getDescription() : null);
            data.setVerified(identification.getVerified() != null ?
                    (identification.getVerified() == com.wildlife.common.enums.Verified.YES ? "是" : "否") : null);
        }

        return data;
    }

    public void exportStationData(OutputStream outputStream, Long projectId) {
        List<CameraStation> stations;
        LambdaQueryWrapper<CameraStation> queryWrapper = new LambdaQueryWrapper<CameraStation>()
                .eq(CameraStation::getDeleted, false)
                .orderByAsc(CameraStation::getStationCode);

        if (projectId != null) {
            queryWrapper.eq(CameraStation::getProjectId, projectId);
        }

        stations = stationMapper.selectList(queryWrapper);

        Map<Long, SurveyProject> projectMap = projectMapper.selectList(
                        new LambdaQueryWrapper<SurveyProject>().eq(SurveyProject::getDeleted, false))
                .stream()
                .collect(Collectors.toMap(SurveyProject::getId, p -> p));

        List<StationExportData> exportData = new ArrayList<>();
        for (CameraStation station : stations) {
            StationExportData data = new StationExportData();

            SurveyProject project = projectMap.get(station.getProjectId());
            data.setProjectName(project != null ? project.getName() : null);
            data.setStationCode(station.getStationCode());

            if (station.getLocation() != null) {
                try {
                    com.wildlife.dto.LocationDTO location = com.wildlife.common.util.JsonUtils.fromJson(
                            station.getLocation(), com.wildlife.dto.LocationDTO.class);
                    if (location != null) {
                        data.setLongitude(location.getLongitude());
                        data.setLatitude(location.getLatitude());
                        data.setElevation(location.getElevation());
                    }
                } catch (Exception e) {
                    log.warn("Failed to parse location JSON: {}", station.getLocation());
                }
            }

            data.setHabitatType(station.getHabitatType() != null ?
                    station.getHabitatType().getDescription() : null);
            data.setCanopyCover(station.getCanopyCover());
            data.setDistanceToWater(station.getDistanceToWater());
            data.setDistanceToRoad(station.getDistanceToRoad());
            data.setInstallationDate(station.getInstallationDate() != null ?
                    station.getInstallationDate().format(DATE_FORMATTER) : null);
            data.setCameraModel(station.getCameraModel());
            data.setCameraHeight(station.getCameraHeight());
            data.setBaitType(station.getBaitType() != null ?
                    station.getBaitType().getDescription() : null);
            data.setStatus(station.getStatus() != null ?
                    station.getStatus().getDescription() : null);
            data.setLastCheckDate(station.getLastCheckDate() != null ?
                    station.getLastCheckDate().format(DATE_FORMATTER) : null);
            data.setLastImageDate(station.getLastImageDate() != null ?
                    station.getLastImageDate().format(DATE_FORMATTER) : null);
            data.setNeedsMaintenance(Boolean.TRUE.equals(station.getNeedsMaintenance()) ? "是" : "否");

            exportData.add(data);
        }

        EasyExcel.write(outputStream, StationExportData.class)
                .sheet("站点数据")
                .doWrite(exportData);

        log.info("Exported {} station records", exportData.size());
    }

    public void exportSpeciesData(OutputStream outputStream) {
        List<Species> speciesList = speciesMapper.findAllOrdered();

        List<SpeciesExportData> exportData = new ArrayList<>();
        for (Species species : speciesList) {
            SpeciesExportData data = new SpeciesExportData();
            data.setCommonName(species.getCommonName());
            data.setScientificName(species.getScientificName());
            data.setFamily(species.getFamily());
            data.setOrderName(species.getOrderName());
            data.setConservationStatus(species.getConservationStatus() != null ?
                    species.getConservationStatus().getDescription() : null);
            data.setBodySize(species.getBodySize() != null ?
                    species.getBodySize().getDescription() : null);
            data.setActivityPattern(species.getActivityPattern() != null ?
                    species.getActivityPattern().getDescription() : null);
            data.setDescription(species.getDescription());

            exportData.add(data);
        }

        EasyExcel.write(outputStream, SpeciesExportData.class)
                .sheet("物种目录")
                .doWrite(exportData);

        log.info("Exported {} species records", exportData.size());
    }
}
