package com.transit.map;

import java.nio.file.Path;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Statistiques des lignes lues une fois dans la base au lancement. */
public final class CityReport {
    private CityReport() {}

    record LineCount(int line, int count) {}

    private static final String STOPS = """
            SELECT b.line, COUNT(*) AS total
            FROM bus_line_nodes b JOIN nodes n ON b.node = n.id
            WHERE n.type = 'INTERSECTION'
            GROUP BY b.line
            ORDER BY total DESC, b.line
            """;

    private static final String LONGEST = """
            SELECT line, COUNT(*) AS total FROM bus_line_nodes
            GROUP BY line ORDER BY total DESC, line LIMIT 1
            """;

    static List<LineCount> stops(Connection connection) throws SQLException {
        return counts(connection, STOPS);
    }

    static List<LineCount> longest(Connection connection) throws SQLException {
        return counts(connection, LONGEST);
    }

    private static List<LineCount> counts(Connection connection, String sql) throws SQLException {
        List<LineCount> results = new ArrayList<>();
        try (PreparedStatement query = connection.prepareStatement(sql);
             ResultSet rows = query.executeQuery()) {
            while (rows.next()) {
                results.add(new LineCount(rows.getInt("line"), rows.getInt("total")));
            }
        }
        return results;
    }

    public static void print(Path file) {
        try (Connection connection = DriverManager.getConnection("jdbc:sqlite:" + file)) {
            for (LineCount row : stops(connection)) {
                System.out.printf("[SQL] Ligne %d, %d arrêts%n", row.line(), row.count());
            }
            for (LineCount row : longest(connection)) {
                System.out.printf("[SQL] Plus longue ligne %d, %d nœuds%n", row.line(), row.count());
            }
        } catch (SQLException e) {
            System.err.println("Statistiques des lignes indisponibles — " + e.getMessage());
        }
    }
}
