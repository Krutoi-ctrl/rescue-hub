package rescuehub.model;
import java.time.LocalDate;
public record Report(int id, ReportKind kind, Species species, Size size, Color color,
                     District district, LocalDate eventDate, String description, String contact,
                     ReportStatus status, String createdAt) { }
