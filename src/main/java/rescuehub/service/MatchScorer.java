package rescuehub.service;
import rescuehub.model.*;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
public final class MatchScorer {
    public static final int MIN_SCORE=50;
    public static final int MAX_DAYS=7;
    public record Breakdown(int district,int color,int date,int size) {
        public int total() { return district+color+date+size; }
        @Override public String toString() { return "Район: "+district+"/35 | Окрас: "+color+"/30 | Дата: "+date+"/20 | Размер: "+size+"/15"; }
    }
    public Optional<Breakdown> score(Report lost,Report found) {
        if(lost.kind()!=ReportKind.LOST || found.kind()!=ReportKind.FOUND || lost.status()!=ReportStatus.OPEN || found.status()!=ReportStatus.OPEN || lost.species()!=found.species() || found.eventDate().isBefore(lost.eventDate())) return Optional.empty();
        long days=ChronoUnit.DAYS.between(lost.eventDate(),found.eventDate());
        return Optional.of(new Breakdown(lost.district()==found.district()?35:0,lost.color()==found.color()?30:0,days<=MAX_DAYS?20:0,lost.size()==found.size()?15:0));
    }
}
