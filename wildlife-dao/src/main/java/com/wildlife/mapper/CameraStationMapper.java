package com.wildlife.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wildlife.dto.StationMapDTO;
import com.wildlife.entity.CameraStation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CameraStationMapper extends BaseMapper<CameraStation> {

    @Select("SELECT s.id, s.station_code, s.status, s.habitat_type, s.project_id, p.name as project_name " +
            "FROM t_camera_station s LEFT JOIN t_survey_project p ON s.project_id = p.id " +
            "WHERE s.deleted = 0")
    List<StationMapDTO> findAllMapStations();

    @Select("SELECT * FROM t_camera_station WHERE last_check_date < DATE_SUB(CURDATE(), INTERVAL 30 DAY) " +
            "AND status = 'ACTIVE' AND deleted = 0")
    List<CameraStation> findStationsNeedingMaintenance();

    @Select("SELECT COUNT(*) FROM t_camera_station WHERE project_id = #{projectId} AND deleted = 0")
    int countByProjectId(Long projectId);
}
