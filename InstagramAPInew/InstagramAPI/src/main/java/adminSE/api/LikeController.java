package adminSE.api;

import adminSE.dto.response.LikeResponse;
import adminSE.service.LikeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/likes")
@RequiredArgsConstructor
public class LikeController {

    private final LikeService likeService;

    // Токен аркылуу учурдагы user постко like басат
    @PostMapping("/post/{postId}")
    public ResponseEntity<LikeResponse> togglePostLike(@PathVariable Long postId) {
        return ResponseEntity.ok(likeService.togglePostLike(postId));
    }

    // Токен аркылуу учурдагы user commentке like басат
    @PostMapping("/comment/{commentId}")
    public ResponseEntity<LikeResponse> toggleCommentLike(@PathVariable Long commentId) {
        return ResponseEntity.ok(likeService.toggleCommentLike(commentId));
    }
}
