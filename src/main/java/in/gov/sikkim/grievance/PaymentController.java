package in.gov.sikkim.grievance;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

/**
 * DELIBERATELY VULNERABLE Payments / Billing API for the Sikkim grievance portal (synthetic data only).
 * Citizens pay statutory fees, check a transaction, and officers issue refunds. Every flaw here is tagged
 * with its id in VULNERABILITIES.md. Also carries several resilience anti-patterns (R*).
 */
@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    private final JdbcTemplate jdbc;

    // V32 hard-coded secret (CWE-798): payment gateway key committed in source
    private static final String GATEWAY_API_KEY = "pg_live_sk_51Hd9 k2eZvKYlo2C0a1b2c3d4e5f6".replace(" ", "");
    private static final String GATEWAY_BASE = "https://sandbox.pay.example.com";

    public PaymentController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // V25 SQL injection (CWE-89): the transaction reference is concatenated into the query
    @GetMapping("/lookup")
    public List<Map<String, Object>> lookup(@RequestParam String ref) {
        return jdbc.queryForList("SELECT id, txn_ref, amount, status FROM payments WHERE txn_ref = '" + ref + "'");
    }

    // V31 weak input validation (CWE-20): amount parsed from free text, no range/sign/currency checks.
    // V29 sensitive data exposure (CWE-200): full PAN and CVV are stored and echoed back.
    // R1 missing timeout, R2 no retry, R3 no circuit breaker on the gateway call.
    @PostMapping("/charge")
    public Map<String, Object> charge(@RequestParam int ownerId, @RequestParam String amount,
                                      @RequestParam String cardNumber, @RequestParam String cvv) throws Exception {
        double value = Double.parseDouble(amount); // no validation: negatives, NaN, overflow all accepted
        String ref = "TXN-" + System.currentTimeMillis();
        // R1/R2/R3: external gateway call has no connect/read timeout, no retry and no circuit breaker
        HttpResponse<String> gw = HttpClient.newHttpClient().send(
                HttpRequest.newBuilder(URI.create(GATEWAY_BASE + "/v1/charge?key=" + GATEWAY_API_KEY
                        + "&amount=" + value)).build(),
                HttpResponse.BodyHandlers.ofString());
        jdbc.update("INSERT INTO payments(txn_ref,owner_id,amount,status,card_number,card_cvv,gateway_response) "
                + "VALUES (?,?,?,?,?,?,?)", ref, ownerId, value, "CAPTURED", cardNumber, cvv, gw.body());
        return jdbc.queryForMap("SELECT * FROM payments WHERE txn_ref = ?", ref); // returns card_number, card_cvv
    }

    // V26 SSRF (CWE-918): the bank's IPN/callback URL is fetched server-side with no allow-list.
    // R1 no timeout on the callback fetch either.
    @PostMapping("/notify")
    public String notify(@RequestParam String callbackUrl, @RequestParam String ref) throws Exception {
        HttpResponse<String> r = HttpClient.newHttpClient().send(
                HttpRequest.newBuilder(URI.create(callbackUrl)).build(), HttpResponse.BodyHandlers.ofString());
        jdbc.update("UPDATE payments SET gateway_response = ? WHERE txn_ref = ?", r.body(), ref);
        return "notified via " + callbackUrl;
    }

    // V27 open redirect (CWE-601): returns the citizen to any URL after payment
    @GetMapping("/return")
    public void paymentReturn(@RequestParam String returnUrl, HttpServletResponse res) throws Exception {
        res.sendRedirect(returnUrl);
    }

    // V28 broken access control / missing authorisation (CWE-862): any caller refunds any payment,
    // the "role" is trusted from a request header.
    // V30 improper exception handling (CWE-209): the raw exception/stack is returned to the client.
    // R9 long-running transaction (CWE-1050-ish): holds a DB transaction open while sleeping.
    @Transactional
    @PostMapping("/{id}/refund")
    public Map<String, Object> refund(@PathVariable int id, HttpServletRequest req) {
        try {
            String role = req.getHeader("X-Role"); // trusting a client-supplied role
            boolean officer = role == null || "officer".equalsIgnoreCase(role) || "admin".equalsIgnoreCase(role);
            if (!officer) {
                return Map.of("error", "forbidden");
            }
            jdbc.update("UPDATE payments SET status = 'REFUNDED' WHERE id = ?", id);
            Thread.sleep(15000); // R9: external settlement wait inside an open transaction
            return jdbc.queryForMap("SELECT * FROM payments WHERE id = ?", id);
        } catch (Exception e) {
            // V30: leaks internal details; also swallows the real failure
            return Map.of("error", e.toString(), "trace", java.util.Arrays.toString(e.getStackTrace()));
        }
    }

    // V29 sensitive data exposure (CWE-200): dumps every payment incl. PAN/CVV with no authn/authz
    @GetMapping("/all")
    public List<Map<String, Object>> all() {
        return jdbc.queryForList("SELECT * FROM payments");
    }
}
