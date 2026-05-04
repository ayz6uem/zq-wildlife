package com.wildlife.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wildlife.common.result.Result;
import com.wildlife.dto.ActivityPatternDTO;
import com.wildlife.dto.SpeciesDTO;
import com.wildlife.service.ActivityPatternService;
import com.wildlife.service.SpeciesService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/species")
@RequiredArgsConstructor
public class SpeciesController {

    private final SpeciesService speciesService;
    private final ActivityPatternService activityPatternService;

    @GetMapping
    public ResponseEntity<Result<List<SpeciesDTO>>> getAllSpecies() {
        List<SpeciesDTO> species = speciesService.getAllSpecies();
        return ResponseEntity.ok(Result.success(species));
    }

    @GetMapping("/page")
    public ResponseEntity<Result<Page<SpeciesDTO>>> getSpeciesPage(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<SpeciesDTO> result = speciesService.getSpeciesPage(page, size);
        return ResponseEntity.ok(Result.success(result));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Result<SpeciesDTO>> getSpecies(@PathVariable Long id) {
        SpeciesDTO species = speciesService.getSpeciesById(id);
        return ResponseEntity.ok(Result.success(species));
    }

    @GetMapping("/{id}/activity-pattern")
    public ResponseEntity<Result<ActivityPatternDTO>> getActivityPattern(@PathVariable Long id) {
        ActivityPatternDTO pattern = activityPatternService.getActivityPatternDTO(id);
        return ResponseEntity.ok(Result.success(pattern));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('PROJECT_MANAGER')")
    public ResponseEntity<Result<SpeciesDTO>> createSpecies(@Valid @RequestBody SpeciesDTO dto) {
        SpeciesDTO created = speciesService.createSpecies(dto);
        return ResponseEntity.ok(Result.success(created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('PROJECT_MANAGER')")
    public ResponseEntity<Result<SpeciesDTO>> updateSpecies(
            @PathVariable Long id,
            @Valid @RequestBody SpeciesDTO dto) {
        SpeciesDTO updated = speciesService.updateSpecies(id, dto);
        return ResponseEntity.ok(Result.success(updated));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Result<Void>> deleteSpecies(@PathVariable Long id) {
        speciesService.deleteSpecies(id);
        return ResponseEntity.ok(Result.success());
    }

    @GetMapping("/endangered")
    public ResponseEntity<Result<List<SpeciesDTO>>> getEndangeredSpecies() {
        List<SpeciesDTO> species = speciesService.getEndangeredSpecies();
        return ResponseEntity.ok(Result.success(species));
    }
}
