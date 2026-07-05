package be_springboot.admin;

import be_springboot.common.dto.SuccessResponseDto;
import be_springboot.user.Role;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "admin")
@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/users")
    public List<AdminUserDto> getAllUsers() {
        return adminService.getAllUsers();
    }

    @DeleteMapping("/users/{id}")
    public SuccessResponseDto deleteUser(@PathVariable String id) {
        adminService.deleteUser(id);
        return new SuccessResponseDto(true);
    }

    @PatchMapping("/users/{id}/role")
    public void updateRole(@PathVariable String id, @RequestBody Map<String, String> body) {
        Role role = Role.valueOf(body.get("role"));
        adminService.updateRole(id, role);
    }
}