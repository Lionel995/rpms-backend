package ResourcePortofolioManager.rpms.models.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.List;

@Data
@AllArgsConstructor
public class TrackingGroupedResponse {
    private String categoryName;
    private int totalAssigned;
    private List<TrackingTypeGroupResponse> types;
}