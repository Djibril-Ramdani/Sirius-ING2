package fr.echoprint;

import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

    private final JdbcTemplate jdbc;

    public HelloController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** Front -> back -> BDD : renvoie les machines stockées dans PostgreSQL. */
    @GetMapping("/api/machines")
    public List<Map<String, Object>> machines() {
        return jdbc.queryForList(
            "SELECT nom, type, site, puissance_w, critique FROM machine ORDER BY id");
    }

    /** Vérifie que le back tourne, sans dépendre de la BDD. */
    @GetMapping("/api/health")
    public Map<String, String> health() {
        return Map.of("status", "UP");
    }
}
