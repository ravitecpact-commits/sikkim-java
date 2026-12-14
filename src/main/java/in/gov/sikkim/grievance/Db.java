package in.gov.sikkim.grievance;

import jakarta.annotation.PostConstruct;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/** Synthetic seed data: no real person, number or address. */
@Component
public class Db {
    private final JdbcTemplate jdbc;

    public Db(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @PostConstruct
    void seed() {
        jdbc.execute("CREATE TABLE users (id INT PRIMARY KEY, username VARCHAR(50), password_md5 VARCHAR(64), role VARCHAR(20), id_number VARCHAR(20), phone VARCHAR(20))");
        jdbc.execute("CREATE TABLE grievances (id INT AUTO_INCREMENT PRIMARY KEY, owner_id INT, title VARCHAR(200), body VARCHAR(2000))");
        jdbc.execute("CREATE TABLE comments (id INT AUTO_INCREMENT PRIMARY KEY, grievance_id INT, text VARCHAR(2000))");
        jdbc.update("INSERT INTO users VALUES (1,'admin',?, 'admin','TEST-0000-0001','9000000001')", Crypto.md5("admin123"));
        jdbc.update("INSERT INTO users VALUES (2,'citizen1',?, 'citizen','TEST-0000-0002','9000000002')", Crypto.md5("citizen1"));
        jdbc.update("INSERT INTO users VALUES (3,'citizen2',?, 'citizen','TEST-0000-0003','9000000003')", Crypto.md5("citizen2"));
        jdbc.update("INSERT INTO grievances(owner_id,title,body) VALUES (2,'Street light not working','Synthetic grievance of citizen1')");
        jdbc.update("INSERT INTO grievances(owner_id,title,body) VALUES (3,'Water supply irregular','Synthetic grievance of citizen2')");
    }
}
