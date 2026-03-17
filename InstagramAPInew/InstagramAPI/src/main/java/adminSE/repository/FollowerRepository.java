package adminSE.repository;

import adminSE.entity.Follower;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface FollowerRepository extends JpaRepository<Follower, Long> {
    Optional<Follower> findByUserId(Long userId);
}
