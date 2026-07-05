package be_springboot.favourite;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FavouriteRepository extends JpaRepository<Favourite, String> {
    List<Favourite> findByUserIdOrderByCreatedAtDesc(String userId);
}