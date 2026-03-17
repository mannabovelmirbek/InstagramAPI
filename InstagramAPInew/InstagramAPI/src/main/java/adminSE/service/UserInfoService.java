package adminSE.service;

import adminSE.config.JwtService;
import adminSE.dto.request.UserInfoRequest;
import adminSE.dto.response.SimpleResponse;
import adminSE.dto.response.UserInfoResponse;
import adminSE.entity.User;
import adminSE.entity.UserInfo;
import adminSE.exceptions.AlreadyExistsException;
import adminSE.exceptions.ForbiddenException;
import adminSE.exceptions.NotFoundException;
import adminSE.repository.UserInfoRepository;
import adminSE.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserInfoService {

    private final UserInfoRepository userInfoRepository;
    private final UserRepository userRepository;
    private final JwtService jwtService;

    @Transactional
    public SimpleResponse saveUserInfo(Long userId, UserInfoRequest request) {
        User currentUser = jwtService.checkAuthentication();

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found with id: " + userId));

        if (!currentUser.getId().equals(user.getId())) {
            throw new ForbiddenException("You are not allowed to save user info for another user.");
        }

        if (userInfoRepository.findByUserId(userId).isPresent()) {
            throw new AlreadyExistsException("UserInfo already exists for user id: " + userId);
        }

        UserInfo userInfo = UserInfo.builder()
                .fullName(request.getFullName())
                .biography(request.getBiography())
                .gender(request.getGender())
                .image(request.getImage())
                .user(user)
                .build();

        userInfoRepository.save(userInfo);

        return SimpleResponse.builder()
                .httpStatus(HttpStatus.OK)
                .message("UserInfo successfully saved")
                .build();
    }

    public UserInfoResponse findUserInfoByUserId(Long userId) {
        UserInfo userInfo = userInfoRepository.findByUserId(userId)
                .orElseThrow(() -> new NotFoundException("UserInfo not found for user id: " + userId));
        return toResponse(userInfo);
    }

    @Transactional
    public SimpleResponse update(Long userId, UserInfoRequest request) {
        User currentUser = jwtService.checkAuthentication();

        if (!currentUser.getId().equals(userId)) {
            throw new ForbiddenException("You are not allowed to update another user's info.");
        }

        UserInfo userInfo = userInfoRepository.findByUserId(userId)
                .orElseThrow(() -> new NotFoundException("UserInfo not found for user id: " + userId));

        if (request.getFullName() != null && !request.getFullName().isBlank()) {
            userInfo.setFullName(request.getFullName());
        }
        if (request.getBiography() != null) userInfo.setBiography(request.getBiography());
        if (request.getGender() != null) userInfo.setGender(request.getGender());

        userInfoRepository.save(userInfo);

        return SimpleResponse.builder()
                .httpStatus(HttpStatus.OK)
                .message("UserInfo successfully updated")
                .build();
    }

    @Transactional
    public SimpleResponse changeImage(Long userId, String imageUrl) {
        User currentUser = jwtService.checkAuthentication();

        if (!currentUser.getId().equals(userId)) {
            throw new ForbiddenException("You are not allowed to change another user's image.");
        }
        if (imageUrl == null || imageUrl.isBlank()) {
            throw new IllegalArgumentException("Image URL must not be empty");
        }

        UserInfo userInfo = userInfoRepository.findByUserId(userId)
                .orElseThrow(() -> new NotFoundException("UserInfo not found for user id: " + userId));

        userInfo.setImage(imageUrl);
        userInfoRepository.save(userInfo);

        return SimpleResponse.builder()
                .httpStatus(HttpStatus.OK)
                .message("Profile image successfully updated")
                .build();
    }

    @Transactional
    public SimpleResponse deleteImage(Long userId) {
        User currentUser = jwtService.checkAuthentication();

        if (!currentUser.getId().equals(userId)) {
            throw new ForbiddenException("You are not allowed to delete another user's image.");
        }

        UserInfo userInfo = userInfoRepository.findByUserId(userId)
                .orElseThrow(() -> new NotFoundException("UserInfo not found for user id: " + userId));

        userInfo.setImage(null);
        userInfoRepository.save(userInfo);

        return SimpleResponse.builder()
                .httpStatus(HttpStatus.OK)
                .message("Profile image successfully deleted")
                .build();
    }

    private UserInfoResponse toResponse(UserInfo u) {
        return UserInfoResponse.builder()
                .id(u.getId())
                .fullName(u.getFullName())
                .biography(u.getBiography())
                .gender(u.getGender() != null ? u.getGender().name() : null)
                .image(u.getImage())
                .userId(u.getUser().getId())
                .build();
    }
}
