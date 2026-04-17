package ResourcePortofolioManager.rpms.models.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@AllArgsConstructor
public class AssetRequestResponse {
    private UUID id;
    private String requesterName;
    private String requesterRole;
    private String assetName;
    private String assetType;
    private String assetCategory;
    private String status;
    private String statusComment;
    private String reason;
    private LocalDateTime requestedAt;
    private LocalDateTime lastUpdatedAt;
}