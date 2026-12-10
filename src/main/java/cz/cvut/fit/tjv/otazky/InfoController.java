package cz.cvut.fit.tjv.otazky;

import java.sql.Connection;
import java.sql.SQLException;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Kde právě jsem: prostředí a databáze. Slouží i jako healthcheck na Railway. */
@RestController
public class InfoController {

    public record Info(String env, String database) {}

    private final String env;
    private final DataSource dataSource;

    public InfoController(@Value("${app.env}") String env, DataSource dataSource) {
        this.env = env;
        this.dataSource = dataSource;
    }

    @GetMapping("/api/info")
    public Info info() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            return new Info(env, connection.getMetaData().getDatabaseProductName());
        }
    }
}
