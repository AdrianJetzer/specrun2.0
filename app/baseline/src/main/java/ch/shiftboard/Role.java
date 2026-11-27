package ch.shiftboard;

public final class Role {
    private Role() {
    }

    public static boolean canCreate(User user) {
        return user != null && (user.isAdmin() || user.isLead());
    }

    public static boolean canEdit(User user, Shift shift) {
        if (user == null || shift == null) {
            return false;
        }
        return user.isAdmin() || (user.isLead() && user.teamKey.equals(shift.teamKey));
    }

    public static boolean canCopyWeek(User user, String teamKey) {
        if (user == null) {
            return false;
        }
        return user.isAdmin() || (user.isLead() && user.teamKey.equals(teamKey));
    }

    public static boolean canDeactivate(User user) {
        return user != null && user.isAdmin();
    }

    public static boolean canSeeEditButton(User user, Shift shift) {
        return canEdit(user, shift);
    }
}
