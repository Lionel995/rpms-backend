package ResourcePortofolioManager.rpms.models.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateDivisionRequest {

    @NotBlank
    private String name;

    private String shortName;

    private String description;
}