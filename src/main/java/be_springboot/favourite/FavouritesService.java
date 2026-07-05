package be_springboot.favourite;

import be_springboot.favourite.dto.AddFavouriteRequest;
import be_springboot.favourite.dto.FavouriteResponseDto;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FavouritesService {

    private final FavouriteRepository favouriteRepository;

    public List<FavouriteResponseDto> getAll(String userId) {
        return favouriteRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public FavouriteResponseDto add(String userId, AddFavouriteRequest dto) {
        Favourite favourite = new Favourite();
        favourite.setId(UUID.randomUUID().toString());
        favourite.setName(dto.getName());
        favourite.setCountry(dto.getCountry());
        favourite.setLat(dto.getLat());
        favourite.setLon(dto.getLon());
        favourite.setUserId(userId);
        favourite.setCreatedAt(Instant.now());

        return toDto(favouriteRepository.save(favourite));
    }

    public void remove(String userId, String favouriteId) {
        Favourite favourite = favouriteRepository.findById(favouriteId)
                .orElseThrow(() -> new EntityNotFoundException("Favourite not found"));

        if (!favourite.getUserId().equals(userId)) {
            throw new EntityNotFoundException("Favourite not found");
        }

        favouriteRepository.delete(favourite);
    }

    private FavouriteResponseDto toDto(Favourite f) {
        return new FavouriteResponseDto(f.getId(), f.getName(), f.getCountry(), f.getLat(), f.getLon(), f.getUserId());
    }
}