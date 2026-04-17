package ResourcePortofolioManager.rpms.models.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.UUID;

@Data
@AllArgsConstructor
public class AssetTypeResponse {
    private UUID id;
    private String name;
    private String description;
    private String categoryName;
}