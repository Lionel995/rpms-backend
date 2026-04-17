package ResourcePortofolioManager.rpms.models.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.UUID;

@Data
@AllArgsConstructor
public class ProfileResponse {
    private UUID id;
    private String firstName;
    private String lastName;
    private String email;
    private String telephone;
    private String address;
    private String preferredName;
    private String role;
    private String division;
    private String profilePictureUrl;  // URL to access the image
}