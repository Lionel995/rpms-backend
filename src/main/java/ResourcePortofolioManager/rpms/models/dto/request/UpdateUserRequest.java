package ResourcePortofolioManager.rpms.models.dto.request;

import ResourcePortofolioManager.rpms.models.enums.Role;
import jakarta.validation.constraints.Email;
import lombok.Data;

@Data
public class UpdateUserRequest {

    @Email
    private String email;

    private Role role;

    private String divisionId; // UUID as string
}