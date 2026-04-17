package ResourcePortofolioManager.rpms.repository;

import ResourcePortofolioManager.rpms.models.entity.AssetRequest;
import ResourcePortofolioManager.rpms.models.entity.User;
import ResourcePortofolioManager.rpms.models.enums.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AssetRequestRepository extends JpaRepository<AssetRequest, UUID> {

    // for "My Requests" — any user seeing their own requests
    List<AssetRequest> findByRequester(User requester);

    // for Division Manager — see all requests from his/her division staff
    List<AssetRequest> findByRequester_Division_Id(UUID divisionId);

    // for DAF/Logistics — filter requests by status
    List<AssetRequest> findByStatus(RequestStatus status);

    // for DAF — see accepted requests ready for approval
    List<AssetRequest> findByRequester_Division_IdAndStatus(UUID divisionId, RequestStatus status);
}