/**
 * A named place in Chennai. Immutable value class (encapsulation).
 */
public final class Location {
    private final String name;
    private final double latitude;
    private final double longitude;

    // Well-known Chennai places
    public static final Location CENTRAL        = new Location("Chennai Central", 13.0827, 80.2707);
    public static final Location T_NAGAR        = new Location("T Nagar", 13.0418, 80.2341);
    public static final Location ADYAR          = new Location("Adyar", 13.0012, 80.2565);
    public static final Location ANNA_NAGAR     = new Location("Anna Nagar", 13.0850, 80.2101);
    public static final Location VELACHERY      = new Location("Velachery", 12.9815, 80.2180);
    public static final Location MARINA_BEACH   = new Location("Marina Beach", 13.0500, 80.2824);
    public static final Location AIRPORT        = new Location("Chennai Airport (MAA)", 12.9941, 80.1709);
    public static final Location GUINDY         = new Location("Guindy", 13.0067, 80.2206);
    public static final Location TAMBARAM       = new Location("Tambaram", 12.9249, 80.1000);
    public static final Location SHOLINGANALLUR = new Location("Sholinganallur (OMR)", 12.9010, 80.2279);

    public Location(String name, double latitude, double longitude) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Location name is required");
        }
        if (latitude < -90 || latitude > 90 || longitude < -180 || longitude > 180) {
            throw new IllegalArgumentException("Invalid coordinates for " + name);
        }
        this.name = name;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public String getName()      { return name; }
    public double getLatitude()  { return latitude; }
    public double getLongitude() { return longitude; }

    /** Great-circle distance (haversine) in kilometres. */
    public double distanceTo(Location other) {
        final double earthRadiusKm = 6371.0;
        double dLat = Math.toRadians(other.latitude - latitude);
        double dLon = Math.toRadians(other.longitude - longitude);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(latitude)) * Math.cos(Math.toRadians(other.latitude))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return earthRadiusKm * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Location)) return false;
        Location l = (Location) o;
        return name.equals(l.name) && latitude == l.latitude && longitude == l.longitude;
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(name, latitude, longitude);
    }

    @Override
    public String toString() {
        return name;
    }
}
