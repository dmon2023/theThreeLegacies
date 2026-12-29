package de.dmonski.the_three_legacies.entity;

final class BossBalance {
    private BossBalance() {}

    static int health(Element element, int players) {
        return element.trial() ? 180 : 250 + 150 * (players - 1);
    }

    static float damage(int players, int fallen) {
        float base = switch (players) {
            case 1 -> .65f;
            case 2 -> .80f;
            case 3 -> .90f;
            case 4 -> 1f;
            case 5 -> 1.05f;
            default -> 1.10f;
        };
        return base * (1 + .1f * Math.min(fallen,3));
    }

    static int delay(int ticks, int players) {
        float speed = switch (players) {
            case 1 -> .8f;
            case 2 -> .9f;
            case 3, 4 -> 1f;
            case 5 -> 1.05f;
            default -> 1.1f;
        };
        return Math.round(ticks / speed);
    }
}
