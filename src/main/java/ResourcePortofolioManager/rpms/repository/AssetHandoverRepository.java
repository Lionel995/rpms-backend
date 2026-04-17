package ResourcePortofolioManager.rpms.repository;

import ResourcePortofolioManager.rpms.models.entity.AssetHandover;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AssetHandoverRepository extends JpaRepository<AssetHandover, UUID> {
}