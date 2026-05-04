package com.wildlife.service;

import com.wildlife.common.enums.ActivityPattern;
import com.wildlife.common.enums.ConservationStatus;
import com.wildlife.entity.Species;
import com.wildlife.mapper.SpeciesMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("物种服务测试")
class SpeciesServiceTest {

    @Mock
    private SpeciesMapper speciesMapper;

    @InjectMocks
    private SpeciesService speciesService;

    private Species species1;
    private Species species2;
    private Species species3;

    @BeforeEach
    void setUp() {
        species1 = new Species();
        species1.setId(1L);
        species1.setCommonName("东北虎");
        species1.setScientificName("Panthera tigris altaica");
        species1.setFamily("猫科");
        species1.setOrder("食肉目");
        species1.setConservationStatus(ConservationStatus.EN);
        species1.setBodySize(com.wildlife.common.enums.BodySize.LARGE);
        species1.setActivityPattern(ActivityPattern.NOCTURNAL);
        species1.setDescription("大型猫科动物，主要分布在俄罗斯远东地区和中国东北");
        species1.setDeleted(false);

        species2 = new Species();
        species2.setId(2L);
        species2.setCommonName("大熊猫");
        species2.setScientificName("Ailuropoda melanoleuca");
        species2.setFamily("熊科");
        species2.setOrder("食肉目");
        species2.setConservationStatus(ConservationStatus.VU);
        species2.setBodySize(com.wildlife.common.enums.BodySize.LARGE);
        species2.setActivityPattern(ActivityPattern.DIURNAL);
        species2.setDescription("中国特有物种，以竹子为食");
        species2.setDeleted(false);

        species3 = new Species();
        species3.setId(3L);
        species3.setCommonName("野猪");
        species3.setScientificName("Sus scrofa");
        species3.setFamily("猪科");
        species3.setOrder("偶蹄目");
        species3.setConservationStatus(ConservationStatus.LC);
        species3.setBodySize(com.wildlife.common.enums.BodySize.MEDIUM);
        species3.setActivityPattern(ActivityPattern.NOCTURNAL);
        species3.setDescription("广泛分布的野生猪类");
        species3.setDeleted(false);
    }

    @Test
    @DisplayName("测试获取所有物种列表")
    void testGetAllSpecies() {
        List<Species> speciesList = new ArrayList<>();
        speciesList.add(species1);
        speciesList.add(species2);
        speciesList.add(species3);

        when(speciesMapper.selectList(any())).thenReturn(speciesList);

        List<Species> result = speciesService.getAllSpecies();

        assertNotNull(result);
        assertEquals(3, result.size());
        verify(speciesMapper, times(1)).selectList(any());
    }

