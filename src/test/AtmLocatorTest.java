package test;

import main.Atm;
import main.AtmLocator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

public class AtmLocatorTest {
    private final Atm campus = new Atm("Campus", "1 Main St", 38.65, -90.31);
    private final Atm clayton = new Atm("Clayton", "2 Main St", 38.65, -90.34);
    private final Atm downtown =
            new Atm("Downtown", "3 Main St", 38.63, -90.20);

    @Test
    void findsClosestWhenFirstInList() {
        AtmLocator locator =
                new AtmLocator(List.of(campus, clayton, downtown));
        assertEquals(campus, locator.findClosest(38.651, -90.311));
    }

    @Test
    void findsClosestWhenLastInList() {
        AtmLocator locator =
                new AtmLocator(List.of(campus, clayton, downtown));
        assertEquals(downtown, locator.findClosest(38.631, -90.21));
    }

    @Test
    void onlyAtmIsAlwaysClosest() {
        AtmLocator locator = new AtmLocator(List.of(downtown));
        assertEquals(downtown, locator.findClosest(38.65, -90.34));
    }

    @Test
    void tieReturnsFirstAtmInList() {
        Atm sameSpot = new Atm("Same Spot", "4 Main St", 38.65, -90.31);
        AtmLocator locator = new AtmLocator(List.of(campus, sameSpot));
        assertEquals(campus, locator.findClosest(38.64, -90.30));
    }

    @Test
    void rejectsEmptyList() {
        assertThrows(IllegalArgumentException.class,
                () -> new AtmLocator(List.of()));
    }

    @Test
    void distanceIsZeroAtTheAtm() {
        assertEquals(0, campus.milesFrom(38.65, -90.31), 0.0001);
    }

    @Test
    void oneDegreeOfLatitudeIsAboutSixtyNineMiles() {
        assertEquals(69, campus.milesFrom(37.65, -90.31), 0.0001);
    }

    @Test
    void longitudeDistanceShrinksAwayFromTheEquator() {
        Atm north = new Atm("North", "5 Main St", 60, 1);
        assertEquals(34.5, north.milesFrom(60, 0), 0.0001);
    }
}