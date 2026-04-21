package ResourcePortofolioManager.rpms.models.dto.request;

import ResourcePortofolioManager.rpms.models.enums.Role;
import jakarta.validation.constraints.Email;
import lombok.Data;

@Data
public class UpdateUserRequest {

    // basic info
    private String firstName;
    private String lastName;
    private String telephone;
    private String address;
    private String preferredName;

    // confidential — admin only
    @Email
    private String email;
    private Role role;
    private String divisionId;
}