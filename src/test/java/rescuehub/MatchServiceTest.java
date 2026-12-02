package rescuehub;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import rescuehub.model.*;
import rescuehub.repository.SQLiteConnection;
import rescuehub.service.*;
import java.nio.file.Path;
import java.time.LocalDate;
import java.sql.*;
import static org.junit.jupiter.api.Assertions.*;
class MatchServiceTest {
    @TempDir Path temp;
    private SQLiteConnection db; private MatchService matches; private ReportService reports;
    @BeforeEach void setup() throws Exception { db=new SQLiteConnection(temp.resolve("test.db"));db.initialize(false);matches=new MatchService(db);reports=new ReportService(db);reports.save(draft(ReportKind.LOST,0));reports.save(draft(ReportKind.FOUND,1));reports.save(draft(ReportKind.FOUND,2));matches.search(null); }
    private Report draft(ReportKind kind,int offset){return new Report(0,kind,Species.CAT,Size.MEDIUM,Color.GRAY,District.A,LocalDate.now().minusDays(10).plusDays(offset),"Учебное описание животного","demo@example.invalid",ReportStatus.OPEN,null);}
    private Match first() throws Exception {return matches.snapshot().matches().get(0);}
    @Test void noDuplicatesAndNoReopen() throws Exception {int id=first().id();matches.reject(id);matches.search(null);matches.search(null);var s=matches.snapshot();assertEquals(2,s.matches().size());assertEquals(1,s.matches().stream().filter(m->m.status()==MatchStatus.REJECTED).count());assertTrue(s.reports().stream().allMatch(r->r.status()==ReportStatus.OPEN));}
    @Test void confirmAndPersist() throws Exception {Match m=first();matches.confirm(m.id());var s=new MatchService(new SQLiteConnection(temp.resolve("test.db"))).snapshot();assertEquals(2,s.reports().stream().filter(r->r.status()==ReportStatus.RESOLVED).count());assertEquals(1,s.matches().stream().filter(x->x.status()==MatchStatus.CONFIRMED).count());assertEquals(1,s.matches().stream().filter(x->x.status()==MatchStatus.REJECTED).count());assertNotNull(s.matches().stream().filter(x->x.id()==m.id()).findFirst().orElseThrow().decidedAt());assertThrows(IllegalStateException.class,()->matches.confirm(m.id()));}
    @Test void rollbackOnArtificialFailure() throws Exception {Match m=first();try(Connection c=db.open();Statement st=c.createStatement()){st.execute("CREATE TRIGGER fail_second BEFORE UPDATE OF status ON reports WHEN NEW.id="+m.foundId()+" AND NEW.status='RESOLVED' BEGIN SELECT RAISE(ABORT,'test failure'); END");}assertThrows(SQLException.class,()->matches.confirm(m.id()));var s=matches.snapshot();assertTrue(s.reports().stream().allMatch(r->r.status()==ReportStatus.OPEN));assertTrue(s.matches().stream().allMatch(x->x.status()==MatchStatus.PENDING&&x.decidedAt()==null));}
    @Test void archive() throws Exception {reports.archive(1);var s=matches.snapshot();assertEquals(2,s.matches().stream().filter(m->m.status()==MatchStatus.REJECTED).count());assertEquals(ReportStatus.ARCHIVED,s.reports().stream().filter(r->r.id()==1).findFirst().orElseThrow().status());assertThrows(IllegalStateException.class,()->reports.archive(1));}
    @Test void editRemovesOnlyPending() throws Exception {Match m=first();matches.reject(m.id());Report r=matches.snapshot().reports().stream().filter(x->x.id()==1).findFirst().orElseThrow();reports.save(new Report(r.id(),r.kind(),Species.DOG,r.size(),r.color(),r.district(),r.eventDate(),r.description(),r.contact(),r.status(),r.createdAt()));var s=matches.snapshot();assertEquals(1,s.matches().size());assertEquals(MatchStatus.REJECTED,s.matches().get(0).status());}
    @Test void editUpdatesScore() throws Exception {Report r=matches.snapshot().reports().stream().filter(x->x.id()==1).findFirst().orElseThrow();reports.save(new Report(r.id(),r.kind(),r.species(),Size.SMALL,r.color(),r.district(),r.eventDate(),r.description(),r.contact(),r.status(),r.createdAt()));assertTrue(matches.snapshot().matches().stream().allMatch(m->m.score()==85));}
    @Test void invalidInput() throws Exception {Report r=draft(ReportKind.LOST,0);assertThrows(IllegalArgumentException.class,()->reports.save(new Report(0,r.kind(),r.species(),r.size(),r.color(),r.district(),LocalDate.now().plusDays(1),r.description(),r.contact(),r.status(),null)));assertThrows(IllegalArgumentException.class,()->reports.save(new Report(0,r.kind(),r.species(),r.size(),r.color(),r.district(),r.eventDate(),"   ",r.contact(),r.status(),null)));}
}
