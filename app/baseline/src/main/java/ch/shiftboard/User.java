package ch.shiftboard;

public class User {
    public long id;
    public String name;
    public String email;
    public String passwordHash;
    public long teamId;
    public String teamKey;
    public String teamName;
    public String role;
    public boolean active;
    public int upcoming;
    public Long leadId;

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getTeamKey() {
        return teamKey;
    }

    public String getTeamName() {
        return teamName;
    }

    public String getRole() {
        return role;
    }

    public boolean isActive() {
        return active;
    }

    public int getUpcoming() {
        return upcoming;
    }

    public Long getLeadId() {
        return leadId;
    }

    public boolean isAdmin() {
        return "admin".equals(role);
    }

    public boolean isLead() {
        return "lead".equals(role);
    }

    public boolean isMember() {
        return "member".equals(role);
    }

    public boolean isViewer() {
        return "viewer".equals(role);
    }
}
