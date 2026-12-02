package rescuehub.repository;
import java.sql.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.io.*;
public final class SQLiteConnection {
    private final Path file;
    public SQLiteConnection(Path file) { this.file = file; }
    public Connection open() throws SQLException {
        Connection c = DriverManager.getConnection("jdbc:sqlite:" + file.toAbsolutePath());
        try (Statement s = c.createStatement()) {
            s.execute("PRAGMA foreign_keys = ON"); s.execute("PRAGMA busy_timeout = 5000");
            return c;
        } catch(SQLException e) { c.close(); throw e; }
    }
    public void initialize(boolean seed) throws Exception {
        Files.createDirectories(file.toAbsolutePath().getParent());
        try (Connection c = open()) {
            c.setAutoCommit(false);
            try {
                script(c, "/schema.sql");
                try (Statement s=c.createStatement(); ResultSet r=s.executeQuery("SELECT COUNT(*) FROM reports")) {
                    if (seed && r.next() && r.getInt(1)==0) { script(c,"/seed.sql"); }
                }
                c.commit();
            } catch(Exception e) { c.rollback(); throw e; }
        }
    }
    private void script(Connection c,String path) throws Exception {
        try(InputStream in=SQLiteConnection.class.getResourceAsStream(path)) {
            if(in==null) throw new IOException("Не найден ресурс " + path);
            String sql=new String(in.readAllBytes(),StandardCharsets.UTF_8);
            try(Statement s=c.createStatement()) { for(String q:sql.split(";")) if(!q.isBlank()) s.execute(q); }
        }
    }
}
