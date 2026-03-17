package adminSE.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import java.util.List;

@Data
public class PostRequest {
    @NotBlank
    private String title;
    private String description;

    @NotEmpty(message = "Post must have at least one image")
    private List<String> imageUrls;

    private List<Long> taggedUserIds;
}
