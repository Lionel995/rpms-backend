package ResourcePortofolioManager.rpms.service;

import ResourcePortofolioManager.rpms.models.dto.request.HandoverRequest;
import ResourcePortofolioManager.rpms.models.dto.response.AssetRequestResponse;
import ResourcePortofolioManager.rpms.models.dto.response.HandoverResponse;
import ResourcePortofolioManager.rpms.models.dto.response.TrackingGroupedResponse;
import ResourcePortofolioManager.rpms.models.dto.response.TrackingTypeGroupResponse;
import ResourcePortofolioManager.rpms.models.entity.*;
import ResourcePortofolioManager.rpms.models.enums.AssetStatus;
import ResourcePortofolioManager.rpms.models.enums.RequestStatus;
import ResourcePortofolioManager.rpms.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
//import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.*;

@Service
@RequiredArgsConstructor
public class HandoverService {

        private final AssetHandoverRepository assetHandoverRepository;
        private final AssetRequestRepository assetRequestRepository;
        private final AssetRepository assetRepository;
        private final UserRepository userRepository;
        private final AssetService assetService;

        // ─── GET ALL APPROVED REQUESTS (ready for handover) ──────

        public List<AssetRequestResponse> getApprovedRequests() {
                return assetRequestRepository.findByStatus(RequestStatus.APPROVED)
                                .stream()
                                .map(this::mapRequestToResponse)
                                .collect(Collectors.toList());
        }

        // ─── HANDOVER ASSET ───────────────────────────────────────

        public HandoverResponse handoverAsset(String logisticsEmail, HandoverRequest dto) {
                User logistics = userRepository.findByEmail(logisticsEmail)
                                .orElseThrow(() -> new RuntimeException("User not found"));

                AssetRequest request = assetRequestRepository
                                .findById(UUID.fromString(dto.getRequestId()))
                                .orElseThrow(() -> new RuntimeException("Request not found"));

                // make sure request is APPROVED
                if (request.getStatus() != RequestStatus.APPROVED) {
                        throw new RuntimeException("Request is not approved yet");
                }

                // make sure asset is still AVAILABLE
                Asset asset = request.getAsset();
                if (asset.getStatus() != AssetStatus.AVAILABLE) {
                        throw new RuntimeException("Asset is no longer available");
                }

                // mark asset as ASSIGNED to the requester
                asset.setStatus(AssetStatus.ASSIGNED);
                asset.setAssignedTo(request.getRequester());
                assetRepository.save(asset);

                // mark request as HANDED_OVER
                request.setStatus(RequestStatus.HANDED_OVER);
                request.setLastUpdatedAt(LocalDateTime.now());
                assetRequestRepository.save(request);

                // create handover record
                AssetHandover handover = AssetHandover.builder()
                                .request(request)
                                .handedOverBy(logistics)
                                .receivedBy(request.getRequester())
                                .handedOverAt(LocalDateTime.now())
                                .isReturned(false)
                                .build();

                assetHandoverRepository.save(handover);
                return mapToHandoverResponse(handover);
        }

        // ─── RETURN ASSET ─────────────────────────────────────────

        public HandoverResponse returnAsset(UUID handoverId) {
                AssetHandover handover = assetHandoverRepository.findById(handoverId)
                                .orElseThrow(() -> new RuntimeException("Handover record not found"));

                if (handover.isReturned()) {
                        throw new RuntimeException("Asset already returned");
                }

                // mark asset as AVAILABLE again
                Asset asset = handover.getRequest().getAsset();
                asset.setStatus(AssetStatus.AVAILABLE);
                asset.setAssignedTo(null);
                assetRepository.save(asset);

                // update handover record
                handover.setReturned(true);
                handover.setReturnedAt(LocalDateTime.now());
                assetHandoverRepository.save(handover);

                // update request status
                AssetRequest request = handover.getRequest();
                request.setStatus(RequestStatus.RETURNED);
                request.setLastUpdatedAt(LocalDateTime.now());
                assetRequestRepository.save(request);

                return mapToHandoverResponse(handover);
        }

        // ─── TRACKING ─────────────────────────────────────────────

        // see all assets currently assigned (not returned)
        public List<HandoverResponse> getActiveHandovers() {
                return assetHandoverRepository.findAll()
                                .stream()
                                .filter(h -> !h.isReturned())
                                .map(this::mapToHandoverResponse)
                                .collect(Collectors.toList());
        }

        // STAFF → only his/her assigned assets
        public List<HandoverResponse> getMyAssignedAssets(String email) {
                User user = userRepository.findByEmail(email)
                                .orElseThrow(() -> new RuntimeException("User not found"));

                return assetHandoverRepository.findAll()
                                .stream()
                                .filter(h -> !h.isReturned()
                                                && h.getReceivedBy().getId().equals(user.getId()))
                                .map(this::mapToHandoverResponse)
                                .collect(Collectors.toList());
        }

