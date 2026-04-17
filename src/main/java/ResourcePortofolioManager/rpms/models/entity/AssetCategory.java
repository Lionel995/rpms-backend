package ResourcePortofolioManager.rpms.models.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "asset_categories")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AssetCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String name; // e.g. IT, OFFICE, LAB, VEHICLE

    @Column
    private String description;

    @OneToMany(mappedBy = "category", fetch = FetchType.LAZY)
    private List<AssetType> types;
}