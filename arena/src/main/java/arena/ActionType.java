package arena;

public enum ActionType {
    BASE_ATTACK("базовая атака"),
    SPECIAL_SKILL("особое умение"),
    REST("отдых");

    private final String description;

    ActionType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
