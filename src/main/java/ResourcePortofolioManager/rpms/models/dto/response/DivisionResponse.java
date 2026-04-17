package ResourcePortofolioManager.rpms.models.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.UUID;

@Data
@AllArgsConstructor
public class DivisionResponse {
    private UUID id;
    private String name;
    private String shortName;
    private String description;
}