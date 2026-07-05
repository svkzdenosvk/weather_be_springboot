package be_springboot.favourite.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AddFavouriteRequest {

    @Schema(example = "Bratislava")
    @NotNull
    private String name;

    @Schema(example = "Slovakia")
    @NotNull
    private String country;

    @NotNull
    private Double lat;

    @NotNull
    private Double lon;
}