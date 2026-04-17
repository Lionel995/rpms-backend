package ResourcePortofolioManager.rpms.models.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.List;

@Data
@AllArgsConstructor
public class AssetTypeGroupResponse {
    private String typeName;
    private int totalCount;
    private int inStockCount;
    private List<AssetResponse> assets;
}