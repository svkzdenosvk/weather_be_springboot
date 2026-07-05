package be_springboot.admin;

import be_springboot.common.Constants;
import be_springboot.user.Role;
import be_springboot.user.User;
import be_springboot.user.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;

    public List<AdminUserDto> getAllUsers() {
        return userRepository.findAll().stream()
                .sorted((a, b) -> a.getCreatedAt().compareTo(b.getCreatedAt()))
                .map(u -> new AdminUserDto(
                        u.getId(),
                        u.getUsername(),
                        u.getRole().name(),
                        u.getFavourites() != null ? u.getFavourites().size() : 0
                ))
                .collect(Collectors.toList());
    }

    public void deleteUser(String id) {
        if (Constants.DEFAULT_USER_IDS.contains(id)) {
            throw new AccessDeniedException("Cannot delete default users");
        }
        if (!userRepository.existsById(id)) {
            throw new EntityNotFoundException("User not found");
        }
        userRepository.deleteById(id);
    }

    public void updateRole(String id, Role role) {
        if (Constants.DEFAULT_USER_IDS.contains(id)) {
            throw new AccessDeniedException("Cannot change role of default users");
        }
        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
        user.setRole(role);
        userRepository.save(user);
    }
}