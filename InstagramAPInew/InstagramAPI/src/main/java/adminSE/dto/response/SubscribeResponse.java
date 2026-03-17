package adminSE.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SubscribeResponse {
    private Long userId;
    private String username;
    private boolean subscribed;
    private String buttonLabel;
}
