package ResourcePortofolioManager.rpms.models.enums;

public enum AssetStatus {
    AVAILABLE,         // in stock, not assigned
    ASSIGNED,          // currently with a user
    UNDER_MAINTENANCE, // being serviced
    ARCHIVED           // no longer in use

}
