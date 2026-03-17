package adminSE.api;

import adminSE.dto.response.SubscribeResponse;
import adminSE.dto.response.UserSearchResponse;
import adminSE.service.FollowerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/followers")
@RequiredArgsConstructor
public class FollowerController {

    private final FollowerService followerService;

    @GetMapping("/search")
    public ResponseEntity<List<UserSearchResponse>> search(@RequestParam String query) {
        return ResponseEntity.ok(followerService.search(query));
    }

  
    @PostMapping("/subscribe")
    public ResponseEntity<SubscribeResponse> subscribe(@RequestParam Long currentUserId,
                                                        @RequestParam Long targetUserId) {
        return ResponseEntity.ok(followerService.subscribe(currentUserId, targetUserId));
    }

    @GetMapping("/{userId}/subscribers")
    public ResponseEntity<List<UserSearchResponse>> getSubscribers(@PathVariable Long userId) {
        return ResponseEntity.ok(followerService.getAllSubscribersByUserId(userId));
    }

    @GetMapping("/{userId}/subscriptions")
    public ResponseEntity<List<UserSearchResponse>> getSubscriptions(@PathVariable Long userId) {
        return ResponseEntity.ok(followerService.getAllSubscriptionsByUserId(userId));
    }
}
