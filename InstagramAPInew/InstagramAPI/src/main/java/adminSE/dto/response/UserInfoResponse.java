package adminSE.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserInfoResponse {
    private Long id;
    private String fullName;
    private String biography;
    private String gender;
    private String image;
    private Long userId;
}
