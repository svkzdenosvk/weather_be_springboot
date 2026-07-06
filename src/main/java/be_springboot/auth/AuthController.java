package be_springboot.auth;

import be_springboot.auth.dto.*;
import be_springboot.common.dto.SuccessResponseDto;
import be_springboot.security.JwtUtil;
import be_springboot.user.User;
import be_springboot.user.UserRepository;
import be_springboot.user.dto.UserResponseDto;
import io.jsonwebtoken.Claims;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseCookie;

import java.util.Optional;

@Tag(name = "auth")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;

    @Value("${server.env:development}")
    private String environment;

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(@Valid @RequestBody LoginRequest dto, HttpServletResponse response) {
        User user = authService.validateUser(dto);

        String shortToken = jwtUtil.signShortToken(user.getId(), user.getUsername(), user.getRole());
        String longToken = jwtUtil.signLongToken(user.getId());

        addCookie(response, "shortTerm_token", shortToken, 15 * 60);
        addCookie(response, "longTerm_token", longToken, 7 * 24 * 60 * 60);

        UserResponseDto userDto = new UserResponseDto(user.getId(), user.getUsername(), user.getRole().name());
        return ResponseEntity.ok(new LoginResponseDto(userDto));
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponseDto> register(@Valid @RequestBody RegisterRequest dto) {
        User user = authService.register(dto);
        UserResponseDto responseDto = new UserResponseDto(user.getId(), user.getUsername(), user.getRole().name());
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDto);
    }

    @GetMapping("/logout")
    public ResponseEntity<SuccessResponseDto> logout(HttpServletResponse response) {
        clearCookie(response, "shortTerm_token");
        clearCookie(response, "longTerm_token");
        return ResponseEntity.ok(new SuccessResponseDto(true));
    }

    @GetMapping("/me")
    public ResponseEntity<MeResponseDto> me(HttpServletRequest request, HttpServletResponse response) {
        String shortToken = getCookieValue(request, "shortTerm_token");
        String longToken = getCookieValue(request, "longTerm_token");

        if (shortToken != null) {
            try {
                Claims claims = jwtUtil.verifyToken(shortToken);
                Optional<User> userOpt = userRepository.findById(claims.get("id", String.class));
                if (userOpt.isPresent()) {
                    return ResponseEntity.ok(toMeResponse(userOpt.get()));
                }
            } catch (Exception ignored) {
                // short token invalid/expired, fall through to long token
            }
        }

        if (longToken == null) {
            return ResponseEntity.ok(new MeResponseDto(false, null));
        }

        try {
            Claims claims = jwtUtil.verifyToken(longToken);
            Optional<User> userOpt = userRepository.findById(claims.get("id", String.class));
            if (userOpt.isEmpty()) {
                return ResponseEntity.ok(new MeResponseDto(false, null));
            }

            User user = userOpt.get();
            String newShortToken = jwtUtil.signShortToken(user.getId(), user.getUsername(), user.getRole());
            addCookie(response, "shortTerm_token", newShortToken, 15 * 60);

            return ResponseEntity.ok(toMeResponse(user));
        } catch (Exception e) {
            return ResponseEntity.ok(new MeResponseDto(false, null));
        }
    }

    @GetMapping("/check-username/{username}")
    public ResponseEntity<UsernameCheckResponseDto> checkUsername(@PathVariable String username) {
        boolean exists = authService.usernameExists(username);
        return ResponseEntity.ok(new UsernameCheckResponseDto(!exists));
    }

    // ─── Helpers ─────────────────────────────────────────

    private MeResponseDto toMeResponse(User user) {
        UserResponseDto userDto = new UserResponseDto(user.getId(), user.getUsername(), user.getRole().name());
        return new MeResponseDto(true, userDto);
    }

    private void addCookie(HttpServletResponse response, String name, String value, int maxAgeSeconds) {

        boolean isProd = !"development".equals(environment);

        ResponseCookie cookie = ResponseCookie.from(name, value)
                .httpOnly(true)
                .secure(isProd)
                .path("/")
                .maxAge(maxAgeSeconds)
                .sameSite(isProd ? "None" : "Lax")
                .build();

        response.addHeader("Set-Cookie", cookie.toString());
    }

    private void clearCookie(HttpServletResponse response, String name) {
        boolean isProd = !"development".equals(environment);

        ResponseCookie cookie = ResponseCookie.from(name, "")
                .httpOnly(true)
                .secure(isProd)
                .path("/")
                .maxAge(0)
                .sameSite(isProd ? "None" : "Lax")
                .build();

        response.addHeader("Set-Cookie", cookie.toString());
    }

    private String getCookieValue(HttpServletRequest request, String name) {
        if (request.getCookies() == null) return null;
        for (Cookie cookie : request.getCookies()) {
            if (cookie.getName().equals(name)) return cookie.getValue();
        }
        return null;
    }
}