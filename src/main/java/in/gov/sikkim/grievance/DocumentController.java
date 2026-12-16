package in.gov.sikkim.grievance;

import com.thoughtworks.xstream.XStream;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * DELIBERATELY VULNERABLE Documents / Reports API for the Sikkim grievance portal (synthetic data only).
 * Citizens attach supporting documents, officers generate and export reports. Every flaw here is tagged
 * with its id in VULNERABILITIES.md. Also carries several resilience anti-patterns (R*).
 */
@RestController
@RequestMapping("/api/documents")
public class DocumentController {
    private final JdbcTemplate jdbc;
    private final ResilienceService resilience;

    public DocumentController(JdbcTemplate jdbc, ResilienceService resilience) {
        this.jdbc = jdbc;
        this.resilience = resilience;
    }

    // V38 insecure file upload (CWE-434): any type, original name, written into a web-served folder.
    // R5 memory leak: every upload is also cached forever in a static map.
    @PostMapping("/upload")
    public String upload(@RequestParam int ownerId, @RequestParam("file") MultipartFile file) throws Exception {
        File dir = new File("src/main/resources/static/docs");
        dir.mkdirs();
        String name = file.getOriginalFilename();
        file.transferTo(new File(dir, name));
        resilience.cacheForever(name, file.getBytes()); // R5: unbounded static cache
        jdbc.update("INSERT INTO documents(owner_id,title,filename,content_type,notes) VALUES (?,?,?,?,'')",
                ownerId, name, name, file.getContentType());
        return "uploaded to /docs/" + name;
    }

    // V33 path traversal / directory traversal (CWE-22): filename joined to the docs folder unchecked.
    // R6 resource exhaustion: reads the whole file into memory with no size cap.
    @GetMapping("/download")
    public byte[] download(@RequestParam String filename) throws Exception {
        return Files.readAllBytes(Path.of("src/main/resources/static/docs/" + filename));
    }

    // V34 command injection (CWE-78): the filename goes straight to a shell to "convert" the document.
    @GetMapping("/convert")
    public String convert(@RequestParam String filename, @RequestParam(defaultValue = "pdf") String format)
            throws Exception {
        Process p = Runtime.getRuntime().exec(new String[] {"sh", "-c",
                "libreoffice --headless --convert-to " + format + " src/main/resources/static/docs/" + filename});
        return new String(p.getInputStream().readAllBytes());
    }

    // V35 insecure deserialisation (CWE-502): XStream reads an arbitrary object graph from the request body.
    @PostMapping(value = "/template/import", consumes = "application/xml")
    public String importTemplate(@RequestBody String xml) {
        XStream xs = new XStream(); // no type allow-list configured on purpose
        Object o = xs.fromXML(xml);
        return "imported template " + o;
    }

    // V36 reflected XSS (CWE-79): the watermark text is echoed back into HTML without encoding.
    @GetMapping(value = "/preview", produces = "text/html")
    public String preview(@RequestParam String title, @RequestParam(defaultValue = "DRAFT") String watermark) {
        return "<html><body><h1>Preview: " + title + "</h1><div class='wm'>" + watermark + "</div></body></html>";
    }

    // V37 stored XSS (CWE-79): document titles/notes are stored and rendered as raw HTML.
    @PostMapping("/{id}/notes")
    public String addNotes(@PathVariable int id, @RequestParam String notes) {
        jdbc.update("UPDATE documents SET notes = ? WHERE id = ?", notes, id);
        return "saved";
    }

    @GetMapping(value = "/{id}/view", produces = "text/html")
    public String view(@PathVariable int id) {
        Map<String, Object> d = jdbc.queryForMap("SELECT title, notes FROM documents WHERE id = ?", id);
        return "<html><body><h1>" + d.get("TITLE") + "</h1><p>" + d.get("NOTES") + "</p></body></html>";
    }

    // V39 information disclosure (CWE-200): dumps server config, env vars and secrets to any caller.
    @GetMapping("/debug/config")
    public Map<String, Object> debugConfig() {
        return Map.of(
                "env", System.getenv(),
                "properties", System.getProperties(),
                "gatewayKeyLoaded", true,
                "jwtSecret", Secrets.JWT_SECRET,
                "awsAccessKey", Secrets.AWS_ACCESS_KEY_ID);
    }

    @GetMapping("/all")
    public List<Map<String, Object>> all() {
        return jdbc.queryForList("SELECT * FROM documents");
    }
}
