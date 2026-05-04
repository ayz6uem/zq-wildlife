package com.wildlife.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wildlife.entity.SpeciesIdentification;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SpeciesIdentificationMapper extends BaseMapper<SpeciesIdentification> {

    @Select("SELECT * FROM t_species_identification WHERE image_id = #{imageId} AND deleted = 0")
    List<SpeciesIdentification> findByImageId(Long imageId);

    @Select("SELECT * FROM t_species_identification WHERE verified = 'NO' AND deleted = 0")
    List<SpeciesIdentification> findPendingVerifications();

    @Select("SELECT COUNT(*) FROM t_species_identification WHERE image_id = #{imageId} AND verified = 'YES' AND deleted = 0")
    int countVerifiedByImageId(Long imageId);

    @Select("SELECT * FROM t_species_identification si JOIN t_species s ON si.species_id = s.id " +
            "WHERE s.conservation_status IN ('CR', 'EN') AND si.deleted = 0 " +
            "AND si.created_at > DATE_SUB(NOW(), INTERVAL 24 HOUR)")
    List<SpeciesIdentification> findRecentHighPriorityIdentifications();
}
