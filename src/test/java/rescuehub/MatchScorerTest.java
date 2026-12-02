package rescuehub;
import org.junit.jupiter.api.Test;
import rescuehub.model.*;
import rescuehub.service.MatchScorer;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;
class MatchScorerTest {
    private final MatchScorer scorer=new MatchScorer();
    private final LocalDate day=LocalDate.of(2025,11,10);
    private final Report lost=make(ReportKind.LOST,Species.CAT,Size.MEDIUM,Color.GRAY,District.A,0,ReportStatus.OPEN);
    private Report make(ReportKind k,Species sp,Size size,Color color,District d,int offset,ReportStatus status){return new Report(k==ReportKind.LOST?1:2,k,sp,size,color,d,day.plusDays(offset),"Учебное описание", "demo",status,null);}
    private Report found(Size size,Color color,District d,int offset){return make(ReportKind.FOUND,Species.CAT,size,color,d,offset,ReportStatus.OPEN);}
    @Test void identical(){assertEquals(100,scorer.score(lost,found(Size.MEDIUM,Color.GRAY,District.A,0)).orElseThrow().total());}
    @Test void example85(){var b=scorer.score(lost,found(Size.SMALL,Color.GRAY,District.A,3)).orElseThrow();assertEquals(new MatchScorer.Breakdown(35,30,20,0),b);assertEquals(85,b.total());}
    @Test void example50(){assertEquals(50,scorer.score(lost,found(Size.SMALL,Color.GRAY,District.B,3)).orElseThrow().total());}
    @Test void example20(){assertEquals(20,scorer.score(lost,found(Size.SMALL,Color.BLACK,District.B,3)).orElseThrow().total());}
    @Test void differentSpecies(){assertTrue(scorer.score(lost,make(ReportKind.FOUND,Species.DOG,Size.MEDIUM,Color.GRAY,District.A,3,ReportStatus.OPEN)).isEmpty());}
    @Test void tooEarly(){assertTrue(scorer.score(lost,found(Size.MEDIUM,Color.GRAY,District.A,-1)).isEmpty());}
    @Test void dateBoundary(){assertEquals(20,scorer.score(lost,found(Size.MEDIUM,Color.GRAY,District.A,7)).orElseThrow().date());assertEquals(0,scorer.score(lost,found(Size.MEDIUM,Color.GRAY,District.A,8)).orElseThrow().date());}
    @Test void notOpen(){assertTrue(scorer.score(lost,make(ReportKind.FOUND,Species.CAT,Size.MEDIUM,Color.GRAY,District.A,3,ReportStatus.ARCHIVED)).isEmpty());}
    @Test void sameKind(){assertTrue(scorer.score(lost,lost).isEmpty());}
}
