package rescuehub.model;
public enum ReportKind {
    LOST("Потерялись"), FOUND("Найдены");
    private final String label;
    ReportKind(String label) { this.label = label; }
    @Override public String toString() { return label; }
}
