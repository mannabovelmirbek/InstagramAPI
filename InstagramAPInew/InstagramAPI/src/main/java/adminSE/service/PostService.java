package adminSE.service;

import adminSE.config.JwtService;
import adminSE.dto.request.PostRequest;
import adminSE.dto.request.PostUpdateRequest;
import adminSE.dto.response.PostResponse;
import adminSE.dto.response.SimpleResponse;
import adminSE.entity.*;
import adminSE.exceptions.ForbiddenException;
import adminSE.exceptions.NotFoundException;
import adminSE.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final ImageRepository imageRepository;
    private final LikeRepository likeRepository;
    private final FollowRelationRepository followRelationRepository;
    private final JwtService jwtService;

    @Transactional
    public PostResponse createPost(PostRequest request) {
        User currentUser = jwtService.checkAuthentication();

        if (request.getImageUrls() == null || request.getImageUrls().isEmpty()) {
            throw new IllegalArgumentException("Post must have at least one image");
        }

        Post post = Post.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .createdAt(LocalDateTime.now())
                .user(currentUser)
                .images(new ArrayList<>())
                .comments(new ArrayList<>())
                .likes(new ArrayList<>())
                .taggedUsers(new ArrayList<>())
                .build();

        request.getImageUrls().forEach(url ->
                post.getImages().add(Image.builder().imageUrl(url).post(post).build()));

        if (request.getTaggedUserIds() != null && !request.getTaggedUserIds().isEmpty()) {
            List<User> tagged = userRepository.findAllById(request.getTaggedUserIds());
            if (tagged.size() != request.getTaggedUserIds().size()) {
                throw new NotFoundException("One or more tagged users not found");
            }
            post.getTaggedUsers().addAll(tagged);
        }

        post.getLikes().add(Like.builder().isLike(false).user(currentUser).post(post).build());

        Post saved = postRepository.save(post);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public PostResponse findById(Long postId) {
        Post post = postRepository.findByIdWithDetails(postId)
                .orElseThrow(() -> new NotFoundException("Post not found: " + postId));
        return toResponse(post);
    }

    @Transactional(readOnly = true)
    public List<PostResponse> findAll() {
        return postRepository.findAllWithDetails().stream().map(this::toResponse).toList();
    }

    @Transactional
    public SimpleResponse updatePost(Long postId, PostUpdateRequest request) {
        User currentUser = jwtService.checkAuthentication();

        Post post = postRepository.findByIdWithDetails(postId)
                .orElseThrow(() -> new NotFoundException("Post not found: " + postId));

        if (!post.getUser().getId().equals(currentUser.getId())) {
            throw new ForbiddenException("You are not allowed to update this post. Only the owner can update it.");
        }

        if (request.getTitle() != null && !request.getTitle().isBlank()) {
            post.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            post.setDescription(request.getDescription());
        }
        postRepository.save(post);

        return SimpleResponse.builder()
                .httpStatus(HttpStatus.OK)
                .message("Post successfully updated")
                .build();
    }

    @Transactional
    public SimpleResponse deletePost(Long postId) {
        User currentUser = jwtService.checkAuthentication();

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new NotFoundException("Post not found: " + postId));

        if (!post.getUser().getId().equals(currentUser.getId())) {
            throw new ForbiddenException("You are not allowed to delete this post. Only the owner can delete it.");
        }

        postRepository.deleteById(postId);

        return SimpleResponse.builder()
                .httpStatus(HttpStatus.OK)
                .message("Post successfully deleted")
                .build();
    }

    @Transactional(readOnly = true)
    public List<PostResponse> getFeed() {
        User currentUser = jwtService.checkAuthentication();
        return postRepository.findFeedByUserId(currentUser.getId()).stream().map(this::toResponse).toList();
    }

    public PostResponse toResponse(Post post) {
        List<String> imageUrls = post.getImages().stream().map(Image::getImageUrl).toList();
        List<String> tagged = post.getTaggedUsers().stream().map(User::getUsername).toList();
        long likesCount = post.getLikes().stream().filter(Like::isLike).count();

        return PostResponse.builder()
                .id(post.getId())
                .title(post.getTitle())
                .description(post.getDescription())
                .createdAt(post.getCreatedAt())
                .authorUsername(post.getUser().getUsername())
                .imageUrls(imageUrls)
                .likesCount((int) likesCount)
                .commentsCount(post.getComments().size())
                .taggedUsernames(tagged)
                .build();
    }
}
