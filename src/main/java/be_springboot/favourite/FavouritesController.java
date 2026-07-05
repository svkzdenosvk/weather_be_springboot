package be_springboot.favourite;

import be_springboot.common.dto.SuccessResponseDto;
import be_springboot.favourite.dto.AddFavouriteRequest;
import be_springboot.favourite.dto.FavouriteResponseDto;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "favourites")
@RestController
@RequestMapping("/favourites")
@RequiredArgsConstructor
public class FavouritesController {

    private final FavouritesService favouritesService;

    @GetMapping
    public List<FavouriteResponseDto> getAll(Authentication authentication) {
        String userId = (String) authentication.getPrincipal();
        return favouritesService.getAll(userId);
    }

    @PostMapping
    public FavouriteResponseDto add(Authentication authentication, @Valid @RequestBody AddFavouriteRequest dto) {
        String userId = (String) authentication.getPrincipal();
        return favouritesService.add(userId, dto);
    }

    @DeleteMapping("/{id}")
    public SuccessResponseDto remove(Authentication authentication, @PathVariable String id) {
        String userId = (String) authentication.getPrincipal();
        favouritesService.remove(userId, id);
        return new SuccessResponseDto(true);
    }
}