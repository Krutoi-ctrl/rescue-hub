package rescuehub.model;
public enum MatchStatus {
    PENDING("На проверке"), REJECTED("Отклонено"), CONFIRMED("Подтверждено");
    private final String label;
    MatchStatus(String label) { this.label = label; }
    @Override public String toString() { return label; }
}
