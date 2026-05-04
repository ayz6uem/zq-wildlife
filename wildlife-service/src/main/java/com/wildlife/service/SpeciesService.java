package com.wildlife.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wildlife.common.constant.CacheConstants;
import com.wildlife.common.exception.BusinessException;
import com.wildlife.dto.SpeciesDTO;
import com.wildlife.entity.Species;
import com.wildlife.mapper.SpeciesMapper;
import com.wildlife.common.util.JsonUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SpeciesService {

    private final SpeciesMapper speciesMapper;

    @Cacheable(value = CacheConstants.SPECIES_CACHE, key = "'all'")
    public List<SpeciesDTO> getAllSpecies() {
        List<Species> speciesList = speciesMapper.findAllOrdered();
        return speciesList.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Cacheable(value = CacheConstants.SPECIES_CACHE, key = "#id")
    public SpeciesDTO getSpeciesById(Long id) {
        Species species = speciesMapper.selectById(id);
        if (species == null) {
            throw new BusinessException("物种不存在");
        }
        return toDTO(species);
    }

    @Transactional
    @CacheEvict(value = CacheConstants.SPECIES_CACHE, allEntries = true)
    public SpeciesDTO createSpecies(SpeciesDTO dto) {
        Species species = toEntity(dto);
        speciesMapper.insert(species);
        return toDTO(species);
    }

    @Transactional
    @CacheEvict(value = CacheConstants.SPECIES_CACHE, allEntries = true)
    public SpeciesDTO updateSpecies(Long id, SpeciesDTO dto) {
        Species existing = speciesMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException("物种不存在");
        }

        existing.setCommonName(dto.getCommonName());
        existing.setScientificName(dto.getScientificName());
        existing.setFamily(dto.getFamily());
        existing.setOrderName(dto.getOrderName());
        existing.setConservationStatus(dto.getConservationStatus());
        existing.setBodySize(dto.getBodySize());
        existing.setActivityPattern(dto.getActivityPattern());
        existing.setDescription(dto.getDescription());

        if (dto.getImages() != null) {
            existing.setImages(JsonUtils.toJson(dto.getImages()));
        }

        speciesMapper.updateById(existing);
        return toDTO(existing);
    }

    @Transactional
    @CacheEvict(value = CacheConstants.SPECIES_CACHE, allEntries = true)
    public void deleteSpecies(Long id) {
        Species species = speciesMapper.selectById(id);
        if (species == null) {
            throw new BusinessException("物种不存在");
        }
        species.setDeleted(true);
        speciesMapper.updateById(species);
    }

    public Page<SpeciesDTO> getSpeciesPage(int pageNum, int pageSize) {
        Page<Species> page = new Page<>(pageNum, pageSize);
        Page<Species> result = speciesMapper.selectPage(page,
                new LambdaQueryWrapper<Species>()
                        .eq(Species::getDeleted, false)
                        .orderByAsc(Species::getCommonName)
        );

        Page<SpeciesDTO> dtoPage = new Page<>();
        dtoPage.setRecords(result.getRecords().stream()
                .map(this::toDTO)
                .collect(Collectors.toList()));
        dtoPage.setTotal(result.getTotal());
        dtoPage.setCurrent(result.getCurrent());
        dtoPage.setSize(result.getSize());
        return dtoPage;
    }

    public List<SpeciesDTO> getEndangeredSpecies() {
        List<Species> speciesList = speciesMapper.findEndangeredSpecies();
        return speciesList.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    private SpeciesDTO toDTO(Species species) {
        SpeciesDTO dto = new SpeciesDTO();
        dto.setId(species.getId());
        dto.setCommonName(species.getCommonName());
        dto.setScientificName(species.getScientificName());
        dto.setFamily(species.getFamily());
        dto.setOrderName(species.getOrderName());
        dto.setConservationStatus(species.getConservationStatus());
        dto.setBodySize(species.getBodySize());
        dto.setActivityPattern(species.getActivityPattern());
        dto.setDescription(species.getDescription());

        if (species.getImages() != null) {
            try {
                dto.setImages(JsonUtils.fromJson(species.getImages(), new com.fasterxml.jackson.core.type.TypeReference<List<String>>() {
                }));
            } catch (Exception e) {
                log.warn("Failed to parse species images JSON: {}", species.getImages());
            }
        }

        return dto;
    }

    private Species toEntity(SpeciesDTO dto) {
        Species species = new Species();
        species.setCommonName(dto.getCommonName());
        species.setScientificName(dto.getScientificName());
        species.setFamily(dto.getFamily());
        species.setOrderName(dto.getOrderName());
        species.setConservationStatus(dto.getConservationStatus());
        species.setBodySize(dto.getBodySize());
        species.setActivityPattern(dto.getActivityPattern());
        species.setDescription(dto.getDescription());
        species.setDeleted(false);

        if (dto.getImages() != null) {
            species.setImages(JsonUtils.toJson(dto.getImages()));
        }

        return species;
    }
}
