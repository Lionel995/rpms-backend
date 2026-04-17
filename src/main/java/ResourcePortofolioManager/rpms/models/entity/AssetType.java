package ResourcePortofolioManager.rpms.models.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "asset_types")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class AssetType {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    private UUID id;

    @Column(nullable = false)
    private String name;  // e.g. LAPTOP, TABLE, MICROSCOPE, CAR

    @Column
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private AssetCategory category;  // belongs to a category

    @OneToMany(mappedBy = "type", fetch = FetchType.LAZY)
    private List<Asset> assets;
}