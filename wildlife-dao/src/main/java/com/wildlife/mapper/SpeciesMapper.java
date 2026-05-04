package com.wildlife.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wildlife.entity.Species;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SpeciesMapper extends BaseMapper<Species> {

    @Select("SELECT * FROM t_species WHERE conservation_status IN ('CR', 'EN') AND deleted = 0")
    List<Species> findEndangeredSpecies();

    @Select("SELECT * FROM t_species WHERE deleted = 0 ORDER BY common_name")
    List<Species> findAllOrdered();

    @Select("SELECT DISTINCT s.* FROM t_species s " +
            "JOIN t_species_identification si ON s.id = si.species_id " +
            "WHERE si.station_id = #{stationId} AND si.deleted = 0 AND s.deleted = 0")
    List<Species> findByStationId(Long stationId);
}
