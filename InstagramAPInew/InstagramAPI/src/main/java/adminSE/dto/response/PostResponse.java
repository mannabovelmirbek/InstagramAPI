package adminSE.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class PostResponse {
    private Long id;
    private String title;
    private String description;
    private LocalDateTime createdAt;
    private String authorUsername;
    private List<String> imageUrls;
    private int likesCount;
    private int commentsCount;
    private List<String> taggedUsernames;
}
