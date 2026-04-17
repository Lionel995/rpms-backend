package ResourcePortofolioManager.rpms.models.dto.request;

import lombok.Data;

@Data
public class ActionRequest {
    private String comment; // optional reason for denial/rejection
}