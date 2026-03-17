package adminSE.repository;

import adminSE.entity.FollowRelation;
import adminSE.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FollowRelationRepository extends JpaRepository<FollowRelation, Long> {

    Optional<FollowRelation> findByFollowerAndFollowing(User follower, User following);

    @Query("SELECT fr.follower FROM FollowRelation fr WHERE fr.following.id = :userId")
    List<User> findSubscribersByUserId(@Param("userId") Long userId);

    @Query("SELECT fr.following FROM FollowRelation fr WHERE fr.follower.id = :userId")
    List<User> findSubscriptionsByUserId(@Param("userId") Long userId);

    long countByFollowingId(Long followingId);

    long countByFollowerId(Long followerId);
}
