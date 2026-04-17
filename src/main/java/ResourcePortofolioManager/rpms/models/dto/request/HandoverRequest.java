package ResourcePortofolioManager.rpms.models.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class HandoverRequest {

    @NotNull
    private String requestId;   // the approved request we are handing over
}