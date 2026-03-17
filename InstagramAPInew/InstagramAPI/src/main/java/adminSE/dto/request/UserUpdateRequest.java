package adminSE.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class UserUpdateRequest {
    private String username;

    @Email(message = "Invalid email format")
    private String email;

    @Pattern(regexp = "\\+996\\d{9}", message = "Phone number must start with +996 followed by 9 digits")
    private String phoneNumber;
}
