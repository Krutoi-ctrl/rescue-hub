package rescuehub.service;
import rescuehub.model.*;
import rescuehub.repository.*;
import java.sql.Connection;
import java.util.*;
public final class MatchService {
    private final SQLiteConnection db;
    private final ReportRepository reports=new ReportRepository();
    private final MatchRepository matches=new MatchRepository();
    private final MatchScorer scorer=new MatchScorer();
    public record Snapshot(List<Report> reports,List<Match> matches,Map<Integer,MatchScorer.Breakdown> breakdowns) {
        public Snapshot(List<Report> reports,List<Match> matches) { this(reports,matches,Map.of()); }
    }
    public MatchService(SQLiteConnection db) { this.db=db; }
    public Snapshot snapshot() throws Exception { return Transactions.run(db,c->{
        var list=reports.all(c); var pairs=matches.all(c); Map<Integer,Report> byId=new HashMap<>(); list.forEach(r->byId.put(r.id(),r)); Map<Integer,MatchScorer.Breakdown> breakdowns=new HashMap<>();
        for(Match m:pairs) if(m.status()==MatchStatus.PENDING) scorer.score(byId.get(m.lostId()),byId.get(m.foundId())).ifPresent(b->breakdowns.put(m.id(),b));
        return new Snapshot(list,pairs,Map.copyOf(breakdowns));
    }); }
    // null = поиск по всем объявлениям; ID = только для выбранного объявления.
    public void search(Integer id) throws Exception {
        Transactions.run(db,c->{
            List<Report> all=reports.all(c);
            if(id!=null && reports.get(c,id).status()!=ReportStatus.OPEN) throw new IllegalStateException("Объявление не активно");
            for(Match m:matches.all(c)) if(m.status()==MatchStatus.PENDING && (id==null || m.lostId()==id || m.foundId()==id)) {
                var score=scorer.score(reports.get(c,m.lostId()),reports.get(c,m.foundId()));
                if(score.isEmpty() || score.get().total()<MatchScorer.MIN_SCORE) matches.deletePending(c,m.id());
            }
            for(Report lost:all) if(lost.kind()==ReportKind.LOST) for(Report found:all) if(found.kind()==ReportKind.FOUND && (id==null || lost.id()==id || found.id()==id)) {
                var score=scorer.score(lost,found);
                if(score.isPresent() && score.get().total()>=MatchScorer.MIN_SCORE) matches.upsert(c,lost.id(),found.id(),score.get().total());
            } return null;
        });
    }
    public void confirm(int id) throws Exception {
        Transactions.run(db,c->{
            Match m=matches.get(c,id);
            if(m.status()!=MatchStatus.PENDING) throw new IllegalStateException("Решение уже принято");
            int score=scorer.score(reports.get(c,m.lostId()),reports.get(c,m.foundId())).map(MatchScorer.Breakdown::total).orElse(-1);
            if(score<MatchScorer.MIN_SCORE) throw new IllegalStateException("Пара больше не соответствует условиям");
            matches.decide(c,id,MatchStatus.CONFIRMED,score);
            reports.setStatus(c,m.lostId(),ReportStatus.RESOLVED);
            reports.setStatus(c,m.foundId(),ReportStatus.RESOLVED);
            matches.rejectRelated(c,m.lostId()); matches.rejectRelated(c,m.foundId());
            return null;
        });
    }
    public void reject(int id) throws Exception { Transactions.run(db,c->{ Match m=matches.get(c,id); matches.decide(c,id,MatchStatus.REJECTED,m.score()); return null; }); }
}
