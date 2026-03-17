package adminSE.service;

import adminSE.dto.response.SubscribeResponse;
import adminSE.dto.response.UserSearchResponse;
import adminSE.entity.FollowRelation;
import adminSE.entity.User;
import adminSE.exceptions.NotFoundException;
import adminSE.repository.FollowRelationRepository;
import adminSE.repository.FollowerRepository;
import adminSE.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class FollowerService {

    private final FollowRelationRepository followRelationRepository;
    private final FollowerRepository followerRepository;
    private final UserRepository userRepository;

    public List<UserSearchResponse> search(String query) {
        if (query == null || query.isBlank()) {
            throw new IllegalArgumentException("Search query must not be empty");
        }
        String q = query.toLowerCase();
        return userRepository.findAll().stream()
                .filter(u -> u.getUsername().toLowerCase().contains(q)
                        || (u.getUserInfo() != null
                            && u.getUserInfo().getFullName().toLowerCase().contains(q)))
                .map(this::toSearchResponse)
                .toList();
    }

    @Transactional
    public SubscribeResponse subscribe(Long currentUserId, Long targetUserId) {
        if (currentUserId.equals(targetUserId)) {
            throw new IllegalArgumentException("You cannot subscribe to yourself");
        }
        User currentUser = getUser(currentUserId);
        User targetUser = getUser(targetUserId);

        Optional<FollowRelation> existing = followRelationRepository
                .findByFollowerAndFollowing(currentUser, targetUser);

        if (existing.isPresent()) {
            followRelationRepository.delete(existing.get());
            adjustStats(currentUserId, -1, 0);
            adjustStats(targetUserId, 0, -1);
            return SubscribeResponse.builder()
                    .userId(targetUserId)
                    .username(targetUser.getUsername())
                    .subscribed(false)
                    .buttonLabel("Подписаться")
                    .build();
        } else {
            followRelationRepository.save(FollowRelation.builder()
                    .follower(currentUser).following(targetUser).build());
            adjustStats(currentUserId, 1, 0);
            adjustStats(targetUserId, 0, 1);
            return SubscribeResponse.builder()
                    .userId(targetUserId)
                    .username(targetUser.getUsername())
                    .subscribed(true)
                    .buttonLabel("Отменить подписку")
                    .build();
        }
    }

    public List<UserSearchResponse> getAllSubscribersByUserId(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new NotFoundException("User not found: " + userId);
        }
        return followRelationRepository.findSubscribersByUserId(userId)
                .stream().map(this::toSearchResponse).toList();
    }

    public List<UserSearchResponse> getAllSubscriptionsByUserId(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new NotFoundException("User not found: " + userId);
        }
        return followRelationRepository.findSubscriptionsByUserId(userId)
                .stream().map(this::toSearchResponse).toList();
    }

    private void adjustStats(Long userId, int subscriptionsDelta, int subscribersDelta) {
        followerRepository.findByUserId(userId).ifPresent(stats -> {
            stats.setSubscriptionsCount(Math.max(0, stats.getSubscriptionsCount() + subscriptionsDelta));
            stats.setSubscribersCount(Math.max(0, stats.getSubscribersCount() + subscribersDelta));
            followerRepository.save(stats);
        });
    }

    private User getUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found: " + id));
    }

    private UserSearchResponse toSearchResponse(User u) {
        String image = u.getUserInfo() != null ? u.getUserInfo().getImage() : null;
        String fullName = u.getUserInfo() != null ? u.getUserInfo().getFullName() : null;
        return UserSearchResponse.builder()
                .id(u.getId())
                .username(u.getUsername())
                .fullName(fullName)
                .profileImage(image)
                .build();
    }
}
