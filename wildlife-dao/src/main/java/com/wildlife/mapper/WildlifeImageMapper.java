package com.wildlife.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.wildlife.entity.WildlifeImage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface WildlifeImageMapper extends BaseMapper<WildlifeImage> {

    @Select("SELECT * FROM t_wildlife_image WHERE has_identification = 0 AND deleted = 0 " +
            "ORDER BY capture_date DESC, capture_time DESC")
    List<WildlifeImage> findPendingIdentifications();

    @Select("SELECT * FROM t_wildlife_image WHERE station_id = #{stationId} AND deleted = 0 " +
            "ORDER BY capture_date DESC, capture_time DESC")
    List<WildlifeImage> findByStationId(Long stationId);

    @Select("SELECT * FROM t_wildlife_image WHERE station_id = #{stationId} " +
            "AND capture_date = #{captureDate} AND capture_time >= #{startTime} " +
            "AND capture_time < #{endTime} AND deleted = 0 ORDER BY capture_time")
    List<WildlifeImage> findImagesInSameSecond(@Param("stationId") Long stationId,
                                                  @Param("captureDate") LocalDate captureDate,
                                                  @Param("startTime") java.time.LocalTime startTime,
                                                  @Param("endTime") java.time.LocalTime endTime);

    IPage<WildlifeImage> searchWithConditions(IPage<WildlifeImage> page,
                                                @Param(Constants.WRAPPER) Wrapper<WildlifeImage> wrapper);
}
