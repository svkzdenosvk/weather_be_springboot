package be_springboot.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateUserRequest {

    @Schema(example = "john_doe", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    @Size(min = 3, max = 20)
    private String username;

    @Schema(example = "OldPassword123*", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private String currentPassword;

    @Schema(example = "NewPassword123*", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    @Size(min = 6, max = 128)
    @Pattern(regexp = ".*[A-Z].*", message = "Password must contain uppercase letter")
    @Pattern(regexp = ".*[0-9].*", message = "Password must contain a number")
    private String newPassword;
}