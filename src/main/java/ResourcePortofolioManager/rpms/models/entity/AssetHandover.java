package ResourcePortofolioManager.rpms.models.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "asset_handovers")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class AssetHandover {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "request_id", nullable = false)
    private AssetRequest request;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "handed_over_by", nullable = false)
    private User handedOverBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "received_by", nullable = false)
    private User receivedBy;

    @Column
    private LocalDateTime handedOverAt;

    @Column
    private LocalDateTime returnedAt;

    @Column
    @Builder.Default
    private boolean isReturned = false;
}