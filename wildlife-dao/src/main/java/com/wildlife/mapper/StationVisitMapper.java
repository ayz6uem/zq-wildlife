package com.wildlife.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wildlife.entity.StationVisit;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface StationVisitMapper extends BaseMapper<StationVisit> {

    @Select("SELECT * FROM t_station_visit WHERE station_id = #{stationId} AND deleted = 0 ORDER BY visit_date DESC")
    List<StationVisit> findByStationId(Long stationId);

    @Select("SELECT MAX(visit_date) FROM t_station_visit WHERE station_id = #{stationId} AND deleted = 0")
    java.time.LocalDate findLastVisitDateByStationId(Long stationId);
}
