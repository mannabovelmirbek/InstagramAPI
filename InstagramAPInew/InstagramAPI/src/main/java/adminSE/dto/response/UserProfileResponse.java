package adminSE.dto.response;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class UserProfileResponse {
    private String username;
    private String profileImage;
    private String fullName;
    private long subscribersCount;
    private long subscriptionsCount;
    private List<PostResponse> posts;
}
