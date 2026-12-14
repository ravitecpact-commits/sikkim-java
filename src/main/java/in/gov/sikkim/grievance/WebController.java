package in.gov.sikkim.grievance;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.ObjectInputStream;
import java.io.StringReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import javax.xml.parsers.DocumentBuilderFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.xml.sax.InputSource;

/** The deliberately vulnerable endpoints. Each is tagged with its id in VULNERABILITIES.md. */
@RestController
public class WebController {
    private final JdbcTemplate jdbc;

    public WebController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // V1 SQL injection (CWE-89): the search term is concatenated into the query
    @GetMapping("/search")
    public List<Map<String, Object>> search(@RequestParam String q) {
        return jdbc.queryForList("SELECT id, title FROM grievances WHERE title LIKE '%" + q + "%'");
    }

    // V2 reflected XSS (CWE-79): the name is echoed into HTML without encoding
    @GetMapping(value = "/hello", produces = "text/html")
    public String hello(@RequestParam(defaultValue = "citizen") String name) {
        return "<html><body><h1>Welcome, " + name + "</h1></body></html>";
    }

    // V3 stored XSS (CWE-79): comments are stored and rendered as raw HTML
    @PostMapping("/grievances/{id}/comments")
    public String addComment(@PathVariable int id, @RequestParam String text) {
        jdbc.update("INSERT INTO comments(grievance_id, text) VALUES (?, ?)", id, text);
        return "saved";
    }

    @GetMapping(value = "/grievances/{id}/comments", produces = "text/html")
    public String comments(@PathVariable int id) {
        StringBuilder html = new StringBuilder("<html><body><ul>");
        for (Map<String, Object> c : jdbc.queryForList("SELECT text FROM comments WHERE grievance_id = ?", id)) {
            html.append("<li>").append(c.get("TEXT")).append("</li>");
        }
        return html.append("</ul></body></html>").toString();
    }

    // V4 SSRF (CWE-918): fetches any URL the caller names, including internal addresses
    @GetMapping("/fetch")
    public String fetch(@RequestParam String url) throws Exception {
        HttpResponse<String> r = HttpClient.newHttpClient()
                .send(HttpRequest.newBuilder(URI.create(url)).build(), HttpResponse.BodyHandlers.ofString());
        return r.body();
    }

    // V5 IDOR (CWE-639): any signed-in user reads any grievance by id
    @GetMapping("/api/grievances/{id}")
    public Map<String, Object> grievance(@PathVariable int id) {
        return jdbc.queryForMap("SELECT * FROM grievances WHERE id = ?", id);
    }

    // V21 missing authorisation (CWE-862): anyone can delete a grievance
    @DeleteMapping("/api/grievances/{id}")
    public String delete(@PathVariable int id) {
        jdbc.update("DELETE FROM grievances WHERE id = ?", id);
        return "deleted";
    }

    // V6 command injection (CWE-78): the host goes to a shell
    @GetMapping("/ping")
    public String ping(@RequestParam String host) throws Exception {
        Process p = Runtime.getRuntime().exec(new String[] {"sh", "-c", "ping -c 1 " + host});
        return new String(p.getInputStream().readAllBytes());
    }

    // V7 path traversal (CWE-22): the file name is joined to the upload folder unchecked
    @GetMapping("/download")
    public byte[] download(@RequestParam String file) throws Exception {
        return Files.readAllBytes(Path.of("uploads/" + file));
    }

    // V18 unrestricted file upload (CWE-434): any type, original name, into a served folder
    @PostMapping("/upload")
    public String upload(@RequestParam("file") MultipartFile file) throws Exception {
        File dir = new File("src/main/resources/static/uploads");
        dir.mkdirs();
        file.transferTo(new File(dir, file.getOriginalFilename()));
        return "uploaded to /uploads/" + file.getOriginalFilename();
    }

    // V8 insecure deserialisation (CWE-502): base64 Java objects from the request body
    @PostMapping("/import")
    public String importProfile(@RequestBody String b64) throws Exception {
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(Base64.getDecoder().decode(b64)))) {
            return "imported " + in.readObject();
        }
    }

    // V9 XXE (CWE-611): external entities are resolved
    @PostMapping(value = "/xml", consumes = "application/xml")
    public String xml(@RequestBody String body) throws Exception {
        DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
        return f.newDocumentBuilder().parse(new InputSource(new StringReader(body))).getDocumentElement().getTextContent();
    }

    // V24 stored XSS, second sink (CWE-79): grievance titles rendered as raw HTML
    @PostMapping("/grievances")
    public String fileGrievance(@RequestParam int ownerId, @RequestParam String title) {
        jdbc.update("INSERT INTO grievances(owner_id, title, body) VALUES (?, ?, '')", ownerId, title);
        return "filed";
    }

    @GetMapping(value = "/grievances", produces = "text/html")
    public String listGrievances() {
        StringBuilder html = new StringBuilder("<html><body><h2>Grievances</h2><ol>");
        for (Map<String, Object> g : jdbc.queryForList("SELECT title FROM grievances")) {
            html.append("<li>").append(g.get("TITLE")).append("</li>");
        }
        return html.append("</ol></body></html>").toString();
    }

    // V19 open redirect (CWE-601)
    @GetMapping("/redirect")
    public void redirect(@RequestParam String next, HttpServletResponse res) throws Exception {
        res.sendRedirect(next);
    }

    // V12 sensitive data exposure (CWE-200): password hashes and ID numbers in a public API
    @GetMapping("/api/users")
    public List<Map<String, Object>> users() {
        return jdbc.queryForList("SELECT * FROM users");
    }

    // V13 broken authentication (CWE-307): no lockout or rate limit, MD5 compare, predictable token
    @PostMapping("/login")
    public Map<String, String> login(@RequestParam String username, @RequestParam String password) {
        Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM users WHERE username = ? AND password_md5 = ?", Integer.class,
                username, Crypto.md5(password));
        return n != null && n > 0 ? Map.of("token", Crypto.sessionToken()) : Map.of("error", "invalid");
    }

    // V20 authentication bypass (CWE-287): a debug token skips the check
    // V14 broken access control (CWE-284): the role comes from a request header
    @GetMapping("/admin/users")
    public ResponseEntity<Object> admin(HttpServletRequest req) {
        String token = req.getHeader("X-Auth-Token");
        boolean admin = "debug".equals(token) || "admin".equals(req.getHeader("X-Role"));
        return admin ? ResponseEntity.ok(users()) : ResponseEntity.status(403).body("forbidden");
    }
}
