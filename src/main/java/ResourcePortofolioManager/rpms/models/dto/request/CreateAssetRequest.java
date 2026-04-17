package ResourcePortofolioManager.rpms.models.dto.request;

import ResourcePortofolioManager.rpms.models.enums.AssetCondition;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CreateAssetRequest {

    @NotBlank
    private String name;

    private String serialNumber;
    private String description;
    private LocalDate purchaseDate;
    private Double purchasePrice;
    private AssetCondition condition;
    private String location;
    private String specifications;  // JSON string e.g. {"ram":"16GB","processor":"Intel i7"}

    @NotNull
    private String typeId;
}