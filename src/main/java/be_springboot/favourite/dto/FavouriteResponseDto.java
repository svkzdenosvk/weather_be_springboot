package be_springboot.favourite.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class FavouriteResponseDto {

    @Schema(example = "cm9x1a2b3")
    private String id;

    @Schema(example = "Bratislava")
    private String name;

    @Schema(example = "SK")
    private String country;

    @Schema(example = "48.1486")
    private Double lat;

    @Schema(example = "17.1077")
    private Double lon;

    @Schema(example = "cm9x1a2b3")
    private String userId;
}