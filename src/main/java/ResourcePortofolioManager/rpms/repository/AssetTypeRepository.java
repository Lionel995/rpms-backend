package ResourcePortofolioManager.rpms.repository;

import ResourcePortofolioManager.rpms.models.entity.AssetType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AssetTypeRepository extends JpaRepository<AssetType, UUID> {
}