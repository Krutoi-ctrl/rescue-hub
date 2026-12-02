package rescuehub.service;
import rescuehub.model.*;
import rescuehub.repository.*;
import java.time.LocalDate;
import java.sql.Connection;
import java.util.*;
public final class ReportService {
    private final SQLiteConnection db;
    private final ReportRepository reports=new ReportRepository();
    private final MatchRepository matches=new MatchRepository();
    private final MatchScorer scorer=new MatchScorer();
    public ReportService(SQLiteConnection db) { this.db=db; }
    public List<Report> all() throws Exception { try(Connection c=db.open()) { return reports.all(c); } }
    public void save(Report r) throws Exception {
        if(r.kind()==null || r.species()==null || r.size()==null || r.color()==null || r.district()==null || r.eventDate()==null) throw new IllegalArgumentException("Заполните обязательные поля");
        if(r.eventDate().isAfter(LocalDate.now())) throw new IllegalArgumentException("Дата происшествия не может быть в будущем");
        String desc=Objects.toString(r.description(),"").strip(), contact=Objects.toString(r.contact(),"").strip();
        if(desc.length()<10 || desc.length()>500) throw new IllegalArgumentException("Описание: от 10 до 500 символов");
        if(contact.length()<3 || contact.length()>80) throw new IllegalArgumentException("Контакт: от 3 до 80 символов");
        Report clean=new Report(r.id(),r.kind(),r.species(),r.size(),r.color(),r.district(),r.eventDate(),desc,contact,ReportStatus.OPEN,r.createdAt());
        Transactions.run(db,c->{
            if(clean.id()==0) reports.insert(c,clean);
            else {
                if(reports.get(c,clean.id()).status()!=ReportStatus.OPEN) throw new IllegalStateException("Редактировать можно только активные объявления");
                reports.update(c,clean);
                for(Match m:matches.all(c)) if(m.status()==MatchStatus.PENDING && (m.lostId()==clean.id() || m.foundId()==clean.id())) {
                    var score=scorer.score(reports.get(c,m.lostId()),reports.get(c,m.foundId()));
                    if(score.isPresent() && score.get().total()>=MatchScorer.MIN_SCORE) matches.updateScore(c,m.id(),score.get().total()); else matches.deletePending(c,m.id());
                }
            } return null;
        });
    }
    public void archive(int id) throws Exception { Transactions.run(db,c->{ reports.setStatus(c,id,ReportStatus.ARCHIVED); matches.rejectRelated(c,id); return null; }); }
}
