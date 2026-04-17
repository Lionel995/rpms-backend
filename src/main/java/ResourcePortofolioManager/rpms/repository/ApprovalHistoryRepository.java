package ResourcePortofolioManager.rpms.repository;

import ResourcePortofolioManager.rpms.models.entity.ApprovalHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ApprovalHistoryRepository extends JpaRepository<ApprovalHistory, UUID> {
}