    @Test
    @DisplayName("测试获取所有物种列表 - 空列表")
    void testGetAllSpecies_Empty() {
        when(speciesMapper.selectList(any())).thenReturn(new ArrayList<>());

        List<Species> result = speciesService.getAllSpecies();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("测试根据ID获取物种 - 存在")
    void testGetSpeciesById_Exists() {
        when(speciesMapper.selectById(1L)).thenReturn(species1);

        Species result = speciesService.getSpeciesById(1L);

        assertNotNull(result);
        assertEquals("东北虎", result.getCommonName());
        assertEquals("Panthera tigris altaica", result.getScientificName());
        assertEquals(ConservationStatus.EN, result.getConservationStatus());
    }

    @Test
    @DisplayName("测试根据ID获取物种 - 不存在")
    void testGetSpeciesById_NotExists() {
        when(speciesMapper.selectById(999L)).thenReturn(null);

        Species result = speciesService.getSpeciesById(999L);

        assertNull(result);
    }

    @Test
    @DisplayName("测试创建物种")
    void testCreateSpecies() {
        when(speciesMapper.insert(any())).thenReturn(1);

        Species result = speciesService.createSpecies(species1);

        assertNotNull(result);
        verify(speciesMapper, times(1)).insert(species1);
    }

    @Test
    @DisplayName("测试更新物种 - 存在")
    void testUpdateSpecies_Exists() {
        Species updatedSpecies = new Species();
        updatedSpecies.setId(1L);
        updatedSpecies.setCommonName("西伯利亚虎");
        updatedSpecies.setScientificName("Panthera tigris altaica");

        when(speciesMapper.selectById(1L)).thenReturn(species1);
        when(speciesMapper.updateById(any())).thenReturn(1);

        Species result = speciesService.updateSpecies(1L, updatedSpecies);

        assertNotNull(result);
        assertEquals("西伯利亚虎", result.getCommonName());
        verify(speciesMapper, times(1)).updateById(any());
    }

    @Test
    @DisplayName("测试更新物种 - 不存在")
    void testUpdateSpecies_NotExists() {
        when(speciesMapper.selectById(999L)).thenReturn(null);

        Species result = speciesService.updateSpecies(999L, species1);

        assertNull(result);
        verify(speciesMapper, never()).updateById(any());
    }

    @Test
    @DisplayName("测试删除物种")
    void testDeleteSpecies() {
        when(speciesMapper.deleteById(1L)).thenReturn(1);

        boolean result = speciesService.deleteSpecies(1L);

        assertTrue(result);
        verify(speciesMapper, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("测试删除物种 - 不存在")
    void testDeleteSpecies_NotExists() {
        when(speciesMapper.deleteById(999L)).thenReturn(0);

        boolean result = speciesService.deleteSpecies(999L);

        assertFalse(result);
    }

    @Test
    @DisplayName("测试搜索物种 - 按中文名")
    void testSearchSpecies_ByCommonName() {
        List<Species> speciesList = new ArrayList<>();
        speciesList.add(species1);

        when(speciesMapper.selectList(any())).thenReturn(speciesList);

        List<Species> result = speciesService.searchSpecies("东北虎");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("东北虎", result.get(0).getCommonName());
    }

    @Test
    @DisplayName("测试搜索物种 - 按学名")
    void testSearchSpecies_ByScientificName() {
        List<Species> speciesList = new ArrayList<>();
        speciesList.add(species2);

        when(speciesMapper.selectList(any())).thenReturn(speciesList);

        List<Species> result = speciesService.searchSpecies("Ailuropoda");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("大熊猫", result.get(0).getCommonName());
    }

    @Test
    @DisplayName("测试搜索物种 - 空关键词返回所有")
    void testSearchSpecies_EmptyKeyword() {
        List<Species> speciesList = new ArrayList<>();
        speciesList.add(species1);
        speciesList.add(species2);
        speciesList.add(species3);

        when(speciesMapper.selectList(any())).thenReturn(speciesList);

        List<Species> result = speciesService.searchSpecies("");

        assertNotNull(result);
        assertEquals(3, result.size());
    }

    @Test
    @DisplayName("测试搜索物种 - null关键词返回所有")
    void testSearchSpecies_NullKeyword() {
        List<Species> speciesList = new ArrayList<>();
        speciesList.add(species1);
        speciesList.add(species2);

        when(speciesMapper.selectList(any())).thenReturn(speciesList);

        List<Species> result = speciesService.searchSpecies(null);

        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    @DisplayName("测试获取濒危物种")
    void testGetEndangeredSpecies() {
        List<Species> endangeredList = new ArrayList<>();
        endangeredList.add(species1);

        when(speciesMapper.findEndangeredSpecies()).thenReturn(endangeredList);

        List<Species> result = speciesService.getEndangeredSpecies();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("东北虎", result.get(0).getCommonName());
        verify(speciesMapper, times(1)).findEndangeredSpecies();
    }

    @Test
    @DisplayName("测试按保护等级获取物种")
    void testGetSpeciesByConservationStatus() {
        List<Species> vuList = new ArrayList<>();
        vuList.add(species2);

        when(speciesMapper.selectList(any())).thenReturn(vuList);

        List<Species> result = speciesService.getSpeciesByConservationStatus(ConservationStatus.VU);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("大熊猫", result.get(0).getCommonName());
    }

    @Test
    @DisplayName("测试按活动模式获取物种")
    void testGetSpeciesByActivityPattern() {
        List<Species> nocturnalList = new ArrayList<>();
        nocturnalList.add(species1);
        nocturnalList.add(species3);

        when(speciesMapper.selectList(any())).thenReturn(nocturnalList);

        List<Species> result = speciesService.getSpeciesByActivityPattern(ActivityPattern.NOCTURNAL);

        assertNotNull(result);
        assertEquals(2, result.size());
    }
}
