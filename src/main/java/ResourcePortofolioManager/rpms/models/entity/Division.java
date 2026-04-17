package ResourcePortofolioManager.rpms.models.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "divisions")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Division {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column
    private String shortName;  // e.g. "NCD", "DAF", "ICT"

    @Column
    private String description;

    @OneToMany(mappedBy = "division", fetch = FetchType.LAZY)
    private List<User> users;
}