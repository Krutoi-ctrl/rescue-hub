package rescuehub.model;
public enum Size {
    SMALL("Малый"), MEDIUM("Средний"), LARGE("Большой");
    private final String label;
    Size(String label) { this.label = label; }
    @Override public String toString() { return label; }
}
