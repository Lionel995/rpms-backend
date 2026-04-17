package ResourcePortofolioManager.rpms.models.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateAssetRequestDto {

    @NotNull
    private String assetId;

    @NotBlank
    private String reason;
}