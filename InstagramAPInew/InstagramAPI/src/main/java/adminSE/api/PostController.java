package adminSE.api;

import adminSE.dto.request.PostRequest;
import adminSE.dto.request.PostUpdateRequest;
import adminSE.dto.response.PostResponse;
import adminSE.dto.response.SimpleResponse;
import adminSE.service.PostService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    // Токен аркылуу өзүнүн постун жаратат
    @PostMapping
    public ResponseEntity<PostResponse> create(@Valid @RequestBody PostRequest request) {
        return ResponseEntity.ok(postService.createPost(request));
    }

    @GetMapping("/{postId}")
    public ResponseEntity<PostResponse> getById(@PathVariable Long postId) {
        return ResponseEntity.ok(postService.findById(postId));
    }

    @GetMapping
    public ResponseEntity<List<PostResponse>> getAll() {
        return ResponseEntity.ok(postService.findAll());
    }

    // Токен аркылуу ownership текшерет — башка бирөөнүкүн update кыла албайт
    @PutMapping("/{postId}")
    public ResponseEntity<SimpleResponse> update(@PathVariable Long postId,
                                                  @RequestBody PostUpdateRequest request) {
        return ResponseEntity.ok(postService.updatePost(postId, request));
    }

    // Токен аркылуу ownership текшерет — башка бирөөнүкүн delete кыла албайт
    @DeleteMapping("/{postId}")
    public ResponseEntity<SimpleResponse> delete(@PathVariable Long postId) {
        return ResponseEntity.ok(postService.deletePost(postId));
    }

    // Токендон алынган учурдагы user'дин feed'и
    @GetMapping("/feed")
    public ResponseEntity<List<PostResponse>> getFeed() {
        return ResponseEntity.ok(postService.getFeed());
    }
}
