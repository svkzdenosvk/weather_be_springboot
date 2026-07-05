package be_springboot.favourite;

import be_springboot.user.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
//@Table(name = "Favourite", schema = "public")

@Table(name = "`Favourite`")

@Getter
@Setter
@NoArgsConstructor
public class Favourite {

    @Id
    private String id;

    private String name;
    private String country;
    private Double lat;
    private Double lon;

    @Column(name = "`userId`", nullable = false)
    private String userId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "`userId`", insertable = false, updatable = false)
    private User user;

    @Column(name = "`createdAt`", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();
}