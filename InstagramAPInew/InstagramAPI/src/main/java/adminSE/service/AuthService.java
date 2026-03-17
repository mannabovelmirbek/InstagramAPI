package adminSE.service;

import adminSE.config.JwtService;
import adminSE.dto.request.SignInRequest;
import adminSE.dto.request.SignUpRequest;
import adminSE.dto.response.AuthResponse;
import adminSE.dto.response.SimpleResponse;
import adminSE.entity.Follower;
import adminSE.entity.User;
import adminSE.exceptions.AlreadyExistsException;
import adminSE.repository.FollowerRepository;
import adminSE.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final FollowerRepository followerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public SimpleResponse signUp(SignUpRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new AlreadyExistsException("Username already taken: " + request.getUsername());
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new AlreadyExistsException("Email already registered: " + request.getEmail());
        }

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .phoneNumber(request.getPhoneNumber())
                .build();
        user = userRepository.save(user);

        Follower followerStats = Follower.builder()
                .user(user)
                .subscribersCount(0)
                .subscriptionsCount(0)
                .build();
        followerRepository.save(followerStats);

        String token = jwtService.generateToken(user.getUsername());
        return SimpleResponse.builder()
                .httpStatus(HttpStatus.OK)
                .message("User successfully created!")
                .build();    }

    public AuthResponse signIn(SignInRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsernameOrEmail(), request.getPassword())
        );
        User user = userRepository.findByUsername(request.getUsernameOrEmail())
                .or(() -> userRepository.findByEmail(request.getUsernameOrEmail()))
                .orElseThrow(() -> new RuntimeException("User not found"));

        String token = jwtService.generateToken(user.getUsername());
        return new AuthResponse(token, user.getUsername());
    }
}
