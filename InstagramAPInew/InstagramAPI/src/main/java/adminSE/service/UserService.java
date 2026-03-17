package adminSE.service;

import adminSE.dto.request.UserUpdateRequest;
import adminSE.dto.response.PostResponse;
import adminSE.dto.response.UserProfileResponse;
import adminSE.dto.response.UserResponse;
import adminSE.entity.User;
import adminSE.exceptions.AlreadyExistsException;
import adminSE.exceptions.NotFoundException;
import adminSE.repository.FollowRelationRepository;
import adminSE.repository.PostRepository;
import adminSE.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final FollowRelationRepository followRelationRepository;
    private final PostRepository postRepository;
    private final PostService postService;

    public User findEntityById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found with id: " + id));
    }

    public UserResponse findById(Long id) {
        return toResponse(findEntityById(id));
    }

    public List<UserResponse> findAll() {
        return userRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional
    public UserResponse update(Long id, UserUpdateRequest request) {
        User user = findEntityById(id);

        if (request.getUsername() != null && !request.getUsername().isBlank()
                && !request.getUsername().equals(user.getUsername())) {
            if (userRepository.existsByUsername(request.getUsername())) {
                throw new AlreadyExistsException("Username already taken: " + request.getUsername());
            }
            user.setUsername(request.getUsername());
        }
        if (request.getEmail() != null && !request.getEmail().isBlank()
                && !request.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new AlreadyExistsException("Email already registered: " + request.getEmail());
            }
            user.setEmail(request.getEmail());
        }
        if (request.getPhoneNumber() != null && !request.getPhoneNumber().isBlank()) {
            user.setPhoneNumber(request.getPhoneNumber());
        }
        return toResponse(userRepository.save(user));
    }

    @Transactional
    public void delete(Long id) {
        if (!userRepository.existsById(id)) {
            throw new NotFoundException("User not found with id: " + id);
        }
        userRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getUserProfile(Long userId) {
        User user = findEntityById(userId);

        String fullName     = user.getUserInfo() != null ? user.getUserInfo().getFullName() : null;
        String profileImage = user.getUserInfo() != null ? user.getUserInfo().getImage() : null;

        long subscribers   = followRelationRepository.countByFollowingId(userId);
        long subscriptions = followRelationRepository.countByFollowerId(userId);

        List<PostResponse> postResponses = postRepository
                .findAllByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(postService::toResponse)
                .toList();

        return UserProfileResponse.builder()
                .username(user.getUsername())
                .profileImage(profileImage)
                .fullName(fullName)
                .subscribersCount(subscribers)
                .subscriptionsCount(subscriptions)
                .posts(postResponses)
                .build();
    }

    public UserResponse toResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .build();
    }
}
