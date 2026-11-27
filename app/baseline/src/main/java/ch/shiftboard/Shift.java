package ch.shiftboard;

public class Shift {
    public long id;
    public long teamId;
    public String teamKey;
    public String teamName;
    public Long assigneeId;
    public String assigneeName;
    public String kind;
    public String status;
    public String start;
    public String end;
    public boolean editable;

    public long getId() {
        return id;
    }

    public String getTeamKey() {
        return teamKey;
    }

    public String getTeamName() {
        return teamName;
    }

    public Long getAssigneeId() {
        return assigneeId;
    }

    public String getAssigneeName() {
        return assigneeName;
    }

    public String getKind() {
        return kind;
    }

    public String getStatus() {
        return status;
    }

    public String getStart() {
        return start;
    }

    public String getEnd() {
        return end;
    }

    public boolean isEditable() {
        return editable;
    }
}
