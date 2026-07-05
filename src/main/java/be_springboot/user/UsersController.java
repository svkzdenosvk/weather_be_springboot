package be_springboot.user;

import be_springboot.user.dto.UpdateUserRequest;
import be_springboot.user.dto.UserResponseDto;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@Tag(name = "users")
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UsersController {

    private final UsersService usersService;

    @GetMapping("/me")
    public UserResponseDto getMe(Authentication authentication) {
        String userId = (String) authentication.getPrincipal();
        return usersService.findById(userId);
    }

    @GetMapping("/{id}")
    public UserResponseDto findById(@PathVariable String id) {
        return usersService.findById(id);
    }

    @PatchMapping("/me")
    public UserResponseDto updateMe(Authentication authentication, @Valid @RequestBody UpdateUserRequest dto) {
        String userId = (String) authentication.getPrincipal();
        return usersService.update(userId, dto);
    }

    @PatchMapping("/{id}")
    public UserResponseDto update(Authentication authentication, @PathVariable String id, @Valid @RequestBody UpdateUserRequest dto) {
        String currentUserId = (String) authentication.getPrincipal();
        String role = authentication.getAuthorities().iterator().next().getAuthority();

        if (!role.equals("ROLE_ADMIN") && !currentUserId.equals(id)) {
            throw new AccessDeniedException("Forbidden");
        }
        return usersService.update(id, dto);
    }
}