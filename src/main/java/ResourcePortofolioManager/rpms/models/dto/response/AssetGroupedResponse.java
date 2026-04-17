package ResourcePortofolioManager.rpms.models.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.List;

@Data
@AllArgsConstructor
public class AssetGroupedResponse {
    private String categoryName;
    private int totalItems;
    private List<AssetTypeGroupResponse> types;
}