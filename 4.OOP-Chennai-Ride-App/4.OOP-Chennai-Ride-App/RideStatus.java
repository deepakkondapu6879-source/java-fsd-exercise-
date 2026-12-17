/**
 * Life cycle of a ride. The enum itself knows which moves are legal.
 */
public enum RideStatus {
    REQUESTED, ACCEPTED, STARTED, COMPLETED, CANCELLED;

    public boolean canMoveTo(RideStatus next) {
        switch (this) {
            case REQUESTED: return next == ACCEPTED || next == CANCELLED;
            case ACCEPTED:  return next == STARTED  || next == CANCELLED;
            case STARTED:   return next == COMPLETED;
            default:        return false; // COMPLETED and CANCELLED are final
        }
    }
}
