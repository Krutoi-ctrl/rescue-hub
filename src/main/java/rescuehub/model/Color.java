package rescuehub.model;
public enum Color {
    BLACK("Чёрный"), WHITE("Белый"), GRAY("Серый"), BROWN("Коричневый"), MIXED("Смешанный"), OTHER("Другой");
    private final String label;
    Color(String label) { this.label = label; }
    @Override public String toString() { return label; }
}
