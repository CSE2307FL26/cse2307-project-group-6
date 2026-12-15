package main;

import java.util.List;

public final class AtmLocator {
    private final List<Atm> atms;

    public AtmLocator(List<Atm> atms) {
        if (atms.isEmpty()) {
            throw new IllegalArgumentException(
                    "At least one ATM is required.");
        }
        this.atms = List.copyOf(atms);
    }

    public Atm findClosest(double latitude, double longitude) {
        Atm closest = atms.get(0);
        for (Atm atm : atms) {
            if (atm.milesFrom(latitude, longitude)
                    < closest.milesFrom(latitude, longitude)) {
                closest = atm;
            }
        }
        return closest;
    }
}