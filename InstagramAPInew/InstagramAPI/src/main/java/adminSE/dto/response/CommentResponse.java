package adminSE.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class CommentResponse {
    private Long id;
    private String comment;
    private String authorUsername;
    private LocalDateTime createdAt;
    private int likesCount;
}
