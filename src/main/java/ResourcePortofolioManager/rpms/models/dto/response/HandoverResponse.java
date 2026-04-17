package ResourcePortofolioManager.rpms.models.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@AllArgsConstructor
public class HandoverResponse {
    private UUID id;
    private String assetName;
    private String assetType;
    private String assetCategory;
    private String handedOverBy;       // logistics name
    private String receivedBy;         // requester name
    private LocalDateTime handedOverAt;
    private LocalDateTime returnedAt;  // null until returned
    private boolean isReturned;
}