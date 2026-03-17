package adminSE.service;

import adminSE.config.JwtService;
import adminSE.dto.response.LikeResponse;
import adminSE.entity.Comment;
import adminSE.entity.Like;
import adminSE.entity.Post;
import adminSE.entity.User;
import adminSE.exceptions.NotFoundException;
import adminSE.repository.CommentRepository;
import adminSE.repository.LikeRepository;
import adminSE.repository.PostRepository;
import adminSE.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LikeService {

    private final LikeRepository likeRepository;
    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final JwtService jwtService;

    @Transactional
    public LikeResponse togglePostLike(Long postId) {
        User currentUser = jwtService.checkAuthentication();

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new NotFoundException("Post not found: " + postId));

        return likeRepository.findByUserIdAndPostId(currentUser.getId(), postId)
                .map(like -> {
                    like.setLike(!like.isLike());
                    likeRepository.save(like);
                    String msg = like.isLike() ? "Post liked" : "Post unliked";
                    return new LikeResponse(like.isLike(), msg);
                })
                .orElseGet(() -> {
                    Like like = Like.builder().isLike(true).user(currentUser).post(post).build();
                    likeRepository.save(like);
                    return new LikeResponse(true, "Post liked");
                });
    }

    @Transactional
    public LikeResponse toggleCommentLike(Long commentId) {
        User currentUser = jwtService.checkAuthentication();

        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new NotFoundException("Comment not found: " + commentId));

        return likeRepository.findByUserIdAndCommentId(currentUser.getId(), commentId)
                .map(like -> {
                    like.setLike(!like.isLike());
                    likeRepository.save(like);
                    String msg = like.isLike() ? "Comment liked" : "Comment unliked";
                    return new LikeResponse(like.isLike(), msg);
                })
                .orElseGet(() -> {
                    Like like = Like.builder().isLike(true).user(currentUser).comment(comment).build();
                    likeRepository.save(like);
                    return new LikeResponse(true, "Comment liked");
                });
    }
}
