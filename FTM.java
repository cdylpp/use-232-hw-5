import java.sql.*;

public class FTM {
    public static void main(String[] args) throws SQLException {
        Connection conn = null;

        try {
            conn = DriverManager.getConnection("jdbc:postgresql://localhost:5432/ftm", "autograder", "");
            conn.setAutoCommit(false);

            execute(conn, "DROP TABLE IF EXISTS ftm_next_delta");
            execute(conn, "DROP TABLE IF EXISTS ftm_delta");
            execute(conn, "DROP TABLE IF EXISTS influence");

            execute(conn,
                    "CREATE TABLE influence ("
                            + "who text REFERENCES customer, "
                            + "whom text REFERENCES customer, "
                            + "PRIMARY KEY (who, whom)"
                            + ")");

            execute(conn,
                    "CREATE TABLE ftm_delta ("
                            + "who text REFERENCES customer, "
                            + "whom text REFERENCES customer, "
                            + "PRIMARY KEY (who, whom)"
                            + ")");

            execute(conn,
                    "CREATE TABLE ftm_next_delta ("
                            + "who text REFERENCES customer, "
                            + "whom text REFERENCES customer, "
                            + "PRIMARY KEY (who, whom)"
                            + ")");

            execute(conn,
                    "INSERT INTO influence (who, whom) "
                            + "SELECT DISTINCT src_dep.cname, tgt_dep.cname "
                            + "FROM transfer tr "
                            + "JOIN depositor src_dep ON src_dep.ano = tr.src "
                            + "JOIN depositor tgt_dep ON tgt_dep.ano = tr.tgt "
                            + "ON CONFLICT DO NOTHING");

            execute(conn, "INSERT INTO ftm_delta (who, whom) SELECT who, whom FROM influence");

            while (hasRows(conn, "ftm_delta")) {
                execute(conn, "TRUNCATE TABLE ftm_next_delta");

                execute(conn,
                        "INSERT INTO ftm_next_delta (who, whom) "
                                + "SELECT DISTINCT candidate.who, candidate.whom "
                                + "FROM ("
                                + "    SELECT d.who, i.whom "
                                + "    FROM ftm_delta d "
                                + "    JOIN influence i ON d.whom = i.who "
                                + "    UNION "
                                + "    SELECT i.who, d.whom "
                                + "    FROM influence i "
                                + "    JOIN ftm_delta d ON i.whom = d.who"
                                + ") candidate "
                                + "WHERE NOT EXISTS ("
                                + "    SELECT 1 "
                                + "    FROM influence old "
                                + "    WHERE old.who = candidate.who "
                                + "      AND old.whom = candidate.whom"
                                + ") "
                                + "ON CONFLICT DO NOTHING");

                execute(conn,
                        "INSERT INTO influence (who, whom) "
                                + "SELECT who, whom FROM ftm_next_delta "
                                + "ON CONFLICT DO NOTHING");

                execute(conn, "TRUNCATE TABLE ftm_delta");
                execute(conn, "INSERT INTO ftm_delta (who, whom) SELECT who, whom FROM ftm_next_delta");
            }

            execute(conn, "DROP TABLE IF EXISTS ftm_next_delta");
            execute(conn, "DROP TABLE IF EXISTS ftm_delta");

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback();
            }
            throw e;
        } finally {
            if (conn != null) {
                conn.close();
            }
        }
    }

    private static void execute(Connection conn, String sql) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
        }
    }

    private static boolean hasRows(Connection conn, String tableName) throws SQLException {
        try (Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT EXISTS (SELECT 1 FROM " + tableName + ")")) {
            rs.next();
            return rs.getBoolean(1);
        }
    }
}
