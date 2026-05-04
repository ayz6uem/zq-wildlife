package com.wildlife.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wildlife.common.result.Result;
import com.wildlife.entity.SpeciesIdentification;
import com.wildlife.mapper.SpeciesIdentificationMapper;
import com.wildlife.security.UserPrincipal;
import com.wildlife.service.IdentificationVerificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/identifications")
@RequiredArgsConstructor
public class IdentificationController {

    private final SpeciesIdentificationMapper identificationMapper;
    private final IdentificationVerificationService verificationService;

    @GetMapping("/pending")
    public ResponseEntity<Result<List<SpeciesIdentification>>> getPendingVerifications() {
        List<SpeciesIdentification> identifications = verificationService.getPendingVerifications();
        return ResponseEntity.ok(Result.success(identifications));
    }

    @PutMapping("/{id}/verify")
    public ResponseEntity<Result<SpeciesIdentification>> verifyIdentification(
            @PathVariable Long id,
            @RequestParam boolean verified,
            @AuthenticationPrincipal UserPrincipal principal) {
        SpeciesIdentification result = verificationService.verifyIdentification(id, principal.getUserId(), verified);
        return ResponseEntity.ok(Result.success(result));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Result<SpeciesIdentification>> getIdentification(@PathVariable Long id) {
        SpeciesIdentification identification = identificationMapper.selectById(id);
        if (identification == null || Boolean.TRUE.equals(identification.getDeleted())) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(Result.success(identification));
    }
}
