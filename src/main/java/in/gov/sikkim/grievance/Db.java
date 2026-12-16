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
        // New business tables for the Payments and Documents APIs (synthetic data only).
        jdbc.execute("CREATE TABLE payments (id INT AUTO_INCREMENT PRIMARY KEY, txn_ref VARCHAR(64), owner_id INT, amount DECIMAL(10,2), status VARCHAR(20), card_number VARCHAR(25), card_cvv VARCHAR(4), gateway_response VARCHAR(2000))");
        jdbc.execute("CREATE TABLE documents (id INT AUTO_INCREMENT PRIMARY KEY, owner_id INT, title VARCHAR(200), filename VARCHAR(400), content_type VARCHAR(120), notes VARCHAR(2000))");
        jdbc.update("INSERT INTO payments(txn_ref,owner_id,amount,status,card_number,card_cvv,gateway_response) VALUES ('TXN-TEST-1001',2,1500.00,'CAPTURED','4111111111111111','123','{\"ok\":true}')");
        jdbc.update("INSERT INTO payments(txn_ref,owner_id,amount,status,card_number,card_cvv,gateway_response) VALUES ('TXN-TEST-1002',3,250.50,'PENDING','5555555555554444','456','{\"ok\":false}')");
        jdbc.update("INSERT INTO documents(owner_id,title,filename,content_type,notes) VALUES (2,'Water bill March','water-bill.pdf','application/pdf','Synthetic document for citizen1')");
        jdbc.update("INSERT INTO users VALUES (1,'admin',?, 'admin','TEST-0000-0001','9000000001')", Crypto.md5("admin123"));
        jdbc.update("INSERT INTO users VALUES (2,'citizen1',?, 'citizen','TEST-0000-0002','9000000002')", Crypto.md5("citizen1"));
        jdbc.update("INSERT INTO users VALUES (3,'citizen2',?, 'citizen','TEST-0000-0003','9000000003')", Crypto.md5("citizen2"));
        jdbc.update("INSERT INTO grievances(owner_id,title,body) VALUES (2,'Street light not working','Synthetic grievance of citizen1')");
        jdbc.update("INSERT INTO grievances(owner_id,title,body) VALUES (3,'Water supply irregular','Synthetic grievance of citizen2')");
    }
}
