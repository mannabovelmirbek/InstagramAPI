package adminSE.repository;

import adminSE.entity.Post;
import adminSE.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PostRepository extends JpaRepository<Post, Long> {

    // Бир гана images FETCH кылабыз — калгандары @BatchSize аркылуу lazy жүктөлөт
    @Query("SELECT DISTINCT p FROM Post p LEFT JOIN FETCH p.images WHERE p.id = :id")
    Optional<Post> findByIdWithDetails(@Param("id") Long id);

    @Query("SELECT DISTINCT p FROM Post p LEFT JOIN FETCH p.images " +
            "WHERE p.user.id = :userId ORDER BY p.createdAt DESC")
    List<Post> findAllByUserIdOrderByCreatedAtDesc(@Param("userId") Long userId);

    @Query("SELECT DISTINCT p FROM Post p LEFT JOIN FETCH p.images")
    List<Post> findAllWithDetails();

    @Query("SELECT DISTINCT p FROM Post p LEFT JOIN FETCH p.images " +
            "WHERE p.user.id = :userId " +
            "OR p.user.id IN (SELECT fr.following.id FROM FollowRelation fr WHERE fr.follower.id = :userId) " +
            "ORDER BY p.createdAt DESC")
    List<Post> findFeedByUserId(@Param("userId") Long userId);

}