package ResourcePortofolioManager.rpms.models.enums;

public enum RequestStatus {
    PENDING,           // just submitted by user
    ACCEPTED,          // accepted by Division Manager
    DENIED,            // denied by Division Manager
    APPROVED,          // approved by DAF or DG
    REJECTED,          // rejected by DAF or DG
    HANDED_OVER,       // logistics completed the handover
    RETURNED           // asset returned back

}
