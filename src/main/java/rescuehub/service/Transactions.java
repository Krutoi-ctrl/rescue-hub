package rescuehub.service;
import rescuehub.repository.SQLiteConnection;
import java.sql.Connection;
final class Transactions {
    @FunctionalInterface interface Work<T> { T run(Connection c) throws Exception; }
    static <T> T run(SQLiteConnection db,Work<T> work) throws Exception {
        try(Connection c=db.open()) { c.setAutoCommit(false); try { T result=work.run(c); c.commit(); return result; } catch(Exception e) { try { c.rollback(); } catch(Exception rollback) { e.addSuppressed(rollback); } throw e; } }
    }
}
