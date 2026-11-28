package ch.shiftboard;

/**
 * Keeps the logged-in person in a static holder.
 */
public final class CurrentUserHolder {
    private static volatile User current;

    private CurrentUserHolder() {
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
