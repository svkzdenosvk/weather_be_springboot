package be_springboot.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class UserResponseDto {

    @Schema(example = "cm9x1a2b3")
    private String id;

    @Schema(example = "john_doe")
    private String username;

    @Schema(example = "USER", allowableValues = {"USER", "ADMIN"})
    private String role;
}