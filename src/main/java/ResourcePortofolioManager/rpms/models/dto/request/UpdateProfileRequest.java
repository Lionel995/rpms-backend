package ResourcePortofolioManager.rpms.models.dto.request;

import lombok.Data;

@Data
public class UpdateProfileRequest {
    private String firstName;
    private String lastName;
    private String telephone;
    private String address;
    private String preferredName;
}