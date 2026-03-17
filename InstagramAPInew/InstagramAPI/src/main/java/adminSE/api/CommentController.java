package adminSE.api;

import adminSE.dto.request.CommentRequest;
import adminSE.dto.response.CommentResponse;
import adminSE.dto.response.SimpleResponse;
import adminSE.service.CommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    // Токен аркылуу учурдагы user comment калтырат
    @PostMapping("/{postId}")
    public ResponseEntity<CommentResponse> save(@PathVariable Long postId,
                                                 @Valid @RequestBody CommentRequest request) {
        return ResponseEntity.ok(commentService.save(postId, request));
    }

    @GetMapping("/post/{postId}")
    public ResponseEntity<List<CommentResponse>> findAllByPostId(@PathVariable Long postId) {
        return ResponseEntity.ok(commentService.findAllByPostId(postId));
    }

    // Токен аркылуу ownership текшерет
    @DeleteMapping("/{commentId}")
    public ResponseEntity<SimpleResponse> deleteById(@PathVariable Long commentId) {
        return ResponseEntity.ok(commentService.deleteById(commentId));
    }
}
