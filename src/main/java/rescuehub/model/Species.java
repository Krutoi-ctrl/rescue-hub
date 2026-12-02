package rescuehub.model;
public enum Species {
    DOG("Собака"), CAT("Кошка"), OTHER("Другое");
    private final String label;
    Species(String label) { this.label = label; }
    @Override public String toString() { return label; }
}
