package model;

public enum EventCategory {
    FESTA("Festa"),
    ESPORTIVO("Evento esportivo"),
    SHOW("Show"),
    CONFERENCIA("Conferência"),
    OUTROS("Outros");

    private final String displayName;

    EventCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
