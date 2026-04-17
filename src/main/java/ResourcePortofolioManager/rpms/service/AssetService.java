package ResourcePortofolioManager.rpms.service;

import ResourcePortofolioManager.rpms.models.dto.request.*;
import ResourcePortofolioManager.rpms.models.dto.response.*;
import ResourcePortofolioManager.rpms.models.entity.*;
import ResourcePortofolioManager.rpms.models.enums.AssetStatus;
import ResourcePortofolioManager.rpms.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AssetService {

        private final AssetRepository assetRepository;
        private final AssetTypeRepository assetTypeRepository;
        private final AssetCategoryRepository assetCategoryRepository;

        // ─── CATEGORY (Admin only) ────────────────────────────────

        public AssetCategoryResponse createCategory(CreateAssetCategoryRequest request) {
                if (assetCategoryRepository.findByName(request.getName()).isPresent()) {
                        throw new RuntimeException("Category already exists");
                }

                AssetCategory category = AssetCategory.builder()
                                .name(request.getName())
                                .description(request.getDescription())
                                .build();

                assetCategoryRepository.save(category);
                return new AssetCategoryResponse(category.getId(), category.getName(), category.getDescription());
        }

        public List<AssetCategoryResponse> getAllCategories() {
                return assetCategoryRepository.findAll()
                                .stream()
                                .map(c -> new AssetCategoryResponse(c.getId(), c.getName(), c.getDescription()))
                                .collect(Collectors.toList());
        }

        // ─── TYPE (Admin only) ────────────────────────────────────

        public AssetTypeResponse createType(CreateAssetTypeRequest request) {
                AssetCategory category = assetCategoryRepository
                                .findById(UUID.fromString(request.getCategoryId()))
                                .orElseThrow(() -> new RuntimeException("Category not found"));

                AssetType type = AssetType.builder()
                                .name(request.getName())
                                .description(request.getDescription())
                                .category(category)
                                .build();

                assetTypeRepository.save(type);
                return new AssetTypeResponse(type.getId(), type.getName(), type.getDescription(), category.getName());
        }

        public List<AssetTypeResponse> getAllTypes() {
                return assetTypeRepository.findAll()
                                .stream()
                                .map(t -> new AssetTypeResponse(
                                                t.getId(), t.getName(), t.getDescription(), t.getCategory().getName()))
                                .collect(Collectors.toList());
        }

        // ─── ASSET (Logistics) ────────────────────────────────────

        public AssetResponse createAsset(CreateAssetRequest request) {
                AssetType type = assetTypeRepository
                                .findById(UUID.fromString(request.getTypeId()))
                                .orElseThrow(() -> new RuntimeException("Asset type not found"));

                Asset asset = Asset.builder()
                                .name(request.getName())
                                .serialNumber(request.getSerialNumber())
                                .description(request.getDescription())
                                .purchaseDate(request.getPurchaseDate())
                                .purchasePrice(request.getPurchasePrice())
                                .condition(request.getCondition())
                                .location(request.getLocation())
                                .specifications(request.getSpecifications())
                                .status(AssetStatus.AVAILABLE)
                                .type(type)
                                .build();

                assetRepository.save(asset);
                return mapToAssetResponse(asset);
        }

        public List<AssetResponse> getAllAssets(
                        String sortBy,
                        String direction,
                        String status,
                        String categoryId,
                        String typeId,
                        String condition,
                        String location) {

                Sort sort = direction.equalsIgnoreCase("desc")
                                ? Sort.by(sortBy).descending()
                                : Sort.by(sortBy).ascending();

                return assetRepository.findAll(sort)
                                .stream()
                                .filter(a -> status == null ||
                                                a.getStatus().name().equalsIgnoreCase(status))
                                .filter(a -> categoryId == null ||
                                                a.getType().getCategory().getId().toString().equals(categoryId))
                                .filter(a -> typeId == null ||
                                                a.getType().getId().toString().equals(typeId))
                                .filter(a -> condition == null || (a.getCondition() != null &&
                                                a.getCondition().name().equalsIgnoreCase(condition)))
                                .filter(a -> location == null || (a.getLocation() != null &&
                                                a.getLocation().toLowerCase().contains(location.toLowerCase())))
                                .map(this::mapToAssetResponse)
                                .collect(Collectors.toList());
        }

        public AssetResponse getAssetById(UUID id) {
                Asset asset = assetRepository.findById(id)
                                .orElseThrow(() -> new RuntimeException("Asset not found"));
                return mapToAssetResponse(asset);
        }

        public AssetResponse updateAsset(UUID id, UpdateAssetRequest request) {
                Asset asset = assetRepository.findById(id)
                                .orElseThrow(() -> new RuntimeException("Asset not found"));

                if (request.getName() != null)
                        asset.setName(request.getName());
                if (request.getSerialNumber() != null)
                        asset.setSerialNumber(request.getSerialNumber());
                if (request.getDescription() != null)
                        asset.setDescription(request.getDescription());
                if (request.getPurchaseDate() != null)
                        asset.setPurchaseDate(request.getPurchaseDate());
                if (request.getPurchasePrice() != null)
                        asset.setPurchasePrice(request.getPurchasePrice());
                if (request.getCondition() != null)
                        asset.setCondition(request.getCondition());
                if (request.getLocation() != null)
                        asset.setLocation(request.getLocation());
                if (request.getSpecifications() != null)
                        asset.setSpecifications(request.getSpecifications());
                if (request.getTypeId() != null) {
                        AssetType type = assetTypeRepository.findById(UUID.fromString(request.getTypeId()))
                                        .orElseThrow(() -> new RuntimeException("Asset type not found"));
                        asset.setType(type);
                }

                assetRepository.save(asset);
                return mapToAssetResponse(asset);
        }

        public AssetResponse archiveAsset(UUID id) {
                Asset asset = assetRepository.findById(id)
                                .orElseThrow(() -> new RuntimeException("Asset not found"));

                asset.setStatus(AssetStatus.ARCHIVED);
                assetRepository.save(asset);
                return mapToAssetResponse(asset);
        }

        // ─── HELPER ───────────────────────────────────────────────

        public AssetResponse mapToAssetResponse(Asset asset) {
                String assignedToName = null;
                String assignedToDivision = null;

                if (asset.getAssignedTo() != null) {
                        assignedToName = asset.getAssignedTo().getFirstName()
                                        + " " + asset.getAssignedTo().getLastName();
                        assignedToDivision = asset.getAssignedTo().getDivision() != null
                                        ? asset.getAssignedTo().getDivision().getShortName()
                                        : "N/A";
                }

                return new AssetResponse(
                                asset.getId(),
                                asset.getName(),
                                asset.getSerialNumber(),
                                asset.getDescription(),
                                asset.getStatus().name(),
                                asset.getCondition() != null ? asset.getCondition().name() : null,
                                asset.getLocation(),
                                asset.getSpecifications(),
                                asset.getPurchaseDate(),
                                asset.getPurchasePrice(),
                                asset.getType().getName(),
                                asset.getType().getCategory().getName(),
                                assignedToName,
                                assignedToDivision);
        }

        public List<AssetGroupedResponse> getAssetsGrouped() {
                return assetCategoryRepository.findAll()
                                .stream()
                                .map(category -> {
                                        List<AssetTypeGroupResponse> typeGroups = category.getTypes()
                                                        .stream()
                                                        .map(type -> {
                                                                List<Asset> assets = assetRepository.findByType(type);
                                                                int total = assets.size();
                                                                int inStock = (int) assets.stream()
                                                                                .filter(a -> a.getStatus() == AssetStatus.AVAILABLE)
                                                                                .count();
                                                                return new AssetTypeGroupResponse(
                                                                                type.getName(), total, inStock,
                                                                                assets.stream()
                                                                                                .map(this::mapToAssetResponse)
                                                                                                .collect(Collectors
                                                                                                                .toList()));
                                                        })
                                                        .collect(Collectors.toList());

                                        int totalItems = typeGroups.stream()
                                                        .mapToInt(AssetTypeGroupResponse::getTotalCount).sum();

                                        return new AssetGroupedResponse(
                                                        category.getName(), totalItems, typeGroups);
                                })
                                .collect(Collectors.toList());
        }

        public List<AssetResponse> searchAssets(
                        String keyword,
                        String sortBy,
                        String direction,
                        String status,
                        String categoryId,
                        String condition) {

                Sort sort = direction.equalsIgnoreCase("desc")
                                ? Sort.by(sortBy).descending()
                                : Sort.by(sortBy).ascending();

                String kw = keyword.toLowerCase();

                return assetRepository.findAll(sort)
                                .stream()
                                .filter(a -> a.getName().toLowerCase().contains(kw) ||
                                                (a.getSerialNumber() != null &&
                                                                a.getSerialNumber().toLowerCase().contains(kw))
                                                ||
                                                (a.getAssignedTo() != null &&
                                                                (a.getAssignedTo().getFirstName() + " "
                                                                                + a.getAssignedTo().getLastName())
                                                                                .toLowerCase().contains(kw)))
                                .filter(a -> status == null ||
                                                a.getStatus().name().equalsIgnoreCase(status))
                                .filter(a -> categoryId == null ||
                                                a.getType().getCategory().getId().toString().equals(categoryId))
                                .filter(a -> condition == null || (a.getCondition() != null &&
                                                a.getCondition().name().equalsIgnoreCase(condition)))
                                .map(this::mapToAssetResponse)
                                .collect(Collectors.toList());
        }
}