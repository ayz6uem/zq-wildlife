package com.wildlife.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wildlife.entity.ActivityPatternAnalysis;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface ActivityPatternAnalysisMapper extends BaseMapper<ActivityPatternAnalysis> {

    @Select("SELECT HOUR(capture_time) as hour, COUNT(*) as count " +
            "FROM t_wildlife_image i " +
            "JOIN t_species_identification si ON i.id = si.image_id " +
            "WHERE si.species_id = #{speciesId} AND i.deleted = 0 AND si.deleted = 0 " +
            "GROUP BY HOUR(capture_time) ORDER BY hour")
    List<Map<String, Object>> getHourlyDistribution(Long speciesId);

    @Select("SELECT s.id as station_id, s.station_code, COUNT(DISTINCT si.id) as detection_count " +
            "FROM t_species_identification si " +
            "JOIN t_wildlife_image i ON si.image_id = i.id " +
            "JOIN t_camera_station s ON i.station_id = s.id " +
            "WHERE si.species_id = #{speciesId} AND si.deleted = 0 " +
            "GROUP BY s.id, s.station_code")
    List<Map<String, Object>> getStationDistribution(Long speciesId);

    @Select("SELECT " +
            "SUM(CASE WHEN HOUR(i.capture_time) BETWEEN 6 AND 17 THEN 1 ELSE 0 END) as diurnal_count, " +
            "SUM(CASE WHEN HOUR(i.capture_time) BETWEEN 18 AND 23 OR HOUR(i.capture_time) BETWEEN 0 AND 5 THEN 1 ELSE 0 END) as nocturnal_count, " +
            "SUM(CASE WHEN HOUR(i.capture_time) BETWEEN 5 AND 7 OR HOUR(i.capture_time) BETWEEN 17 AND 19 THEN 1 ELSE 0 END) as crepuscular_count, " +
            "COUNT(*) as total_count " +
            "FROM t_species_identification si " +
            "JOIN t_wildlife_image i ON si.image_id = i.id " +
            "WHERE si.species_id = #{speciesId} AND si.deleted = 0 AND i.deleted = 0")
    Map<String, Object> calculateActivityPattern(Long speciesId);
}
