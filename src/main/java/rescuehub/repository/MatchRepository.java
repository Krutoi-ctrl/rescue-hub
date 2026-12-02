package rescuehub.repository;
import rescuehub.model.*;
import java.sql.*;
import java.util.*;
public final class MatchRepository {
    private Match map(ResultSet r) throws SQLException { return new Match(r.getInt("id"),r.getInt("lost_id"),r.getInt("found_id"),r.getInt("score"),MatchStatus.valueOf(r.getString("status")),r.getString("created_at"),r.getString("decided_at")); }
    public List<Match> all(Connection c) throws SQLException {
        List<Match> out=new ArrayList<>();
        try(PreparedStatement p=c.prepareStatement("SELECT * FROM matches ORDER BY score DESC,found_id ASC,lost_id ASC"); ResultSet r=p.executeQuery()) { while(r.next()) out.add(map(r)); } return out;
    }
    public Match get(Connection c,int id) throws SQLException {
        try(PreparedStatement p=c.prepareStatement("SELECT * FROM matches WHERE id=?")) { p.setInt(1,id); try(ResultSet r=p.executeQuery()) { if(r.next()) return map(r); } } throw new IllegalArgumentException("Совпадение не найдено");
    }
    public void upsert(Connection c,int lost,int found,int score) throws SQLException {
        try(PreparedStatement p=c.prepareStatement("INSERT INTO matches(lost_id,found_id,score) VALUES(?,?,?) ON CONFLICT(lost_id,found_id) DO UPDATE SET score=excluded.score WHERE matches.status='PENDING'")) { p.setInt(1,lost);p.setInt(2,found);p.setInt(3,score);p.executeUpdate(); }
    }
    public void updateScore(Connection c,int id,int score) throws SQLException { try(PreparedStatement p=c.prepareStatement("UPDATE matches SET score=? WHERE id=? AND status='PENDING'")) { p.setInt(1,score);p.setInt(2,id);p.executeUpdate(); } }
    public void deletePending(Connection c,int id) throws SQLException { try(PreparedStatement p=c.prepareStatement("DELETE FROM matches WHERE id=? AND status='PENDING'")) { p.setInt(1,id);p.executeUpdate(); } }
    public void decide(Connection c,int id,MatchStatus status,int score) throws SQLException {
        try(PreparedStatement p=c.prepareStatement("UPDATE matches SET status=?,score=?,decided_at=CURRENT_TIMESTAMP WHERE id=? AND status='PENDING'")) { p.setString(1,status.name());p.setInt(2,score);p.setInt(3,id); if(p.executeUpdate()!=1) throw new IllegalStateException("Решение уже принято"); }
    }
    public void rejectRelated(Connection c,int reportId) throws SQLException {
        try(PreparedStatement p=c.prepareStatement("UPDATE matches SET status='REJECTED',decided_at=CURRENT_TIMESTAMP WHERE status='PENDING' AND (lost_id=? OR found_id=?)")) { p.setInt(1,reportId);p.setInt(2,reportId);p.executeUpdate(); }
    }
}
