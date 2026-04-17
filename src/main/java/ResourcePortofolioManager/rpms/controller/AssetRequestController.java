package ResourcePortofolioManager.rpms.controller;

import ResourcePortofolioManager.rpms.models.dto.request.*;
import ResourcePortofolioManager.rpms.models.dto.response.*;
import ResourcePortofolioManager.rpms.service.AssetRequestService;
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
@RequestMapping("/api/requests")
@RequiredArgsConstructor
public class AssetRequestController {

        private final AssetRequestService assetRequestService;

        // ─── ANY USER ─────────────────────────────────────────────

        @PostMapping
        @PreAuthorize("isAuthenticated()")
        public ResponseEntity<AssetRequestResponse> submitRequest(
                        @AuthenticationPrincipal UserDetails userDetails,
                        @Valid @RequestBody CreateAssetRequestDto dto) {
                return ResponseEntity.ok(
                                assetRequestService.submitRequest(userDetails.getUsername(), dto));
        }

        @GetMapping("/my")
        @PreAuthorize("isAuthenticated()")
        public ResponseEntity<List<AssetRequestResponse>> getMyRequests(
                        @AuthenticationPrincipal UserDetails userDetails,
                        @RequestParam(required = false) String status) {
                return ResponseEntity.ok(
                                assetRequestService.getMyRequests(userDetails.getUsername(), status));
        }

        // ─── DIVISION MANAGER ─────────────────────────────────────

        @GetMapping("/division-manager/pending")
        @PreAuthorize("hasRole('DIVISION_MANAGER')")
        public ResponseEntity<List<AssetRequestResponse>> getPendingForDivisionManager(
                        @AuthenticationPrincipal UserDetails userDetails) {
                return ResponseEntity.ok(
                                assetRequestService.getPendingRequestsForDivisionManager(
                                                userDetails.getUsername()));
        }

        @PatchMapping("/{id}/accept")
        @PreAuthorize("hasRole('DIVISION_MANAGER')")
        public ResponseEntity<AssetRequestResponse> acceptByDivisionManager(
                        @PathVariable UUID id,
                        @AuthenticationPrincipal UserDetails userDetails,
                        @RequestBody ActionRequest action) {
                return ResponseEntity.ok(
                                assetRequestService.acceptByDivisionManager(
                                                id, userDetails.getUsername(), action));
        }

        @PatchMapping("/{id}/deny")
        @PreAuthorize("hasRole('DIVISION_MANAGER')")
        public ResponseEntity<AssetRequestResponse> denyByDivisionManager(
                        @PathVariable UUID id,
                        @AuthenticationPrincipal UserDetails userDetails,
                        @RequestBody ActionRequest action) {
                return ResponseEntity.ok(
                                assetRequestService.denyByDivisionManager(
                                                id, userDetails.getUsername(), action));
        }

        // ─── DAF ──────────────────────────────────────────────────

        @GetMapping("/daf/pending")
        @PreAuthorize("hasRole('DAF')")
        public ResponseEntity<List<AssetRequestResponse>> getAcceptedForDAF() {
                return ResponseEntity.ok(assetRequestService.getAcceptedRequestsForDAF());
        }

        @PatchMapping("/{id}/daf/approve")
        @PreAuthorize("hasRole('DAF')")
        public ResponseEntity<AssetRequestResponse> approveByDAF(
                        @PathVariable UUID id,
                        @AuthenticationPrincipal UserDetails userDetails,
                        @RequestBody ActionRequest action) {
                return ResponseEntity.ok(
                                assetRequestService.approveByDAF(
                                                id, userDetails.getUsername(), action));
        }

        @PatchMapping("/{id}/daf/reject")
        @PreAuthorize("hasRole('DAF')")
        public ResponseEntity<AssetRequestResponse> rejectByDAF(
                        @PathVariable UUID id,
                        @AuthenticationPrincipal UserDetails userDetails,
                        @RequestBody ActionRequest action) {
                return ResponseEntity.ok(
                                assetRequestService.rejectByDAF(
                                                id, userDetails.getUsername(), action));
        }

        // ─── DG ───────────────────────────────────────────────────

        @GetMapping("/dg/pending")
        @PreAuthorize("hasRole('DG')")
        public ResponseEntity<List<AssetRequestResponse>> getRequestsForDG() {
                return ResponseEntity.ok(assetRequestService.getRequestsForDG());
        }

        @PatchMapping("/{id}/dg/approve")
        @PreAuthorize("hasRole('DG')")
        public ResponseEntity<AssetRequestResponse> approveByDG(
                        @PathVariable UUID id,
                        @AuthenticationPrincipal UserDetails userDetails,
                        @RequestBody ActionRequest action) {
                return ResponseEntity.ok(
                                assetRequestService.approveByDG(
                                                id, userDetails.getUsername(), action));
        }

        @PatchMapping("/{id}/dg/reject")
        @PreAuthorize("hasRole('DG')")
        public ResponseEntity<AssetRequestResponse> rejectByDG(
                        @PathVariable UUID id,
                        @AuthenticationPrincipal UserDetails userDetails,
                        @RequestBody ActionRequest action) {
                return ResponseEntity.ok(
                                assetRequestService.rejectByDG(
                                                id, userDetails.getUsername(), action));
        }

        // ─── ADMIN / DG / LOGISTICS (all requests) ────────────────

        @GetMapping("/all")
        @PreAuthorize("hasAnyRole('ADMIN', 'DG', 'LOGISTICS')")
        public ResponseEntity<List<AssetRequestResponse>> getAllRequests(
                        @RequestParam(required = false) String status,
                        @RequestParam(required = false) String from,
                        @RequestParam(required = false) String to) {
                return ResponseEntity.ok(assetRequestService.getAllRequests(status, from, to));
        }
}