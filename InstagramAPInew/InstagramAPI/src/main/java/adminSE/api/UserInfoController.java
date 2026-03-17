package adminSE.api;

import adminSE.dto.request.UserInfoRequest;
import adminSE.dto.response.SimpleResponse;
import adminSE.dto.response.UserInfoResponse;
import adminSE.service.UserInfoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user-info")
@RequiredArgsConstructor
public class UserInfoController {

    private final UserInfoService userInfoService;

    // Токен аркылуу өзүнүн userInfo'сун сактайт
    @PostMapping("/{userId}")
    public ResponseEntity<SimpleResponse> saveUserInfo(@PathVariable Long userId,
                                                        @Valid @RequestBody UserInfoRequest request) {
        return ResponseEntity.ok(userInfoService.saveUserInfo(userId, request));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<UserInfoResponse> getUserInfo(@PathVariable Long userId) {
        return ResponseEntity.ok(userInfoService.findUserInfoByUserId(userId));
    }

    // Токен аркылуу ownership текшерет
    @PutMapping("/{userId}")
    public ResponseEntity<SimpleResponse> update(@PathVariable Long userId,
                                                  @RequestBody UserInfoRequest request) {
        return ResponseEntity.ok(userInfoService.update(userId, request));
    }

    @PatchMapping("/{userId}/image")
    public ResponseEntity<SimpleResponse> changeImage(@PathVariable Long userId,
                                                       @RequestParam String imageUrl) {
        return ResponseEntity.ok(userInfoService.changeImage(userId, imageUrl));
    }

    @DeleteMapping("/{userId}/image")
    public ResponseEntity<SimpleResponse> deleteImage(@PathVariable Long userId) {
        return ResponseEntity.ok(userInfoService.deleteImage(userId));
    }
}
