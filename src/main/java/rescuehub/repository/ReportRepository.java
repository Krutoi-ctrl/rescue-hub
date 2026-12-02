package rescuehub.repository;
import rescuehub.model.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;
public final class ReportRepository {
    private Report map(ResultSet r) throws SQLException {
        return new Report(r.getInt("id"),ReportKind.valueOf(r.getString("kind")),Species.valueOf(r.getString("species")),Size.valueOf(r.getString("size")),rescuehub.model.Color.valueOf(r.getString("color")),District.valueOf(r.getString("district")),LocalDate.parse(r.getString("event_date")),r.getString("description"),r.getString("contact"),ReportStatus.valueOf(r.getString("status")),r.getString("created_at"));
    }
    public List<Report> all(Connection c) throws SQLException {
        List<Report> list=new ArrayList<>();
        try(PreparedStatement p=c.prepareStatement("SELECT * FROM reports ORDER BY event_date DESC,id ASC"); ResultSet r=p.executeQuery()) { while(r.next()) list.add(map(r)); }
        return list;
    }
    public Report get(Connection c,int id) throws SQLException {
        try(PreparedStatement p=c.prepareStatement("SELECT * FROM reports WHERE id=?")) { p.setInt(1,id); try(ResultSet r=p.executeQuery()) { if(r.next()) return map(r); } }
        throw new IllegalArgumentException("Объявление не найдено: #"+id);
    }
    private void bind(PreparedStatement p,Report r) throws SQLException {
        p.setString(1,r.kind().name()); p.setString(2,r.species().name()); p.setString(3,r.size().name()); p.setString(4,r.color().name()); p.setString(5,r.district().name()); p.setString(6,r.eventDate().toString()); p.setString(7,r.description()); p.setString(8,r.contact());
    }
    public void insert(Connection c,Report r) throws SQLException {
        try(PreparedStatement p=c.prepareStatement("INSERT INTO reports(kind,species,size,color,district,event_date,description,contact) VALUES(?,?,?,?,?,?,?,?)")) { bind(p,r); p.executeUpdate(); }
    }
    public void update(Connection c,Report r) throws SQLException {
        try(PreparedStatement p=c.prepareStatement("UPDATE reports SET kind=?,species=?,size=?,color=?,district=?,event_date=?,description=?,contact=? WHERE id=? AND status='OPEN'")) { bind(p,r); p.setInt(9,r.id()); if(p.executeUpdate()!=1) throw new IllegalStateException("Объявление уже закрыто"); }
    }
    public void setStatus(Connection c,int id,ReportStatus status) throws SQLException {
        try(PreparedStatement p=c.prepareStatement("UPDATE reports SET status=? WHERE id=? AND status='OPEN'")) { p.setString(1,status.name()); p.setInt(2,id); if(p.executeUpdate()!=1) throw new IllegalStateException("Объявление уже закрыто"); }
    }
}
