package main;

import java.util.List;

final class AtmMenuActions {
    // Sample ATMs for the demo; these are not real locations.
    private static final List<Atm> ATMS = List.of(
            new Atm("237 Bank - Campus", "1 Sample Campus Way",
                    38.6475, -90.3090),
            new Atm("237 Bank - Loop", "2 Sample Loop Ave",
                    38.6558, -90.3020),
            new Atm("237 Bank - Clayton", "3 Sample Clayton Rd",
                    38.6510, -90.3350),
            new Atm("237 Bank - Downtown", "4 Sample Market St",
                    38.6285, -90.1950));

    private enum Area {
        DANFORTH_CAMPUS("Danforth Campus", 38.6488, -90.3108),
        DELMAR_LOOP("Delmar Loop", 38.6560, -90.3050),
        CLAYTON("Clayton", 38.6490, -90.3370),
        CENTRAL_WEST_END("Central West End", 38.6440, -90.2610),
        DOWNTOWN("Downtown St. Louis", 38.6270, -90.1994);

        private final String label;
        private final double latitude;
        private final double longitude;

        Area(String label, double latitude, double longitude) {
            this.label = label;
            this.latitude = latitude;
            this.longitude = longitude;
        }
    }

    private final MenuIO ui;
    private final AtmLocator locator = new AtmLocator(ATMS);

    AtmMenuActions(MenuIO ui) {
        this.ui = ui;
    }

    void findClosestAtm() {
        Area area = selectArea();
        Atm closest = locator.findClosest(area.latitude, area.longitude);
        System.out.printf("Closest ATM to %s:%n", area.label);
        System.out.printf("%s, %s (%.1f miles away)%n",
                closest.name(),
                closest.address(),
                closest.milesFrom(area.latitude, area.longitude));
    }

    private Area selectArea() {
        Area[] areas = Area.values();
        System.out.println("Which area are you in?");
        for (int index = 0; index < areas.length; index++) {
            System.out.printf("%d. %s%n", index + 1, areas[index].label);
        }
        return areas[ui.readSelection(
                areas.length, "Please make a selection: ") - 1];
    }
}