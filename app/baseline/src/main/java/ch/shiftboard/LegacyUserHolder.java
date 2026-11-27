package ch.shiftboard;

/**
 * The old app keeps the logged-in person in a static holder. With more than
 * one session this is wrong, but the baseline does it anyway.
 */
public final class LegacyUserHolder {
    private static volatile User current;

    private LegacyUserHolder() {
    }

    public static void set(User user) {
        current = user;
    }

    public static User get() {
        return current;
    }

    public static void clear() {
        current = null;
    }
}
