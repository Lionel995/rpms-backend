package ResourcePortofolioManager.rpms.models.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateAssetCategoryRequest {

    @NotBlank
    private String name;        // e.g. IT, OFFICE, LAB

    private String description;
}