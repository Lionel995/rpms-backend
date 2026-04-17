package ResourcePortofolioManager.rpms.repository;

import ResourcePortofolioManager.rpms.models.entity.Asset;
import ResourcePortofolioManager.rpms.models.entity.AssetType;
import ResourcePortofolioManager.rpms.models.enums.AssetStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AssetRepository extends JpaRepository<Asset, UUID> {
    List<Asset> findByStatus(AssetStatus status);
    List<Asset> findByType(AssetType type);
}