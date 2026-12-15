package main;

public record Atm(
        String name, String address, double latitude, double longitude) {
    private static final double MILES_PER_DEGREE = 69.0;

    /** Straight-line distance, accurate enough within one city. */
    public double milesFrom(double fromLatitude, double fromLongitude) {
        double north = (latitude - fromLatitude) * MILES_PER_DEGREE;
        double east = (longitude - fromLongitude) * MILES_PER_DEGREE
                * Math.cos(Math.toRadians(fromLatitude));
        return Math.hypot(north, east);
    }
}