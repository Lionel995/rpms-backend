package ResourcePortofolioManager.rpms.controller;

import ResourcePortofolioManager.rpms.models.dto.request.HandoverRequest;
import ResourcePortofolioManager.rpms.models.dto.response.AssetRequestResponse;
import ResourcePortofolioManager.rpms.models.dto.response.HandoverResponse;
import ResourcePortofolioManager.rpms.models.dto.response.TrackingGroupedResponse;
import ResourcePortofolioManager.rpms.service.HandoverService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/handovers")
@RequiredArgsConstructor
public class HandoverController {

    private final HandoverService handoverService;

    // logistics sees all approved requests ready for handover
    @GetMapping("/approved")
    @PreAuthorize("hasAnyRole('LOGISTICS', 'ADMIN')")
    public ResponseEntity<List<AssetRequestResponse>> getApprovedRequests() {
        return ResponseEntity.ok(handoverService.getApprovedRequests());
    }

    // logistics hands over asset
    @PostMapping
    @PreAuthorize("hasAnyRole('LOGISTICS', 'ADMIN')")
    public ResponseEntity<HandoverResponse> handoverAsset(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody HandoverRequest dto) {
        return ResponseEntity.ok(
                handoverService.handoverAsset(userDetails.getUsername(), dto));
    }

    // logistics marks asset as returned
    @PatchMapping("/{id}/return")
    @PreAuthorize("hasAnyRole('LOGISTICS', 'ADMIN')")
    public ResponseEntity<HandoverResponse> returnAsset(@PathVariable UUID id) {
        return ResponseEntity.ok(handoverService.returnAsset(id));
    }

    // STAFF — my assigned assets grouped
    @GetMapping("/tracking/my")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<TrackingGroupedResponse>> getMyAssigned(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(
                handoverService.getMyAssignedGrouped(userDetails.getUsername()));
    }

    // DIVISION MANAGER — division assets grouped
    @GetMapping("/tracking/division")
    @PreAuthorize("hasRole('DIVISION_MANAGER')")
    public ResponseEntity<List<TrackingGroupedResponse>> getDivisionAssigned(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(
                handoverService.getDivisionAssignedGrouped(userDetails.getUsername()));
    }

    // DAF, DG, ADMIN, LOGISTICS — all assigned assets grouped
    @GetMapping("/tracking/all")
    @PreAuthorize("hasAnyRole('DAF', 'DG', 'ADMIN', 'LOGISTICS')")
    public ResponseEntity<List<TrackingGroupedResponse>> getAllAssigned() {
        return ResponseEntity.ok(handoverService.getAllAssignedGrouped());
    }

    // full handover history
    @GetMapping("/history")
    @PreAuthorize("hasAnyRole('LOGISTICS', 'ADMIN', 'DAF', 'DG')")
    public ResponseEntity<List<HandoverResponse>> getAllHandovers() {
        return ResponseEntity.ok(handoverService.getAllHandovers());
    }
}