package adminSE.repository;

import adminSE.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    @Query("SELECT DISTINCT c FROM Comment c LEFT JOIN FETCH c.likes WHERE c.post.id = :postId")
    List<Comment> findAllByPostIdWithLikes(@Param("postId") Long postId);
}
