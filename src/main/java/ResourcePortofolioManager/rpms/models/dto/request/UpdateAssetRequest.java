package ResourcePortofolioManager.rpms.models.dto.request;

import ResourcePortofolioManager.rpms.models.enums.AssetCondition;
import lombok.Data;

import java.time.LocalDate;

@Data
public class UpdateAssetRequest {
    private String name;
    private String serialNumber;
    private String description;
    private LocalDate purchaseDate;
    private Double purchasePrice;
    private AssetCondition condition;
    private String location;
    private String specifications;
    private String typeId;
}