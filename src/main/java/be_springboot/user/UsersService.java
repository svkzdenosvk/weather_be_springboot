package be_springboot.user;

import be_springboot.auth.InvalidCredentialsException;
import be_springboot.auth.UsernameAlreadyExistsException;
import be_springboot.common.Constants;
import be_springboot.user.dto.UpdateUserRequest;
import be_springboot.user.dto.UserResponseDto;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UsersService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserResponseDto findById(String id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        return toDto(user);
    }

    public UserResponseDto update(String id, UpdateUserRequest dto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        if (Constants.DEFAULT_USER_IDS.contains(id)) {
            throw new AccessDeniedException("Cannot edit default users");
        }

        if (dto.getNewPassword() != null) {
            if (dto.getCurrentPassword() == null) {
                throw new InvalidCredentialsException("Current password required");
            }
            if (!passwordEncoder.matches(dto.getCurrentPassword(), user.getPassword())) {
                throw new InvalidCredentialsException("Invalid current password");
            }
            user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        }

        if (dto.getUsername() != null && !dto.getUsername().equals(user.getUsername())) {
            if (userRepository.existsByUsername(dto.getUsername())) {
                throw new UsernameAlreadyExistsException("Username already taken");
            }
            user.setUsername(dto.getUsername());
        }

        User saved = userRepository.save(user);
        return toDto(saved);
    }

    private UserResponseDto toDto(User user) {
        return new UserResponseDto(user.getId(), user.getUsername(), user.getRole().name());
    }
}