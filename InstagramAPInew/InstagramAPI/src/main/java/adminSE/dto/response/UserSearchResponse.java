package adminSE.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserSearchResponse {
    private Long id;
    private String username;
    private String fullName;
    private String profileImage;
}
