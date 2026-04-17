package ResourcePortofolioManager.rpms.models.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

@Data
@AllArgsConstructor
public class AssetResponse {
    private UUID id;
    private String name;
    private String serialNumber;
    private String description;
    private String status;
    private String condition;
    private String location;
    private String specifications;
    private LocalDate purchaseDate;
    private Double purchasePrice;
    private String typeName;
    private String categoryName;
    private String assignedToName;
    private String assignedToDivision;
}