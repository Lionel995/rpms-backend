package ResourcePortofolioManager.rpms.models.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MessageResponse {
    private String message;
    private String token; // null for first login, filled for normal login

    // keep single arg constructor for simple messages
    public MessageResponse(String message) {
        this.message = message;
        this.token = null;
    }
}