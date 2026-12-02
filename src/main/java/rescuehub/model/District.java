package rescuehub.model;
public enum District {
    A("Район А"), B("Район Б"), C("Район В"), D("Район Г"), E("Район Д");
    private final String label;
    District(String label) { this.label = label; }
    @Override public String toString() { return label; }
}
