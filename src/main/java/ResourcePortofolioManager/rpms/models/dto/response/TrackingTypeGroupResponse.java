package ResourcePortofolioManager.rpms.models.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.List;

@Data
@AllArgsConstructor
public class TrackingTypeGroupResponse {
    private String typeName;
    private int assignedCount;
    private List<AssetResponse> assets;
}