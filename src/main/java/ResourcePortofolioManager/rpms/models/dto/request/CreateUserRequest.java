package ResourcePortofolioManager.rpms.models.dto.request;

import ResourcePortofolioManager.rpms.models.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateUserRequest {

    @NotBlank
    private String firstName;

    @NotBlank
    private String lastName;

    @NotBlank
    @Email
    private String email;

    private String telephone;

    private String address;

    private String preferredName;

    @NotNull
    private Role role;

    //@NotNull
    private String divisionId; // UUID as string
}