        // DIVISION MANAGER → his/her assets + all division assets
        public List<HandoverResponse> getDivisionAssets(String email) {
                User manager = userRepository.findByEmail(email)
                                .orElseThrow(() -> new RuntimeException("User not found"));

                return assetHandoverRepository.findAll()
                                .stream()
                                .filter(h -> !h.isReturned()
                                                && h.getReceivedBy().getDivision().getId()
                                                                .equals(manager.getDivision().getId()))
                                .map(this::mapToHandoverResponse)
                                .collect(Collectors.toList());
        }

        // see full handover history
        public List<HandoverResponse> getAllHandovers() {
                return assetHandoverRepository.findAll()
                                .stream()
                                .map(this::mapToHandoverResponse)
                                .collect(Collectors.toList());
        }

        // ─── HELPERS ──────────────────────────────────────────────

        private HandoverResponse mapToHandoverResponse(AssetHandover h) {
                Asset asset = h.getRequest().getAsset();
                return new HandoverResponse(
                                h.getId(),
                                asset.getName(),
                                asset.getType().getName(),
                                asset.getType().getCategory().getName(),
                                h.getHandedOverBy().getFirstName() + " " + h.getHandedOverBy().getLastName(),
                                h.getReceivedBy().getFirstName() + " " + h.getReceivedBy().getLastName(),
                                h.getHandedOverAt(),
                                h.getReturnedAt(),
                                h.isReturned());
        }

        private AssetRequestResponse mapRequestToResponse(AssetRequest r) {
                return new AssetRequestResponse(
                                r.getId(),
                                r.getRequester().getFirstName() + " " + r.getRequester().getLastName(),
                                r.getRequester().getRole().name(),
                                r.getAsset().getName(),
                                r.getAsset().getType().getName(),
                                r.getAsset().getType().getCategory().getName(),
                                r.getStatus().name(),
                                r.getStatusComment(),
                                r.getReason(),
                                r.getRequestedAt(),
                                r.getLastUpdatedAt());
        }

        // ALL assigned assets grouped — for DAF, DG, ADMIN, LOGISTICS
        public List<TrackingGroupedResponse> getAllAssignedGrouped() {
                return buildTrackingGrouped(assetRepository.findByStatus(AssetStatus.ASSIGNED));
        }

        // DIVISION MANAGER — only his/her division assigned assets grouped
        public List<TrackingGroupedResponse> getDivisionAssignedGrouped(String email) {
                User manager = userRepository.findByEmail(email)
                                .orElseThrow(() -> new RuntimeException("User not found"));

                List<Asset> divisionAssets = assetRepository.findByStatus(AssetStatus.ASSIGNED)
                                .stream()
                                .filter(a -> a.getAssignedTo() != null &&
                                                a.getAssignedTo().getDivision().getId()
                                                                .equals(manager.getDivision().getId()))
                                .collect(Collectors.toList());

                return buildTrackingGrouped(divisionAssets);
        }

        // STAFF — only his/her own assigned assets grouped
        public List<TrackingGroupedResponse> getMyAssignedGrouped(String email) {
                User user = userRepository.findByEmail(email)
                                .orElseThrow(() -> new RuntimeException("User not found"));

                List<Asset> myAssets = assetRepository.findByStatus(AssetStatus.ASSIGNED)
                                .stream()
                                .filter(a -> a.getAssignedTo() != null &&
                                                a.getAssignedTo().getId().equals(user.getId()))
                                .collect(Collectors.toList());

                return buildTrackingGrouped(myAssets);
        }

        // shared helper — builds the grouped structure
        private List<TrackingGroupedResponse> buildTrackingGrouped(List<Asset> assets) {
                Map<String, Map<String, List<Asset>>> grouped = new LinkedHashMap<>();

                for (Asset asset : assets) {
                        String category = asset.getType().getCategory().getName();
                        String type = asset.getType().getName();
                        grouped.computeIfAbsent(category, k -> new LinkedHashMap<>())
                                        .computeIfAbsent(type, k -> new ArrayList<>())
                                        .add(asset);
                }

                return grouped.entrySet().stream().map(catEntry -> {
                        List<TrackingTypeGroupResponse> typeGroups = catEntry.getValue()
                                        .entrySet().stream().map(typeEntry -> new TrackingTypeGroupResponse(
                                                        typeEntry.getKey(),
                                                        typeEntry.getValue().size(),
                                                        typeEntry.getValue().stream()
                                                                        .map(assetService::mapToAssetResponse)
                                                                        .collect(Collectors.toList())))
                                        .collect(Collectors.toList());

                        int totalAssigned = typeGroups.stream()
                                        .mapToInt(TrackingTypeGroupResponse::getAssignedCount).sum();

                        return new TrackingGroupedResponse(catEntry.getKey(), totalAssigned, typeGroups);
                }).collect(Collectors.toList());
        }
}