package ResourcePortofolioManager.rpms.models.entity;

import ResourcePortofolioManager.rpms.models.enums.AssetCondition;
import ResourcePortofolioManager.rpms.models.enums.AssetStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "assets")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Asset {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Column(unique = true)
    private String serialNumber;

    @Column
    private String description;

    @Enumerated(EnumType.STRING)
    @Column
    private AssetCondition condition; // NEW, GOOD, FAIR, POOR

    @Column
    private String location; // e.g. "Store A", "HQ - Room 102"

    @Column(columnDefinition = "TEXT")
    private String specifications; // flexible JSON string

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AssetStatus status;

    @Column
    private LocalDate purchaseDate;

    @Column
    private Double purchasePrice;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "type_id", nullable = false)
    private AssetType type; // e.g. LAPTOP (which belongs to IT category)

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_to")
    private User assignedTo;
}