package ResourcePortofolioManager.rpms.models.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateAssetTypeRequest {

    @NotBlank
    private String name;        // e.g. LAPTOP, TABLE, MICROSCOPE

    private String description;

    @NotNull
    private String categoryId;  // which category this type belongs to
}