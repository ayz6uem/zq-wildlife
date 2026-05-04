package com.wildlife.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wildlife.common.result.Result;
import com.wildlife.dto.ProjectDTO;
import com.wildlife.entity.SurveyProject;
import com.wildlife.mapper.SurveyProjectMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final SurveyProjectMapper projectMapper;

    @PostMapping
    public ResponseEntity<Result<SurveyProject>> createProject(@Valid @RequestBody ProjectDTO dto) {
        SurveyProject project = new SurveyProject();
        project.setName(dto.getName());
        project.setRegion(dto.getRegion());
        project.setProtectedArea(dto.getProtectedArea());
        project.setPrincipalInvestigator(dto.getPrincipalInvestigator());
        project.setStartDate(dto.getStartDate());
        project.setEndDate(dto.getEndDate());
        project.setObjective(dto.getObjective());
        project.setStatus(dto.getStatus() != null ? dto.getStatus() : com.wildlife.common.enums.ProjectStatus.PLANNING);
        project.setProjectCode(dto.getProjectCode());
        project.setDeleted(false);

        projectMapper.insert(project);

        return ResponseEntity.ok(Result.success(project));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Result<SurveyProject>> getProject(@PathVariable Long id) {
        SurveyProject project = projectMapper.selectById(id);
        if (project == null || Boolean.TRUE.equals(project.getDeleted())) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(Result.success(project));
    }

    @GetMapping
    public ResponseEntity<Result<Page<SurveyProject>>> listProjects(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<SurveyProject> pageObj = new Page<>(page, size);
        Page<SurveyProject> result = projectMapper.selectPage(pageObj,
                new LambdaQueryWrapper<SurveyProject>()
                        .eq(SurveyProject::getDeleted, false)
                        .orderByDesc(SurveyProject::getCreatedAt)
        );
        return ResponseEntity.ok(Result.success(result));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Result<SurveyProject>> updateProject(
            @PathVariable Long id,
            @Valid @RequestBody ProjectDTO dto) {
        SurveyProject existing = projectMapper.selectById(id);
        if (existing == null || Boolean.TRUE.equals(existing.getDeleted())) {
            return ResponseEntity.notFound().build();
        }

        existing.setName(dto.getName());
        existing.setRegion(dto.getRegion());
        existing.setProtectedArea(dto.getProtectedArea());
        existing.setPrincipalInvestigator(dto.getPrincipalInvestigator());
        existing.setStartDate(dto.getStartDate());
        existing.setEndDate(dto.getEndDate());
        existing.setObjective(dto.getObjective());
        if (dto.getStatus() != null) {
            existing.setStatus(dto.getStatus());
        }

        projectMapper.updateById(existing);
        return ResponseEntity.ok(Result.success(existing));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Result<Void>> deleteProject(@PathVariable Long id) {
        SurveyProject existing = projectMapper.selectById(id);
        if (existing == null) {
            return ResponseEntity.notFound().build();
        }

        existing.setDeleted(true);
        projectMapper.updateById(existing);
        return ResponseEntity.ok(Result.success());
    }
}
