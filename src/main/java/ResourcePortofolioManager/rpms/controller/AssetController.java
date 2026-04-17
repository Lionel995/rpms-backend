package ResourcePortofolioManager.rpms.controller;

import ResourcePortofolioManager.rpms.models.dto.request.*;
import ResourcePortofolioManager.rpms.models.dto.response.*;
import ResourcePortofolioManager.rpms.service.AssetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/assets")
@RequiredArgsConstructor
public class AssetController {

    private final AssetService assetService;

    // ─── CATEGORY (Admin only) ────────────────────────────────

    @PostMapping("/categories")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AssetCategoryResponse> createCategory(
            @Valid @RequestBody CreateAssetCategoryRequest request) {
        return ResponseEntity.ok(assetService.createCategory(request));
    }

    @GetMapping("/categories")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<AssetCategoryResponse>> getAllCategories() {
        return ResponseEntity.ok(assetService.getAllCategories());
    }

    // ─── TYPE (Admin only) ────────────────────────────────────

    @PostMapping("/types")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AssetTypeResponse> createType(
            @Valid @RequestBody CreateAssetTypeRequest request) {
        return ResponseEntity.ok(assetService.createType(request));
    }

    @GetMapping("/types")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<AssetTypeResponse>> getAllTypes() {
        return ResponseEntity.ok(assetService.getAllTypes());
    }

    // ─── ASSET (Logistics registers, all users view) ──────────

    @PostMapping
    @PreAuthorize("hasAnyRole('LOGISTICS', 'ADMIN')")
    public ResponseEntity<AssetResponse> createAsset(
            @Valid @RequestBody CreateAssetRequest request) {
        return ResponseEntity.ok(assetService.createAsset(request));
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<AssetResponse>> getAllAssets(
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String categoryId,
            @RequestParam(required = false) String typeId,
            @RequestParam(required = false) String condition,
            @RequestParam(required = false) String location) {
        return ResponseEntity.ok(assetService.getAllAssets(
                sortBy, direction, status, categoryId, typeId, condition, location));
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<AssetResponse> getAssetById(@PathVariable UUID id) {
        return ResponseEntity.ok(assetService.getAssetById(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('LOGISTICS', 'ADMIN')")
    public ResponseEntity<AssetResponse> updateAsset(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateAssetRequest request) {
        return ResponseEntity.ok(assetService.updateAsset(id, request));
    }

    @PatchMapping("/{id}/archive")
    @PreAuthorize("hasAnyRole('LOGISTICS', 'ADMIN')")
    public ResponseEntity<AssetResponse> archiveAsset(@PathVariable UUID id) {
        return ResponseEntity.ok(assetService.archiveAsset(id));
    }

    @GetMapping("/grouped")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<AssetGroupedResponse>> getAssetsGrouped() {
        return ResponseEntity.ok(assetService.getAssetsGrouped());
    }

    @GetMapping("/search")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<AssetResponse>> searchAssets(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String categoryId,
            @RequestParam(required = false) String condition) {
        return ResponseEntity.ok(assetService.searchAssets(
                keyword, sortBy, direction, status, categoryId, condition));
    }
}