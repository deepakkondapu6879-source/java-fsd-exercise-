/** Base checked exception for everything that can go wrong in the app. */
public class RideException extends Exception {
    private static final long serialVersionUID = 1L;

    public RideException(String message) { super(message); }
}
