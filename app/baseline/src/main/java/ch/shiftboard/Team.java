package ch.shiftboard;

public class Team {
    public long id;
    public String key;
    public String name;
    public String zone;

    public Team(long id, String key, String name, String zone) {
        this.id = id;
        this.key = key;
        this.name = name;
        this.zone = zone;
    }

    public long getId() {
        return id;
    }

    public String getKey() {
        return key;
    }

    public String getName() {
        return name;
    }

    public String getZone() {
        return zone;
    }
}
