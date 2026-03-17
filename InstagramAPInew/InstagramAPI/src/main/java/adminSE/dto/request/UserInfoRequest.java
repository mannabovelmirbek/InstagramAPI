package adminSE.dto.request;

import adminSE.enums.Gender;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UserInfoRequest {
    @NotBlank
    private String fullName;
    private String biography;
    private Gender gender;
    private String image;
}
