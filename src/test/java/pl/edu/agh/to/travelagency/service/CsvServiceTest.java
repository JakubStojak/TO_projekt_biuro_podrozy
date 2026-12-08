package pl.edu.agh.to.travelagency.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.JdbcTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

@JdbcTest
@Import(CsvService.class)
class CsvServiceTest {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private CsvService csvService;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        jdbcTemplate.execute("DROP TABLE IF EXISTS CSV_SERVICE_TEST");

        jdbcTemplate.execute("""
                CREATE TABLE CSV_SERVICE_TEST (
                ID INTEGER PRIMARY KEY,
                NAME VARCHAR(100))
                """);
    }

    @Test
    void exportsTablesToCsv() throws IOException {
        jdbcTemplate.update("INSERT INTO CSV_SERVICE_TEST VALUES (?, ?)",
                1, "Jan Kowalski");

        csvService.exportAll(tempDir.toString());

        Path csvFile = tempDir.resolve("CSV_SERVICE_TEST.csv");

        assertTrue(Files.exists(csvFile));

        String content = Files.readString(csvFile);

        assertTrue(content.contains("ID"));
        assertTrue(content.contains("NAME"));
        assertTrue(content.contains("Jan Kowalski"));
    }

    @Test
    void importsDataFromCsv() throws IOException {
        Path csvFile = tempDir.resolve("CSV_SERVICE_TEST.csv");

        Files.writeString(csvFile, """
                ID,NAME
                1,Jan Kowalski
                2,Anna Nowak
                """);

        csvService.importAll(tempDir.toString());

        assertEquals(2, jdbcTemplate.queryForObject(
                        "SELECT COUNT(*) FROM CSV_SERVICE_TEST",
                        Integer.class
                )
        );

        assertEquals("Jan Kowalski", jdbcTemplate.queryForObject(
                        "SELECT NAME FROM CSV_SERVICE_TEST WHERE ID = 1",
                        String.class
                )
        );

        assertEquals("Anna Nowak", jdbcTemplate.queryForObject(
                        "SELECT NAME FROM CSV_SERVICE_TEST WHERE ID = 2",
                        String.class
                )
        );
    }

    @Test
    void replacesExistingDataDuringImport() throws IOException {
        jdbcTemplate.update(
                "INSERT INTO CSV_SERVICE_TEST VALUES (?, ?)",
                1, "Old data"
        );

        Path csvFile = tempDir.resolve("CSV_SERVICE_TEST.csv");

        Files.writeString(csvFile, """
                ID,NAME
                2,New data
                """);

        csvService.importAll(tempDir.toString());

        assertEquals(1, jdbcTemplate.queryForObject(
                        "SELECT COUNT(*) FROM CSV_SERVICE_TEST",
                        Integer.class
                )
        );

        assertEquals("New data", jdbcTemplate.queryForObject(
                        "SELECT NAME FROM CSV_SERVICE_TEST WHERE ID = 2",
                        String.class
                )
        );

        assertEquals(0, jdbcTemplate.queryForObject(
                        "SELECT COUNT(*) FROM CSV_SERVICE_TEST WHERE ID = 1",
                        Integer.class
                )
        );
    }

    @Test
    void keepsExistingDataWhenCsvFileDoesNotExist() {
        jdbcTemplate.update(
                "INSERT INTO CSV_SERVICE_TEST VALUES (?, ?)",
                1, "Jan Kowalski"
        );

        csvService.importAll(tempDir.toString());

        assertEquals(1,jdbcTemplate.queryForObject(
                        "SELECT COUNT(*) FROM CSV_SERVICE_TEST",
                        Integer.class
                )
        );
    }

    @Test
    void exportsEmptyTable() throws IOException {
        csvService.exportAll(tempDir.toString());

        Path csvFile = tempDir.resolve("CSV_SERVICE_TEST.csv");

        assertTrue(Files.exists(csvFile));

        String content = Files.readString(csvFile);

        assertTrue(content.contains("ID"));
        assertTrue(content.contains("NAME"));
    }
}