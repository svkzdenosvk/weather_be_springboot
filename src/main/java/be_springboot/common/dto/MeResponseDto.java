package be_springboot.auth.dto;

import be_springboot.user.dto.UserResponseDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class MeResponseDto {

    @Schema(example = "true")
    private boolean isLoggedIn;

    @Schema
    private UserResponseDto user;
}