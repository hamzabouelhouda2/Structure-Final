package com.transit.map;

import com.transit.model.TestMaps;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CityReportTest {
    @Test
    void roadPointCountsForLengthButNotForStops(@TempDir Path dir) throws SQLException {
        try (var connection = DriverManager.getConnection("jdbc:sqlite:" + dir.resolve("cross.db"))) {
            MapStore.save(connection, TestMaps.cross(), "cross");
            assertEquals(List.of(new CityReport.LineCount(7, 4), new CityReport.LineCount(5, 3)),
                    CityReport.stops(connection));
            // Même longueur pour les deux lignes. Le plus petit numéro gagne l'égalité.
            assertEquals(List.of(new CityReport.LineCount(5, 4)), CityReport.longest(connection));
        }
    }
}
