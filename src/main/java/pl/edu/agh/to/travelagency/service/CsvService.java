package pl.edu.agh.to.travelagency.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;

@Service
public class CsvService {
    private final JdbcTemplate jdbc;

    public CsvService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void exportAll(String dir) throws IOException {
        Files.createDirectories(Path.of(dir));
        for (String t : tables()) {
            jdbc.execute("CALL CSVWRITE('" + dir + "/" + t + ".csv', 'SELECT * FROM " + t + "')");
        }
    }

    public void importAll(String dir) {
        jdbc.execute("SET REFERENTIAL_INTEGRITY FALSE");
        for (String t : tables()) {
            Path file = Path.of(dir, t + ".csv");
            if (Files.exists(file)) {
                jdbc.execute("DELETE FROM " + t);
                jdbc.execute("INSERT INTO " + t + " SELECT * FROM CSVREAD('" + file + "')");
            }
        }
        jdbc.execute("SET REFERENTIAL_INTEGRITY TRUE");
    }

    private List<String> tables() {
        return jdbc.queryForList("SELECT TABLE_NAME FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA = 'PUBLIC' AND TABLE_NAME NOT LIKE 'HT%'", String.class);
    }
}