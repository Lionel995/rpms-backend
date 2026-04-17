package ResourcePortofolioManager.rpms.service;

import ResourcePortofolioManager.rpms.models.dto.request.*;
import ResourcePortofolioManager.rpms.models.dto.response.*;
import ResourcePortofolioManager.rpms.models.entity.*;
import ResourcePortofolioManager.rpms.models.enums.*;
import ResourcePortofolioManager.rpms.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AssetRequestService {

        private final AssetRequestRepository assetRequestRepository;
        private final AssetRepository assetRepository;
        private final UserRepository userRepository;
        private final ApprovalHistoryRepository approvalHistoryRepository;

        // ─── SUBMIT REQUEST (any user) ────────────────────────────

        public AssetRequestResponse submitRequest(String email, CreateAssetRequestDto dto) {
                User requester = userRepository.findByEmail(email)
                                .orElseThrow(() -> new RuntimeException("User not found"));

                Asset asset = assetRepository.findById(UUID.fromString(dto.getAssetId()))
                                .orElseThrow(() -> new RuntimeException("Asset not found"));

                if (asset.getStatus() != AssetStatus.AVAILABLE) {
                        throw new RuntimeException("Asset is not available for request");
                }

                AssetRequest request = AssetRequest.builder()
                                .requester(requester)
                                .asset(asset)
                                .reason(dto.getReason())
                                .status(RequestStatus.PENDING)
                                .requestedAt(LocalDateTime.now())
                                .lastUpdatedAt(LocalDateTime.now())
                                .build();

                assetRequestRepository.save(request);
                return mapToResponse(request);
        }

        // ─── DIVISION MANAGER ACTIONS ─────────────────────────────

        // Division Manager sees all PENDING requests from his/her division staff
        public List<AssetRequestResponse> getPendingRequestsForDivisionManager(String email) {
                User manager = userRepository.findByEmail(email)
                                .orElseThrow(() -> new RuntimeException("User not found"));

                return assetRequestRepository.findByStatus(RequestStatus.PENDING)
                                .stream()
                                .filter(r -> r.getRequester().getDivision().getId()
                                                .equals(manager.getDivision().getId())
                                                && !r.getRequester().getId().equals(manager.getId()))
                                .map(this::mapToResponse)
                                .collect(Collectors.toList());
        }

        public AssetRequestResponse acceptByDivisionManager(UUID requestId, String email, ActionRequest action) {
                User manager = userRepository.findByEmail(email)
                                .orElseThrow(() -> new RuntimeException("User not found"));

                AssetRequest request = getRequestById(requestId);
                validateStatus(request, RequestStatus.PENDING);

                request.setStatus(RequestStatus.ACCEPTED);
                request.setLastUpdatedAt(LocalDateTime.now());
                assetRequestRepository.save(request);

                saveHistory(request, manager, RequestStatus.ACCEPTED, action.getComment());
                return mapToResponse(request);
        }

        public AssetRequestResponse denyByDivisionManager(UUID requestId, String email, ActionRequest action) {
                User manager = userRepository.findByEmail(email)
                                .orElseThrow(() -> new RuntimeException("User not found"));

                AssetRequest request = getRequestById(requestId);
                validateStatus(request, RequestStatus.PENDING);

                request.setStatus(RequestStatus.DENIED);
                request.setStatusComment(action.getComment());
                request.setLastUpdatedAt(LocalDateTime.now());
                assetRequestRepository.save(request);

                saveHistory(request, manager, RequestStatus.DENIED, action.getComment());
                return mapToResponse(request);
        }

        // ─── DAF ACTIONS ──────────────────────────────────────────

        // DAF sees all ACCEPTED requests (accepted by Division Manager)
        public List<AssetRequestResponse> getAcceptedRequestsForDAF() {
                return assetRequestRepository.findByStatus(RequestStatus.ACCEPTED)
                                .stream()
                                .filter(r -> r.getRequester().getRole() != Role.DIVISION_MANAGER)
                                .map(this::mapToResponse)
                                .collect(Collectors.toList());
        }

        public AssetRequestResponse approveByDAF(UUID requestId, String email, ActionRequest action) {
                User daf = userRepository.findByEmail(email)
                                .orElseThrow(() -> new RuntimeException("User not found"));

                AssetRequest request = getRequestById(requestId);
                validateStatus(request, RequestStatus.ACCEPTED);

                request.setStatus(RequestStatus.APPROVED);
                request.setLastUpdatedAt(LocalDateTime.now());
                assetRequestRepository.save(request);

                saveHistory(request, daf, RequestStatus.APPROVED, action.getComment());
                return mapToResponse(request);
        }

        public AssetRequestResponse rejectByDAF(UUID requestId, String email, ActionRequest action) {
                User daf = userRepository.findByEmail(email)
                                .orElseThrow(() -> new RuntimeException("User not found"));

                AssetRequest request = getRequestById(requestId);
                validateStatus(request, RequestStatus.ACCEPTED);

                request.setStatus(RequestStatus.REJECTED);
                request.setStatusComment(action.getComment());
                request.setLastUpdatedAt(LocalDateTime.now());
                assetRequestRepository.save(request);

                saveHistory(request, daf, RequestStatus.REJECTED, action.getComment());
                return mapToResponse(request);
        }

        // ─── DG ACTIONS ───────────────────────────────────────────

        // DG sees requests from Division Managers (accepted by DAF)
        public List<AssetRequestResponse> getRequestsForDG() {
                return assetRequestRepository.findByStatus(RequestStatus.ACCEPTED)
                                .stream()
                                .filter(r -> r.getRequester().getRole() == Role.DIVISION_MANAGER
                                                || r.getRequester().getRole() == Role.DAF)
                                .map(this::mapToResponse)
                                .collect(Collectors.toList());
        }

        public AssetRequestResponse approveByDG(UUID requestId, String email, ActionRequest action) {
                User dg = userRepository.findByEmail(email)
                                .orElseThrow(() -> new RuntimeException("User not found"));

                AssetRequest request = getRequestById(requestId);
                validateStatus(request, RequestStatus.ACCEPTED);

                request.setStatus(RequestStatus.APPROVED);
                request.setLastUpdatedAt(LocalDateTime.now());
                assetRequestRepository.save(request);

                saveHistory(request, dg, RequestStatus.APPROVED, action.getComment());
                return mapToResponse(request);
        }

        public AssetRequestResponse rejectByDG(UUID requestId, String email, ActionRequest action) {
                User dg = userRepository.findByEmail(email)
                                .orElseThrow(() -> new RuntimeException("User not found"));

                AssetRequest request = getRequestById(requestId);
                validateStatus(request, RequestStatus.ACCEPTED);

                request.setStatus(RequestStatus.REJECTED);
                request.setStatusComment(action.getComment());
                request.setLastUpdatedAt(LocalDateTime.now());
                assetRequestRepository.save(request);

                saveHistory(request, dg, RequestStatus.REJECTED, action.getComment());
                return mapToResponse(request);
        }

        // ─── MY REQUESTS (any user sees own requests) ─────────────

        public List<AssetRequestResponse> getMyRequests(String email, String status) {
                User user = userRepository.findByEmail(email)
                                .orElseThrow(() -> new RuntimeException("User not found"));

                return assetRequestRepository.findByRequester(user)
                                .stream()
                                .filter(r -> status == null ||
                                                r.getStatus().name().equalsIgnoreCase(status))
                                .map(this::mapToResponse)
                                .collect(Collectors.toList());
        }

        // ─── ALL REQUESTS (Admin/DG/Logistics view) ───────────────

        public List<AssetRequestResponse> getAllRequests(String status, String from, String to) {
                return assetRequestRepository.findAll()
                                .stream()
                                .filter(r -> status == null ||
                                                r.getStatus().name().equalsIgnoreCase(status))
                                .filter(r -> from == null ||
                                                !r.getRequestedAt().isBefore(LocalDateTime.parse(from)))
                                .filter(r -> to == null ||
                                                !r.getRequestedAt().isAfter(LocalDateTime.parse(to)))
                                .map(this::mapToResponse)
                                .collect(Collectors.toList());
        }

        // ─── HELPERS ──────────────────────────────────────────────

        private AssetRequest getRequestById(UUID id) {
                return assetRequestRepository.findById(id)
                                .orElseThrow(() -> new RuntimeException("Request not found"));
        }

        private void validateStatus(AssetRequest request, RequestStatus expected) {
                if (request.getStatus() != expected) {
                        throw new RuntimeException("Request is not in " + expected + " status");
                }
        }

        private void saveHistory(AssetRequest request, User actedBy,
                        RequestStatus action, String comment) {
                ApprovalHistory history = ApprovalHistory.builder()
                                .request(request)
                                .actedBy(actedBy)
                                .role(actedBy.getRole())
                                .action(action)
                                .comment(comment)
                                .actionTime(LocalDateTime.now())
                                .build();

                approvalHistoryRepository.save(history);
        }

        private AssetRequestResponse mapToResponse(AssetRequest r) {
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
}