package adminSE.service;

import adminSE.config.JwtService;
import adminSE.dto.request.CommentRequest;
import adminSE.dto.response.CommentResponse;
import adminSE.dto.response.SimpleResponse;
import adminSE.entity.Comment;
import adminSE.entity.Like;
import adminSE.entity.Post;
import adminSE.entity.User;
import adminSE.exceptions.ForbiddenException;
import adminSE.exceptions.NotFoundException;
import adminSE.repository.CommentRepository;
import adminSE.repository.LikeRepository;
import adminSE.repository.PostRepository;
import adminSE.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final LikeRepository likeRepository;
    private final JwtService jwtService;

    @Transactional
    public CommentResponse save(Long postId, CommentRequest request) {
        User currentUser = jwtService.checkAuthentication();

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new NotFoundException("Post not found: " + postId));

        Comment comment = Comment.builder()
                .comment(request.getComment())
                .createdAt(LocalDateTime.now())
                .user(currentUser)
                .post(post)
                .likes(new ArrayList<>())
                .build();

        comment.getLikes().add(Like.builder().isLike(false).user(currentUser).comment(comment).build());

        return toResponse(commentRepository.save(comment));
    }

    @Transactional(readOnly = true)
    public List<CommentResponse> findAllByPostId(Long postId) {
        if (!postRepository.existsById(postId)) {
            throw new NotFoundException("Post not found: " + postId);
        }
        return commentRepository.findAllByPostIdWithLikes(postId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public SimpleResponse deleteById(Long commentId) {
        User currentUser = jwtService.checkAuthentication();

        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new NotFoundException("Comment not found: " + commentId));

        if (!comment.getUser().getId().equals(currentUser.getId())) {
            throw new ForbiddenException("You are not allowed to delete this comment. Only the owner can delete it.");
        }

        commentRepository.delete(comment);

        return SimpleResponse.builder()
                .httpStatus(HttpStatus.OK)
                .message("Comment successfully deleted")
                .build();
    }

    private CommentResponse toResponse(Comment c) {
        long likesCount = c.getLikes().stream().filter(Like::isLike).count();
        return CommentResponse.builder()
                .id(c.getId())
                .comment(c.getComment())
                .authorUsername(c.getUser().getUsername())
                .createdAt(c.getCreatedAt())
                .likesCount((int) likesCount)
                .build();
    }
}
