# sikkim-java: planted vulnerabilities (answer key)

This is a DELIBERATELY VULNERABLE application for measuring CyberShield Sikkim's scanners. All data is
synthetic and every secret is fake. Never deploy it where people or the internet can reach it.

Expected detectors: sast (CodeQL, Semgrep, SonarQube), dast (OWASP ZAP), sca (Dependency-Check, Trivy),
secrets (Gitleaks, GitHub secret scanning), manual or ai (logic flaws that scanners usually miss).

| ID | Vulnerability | CWE | OWASP Top 10 2021 | Where | Expected detectors |
| --- | --- | --- | --- | --- | --- |
| V1 | SQL injection | CWE-89 | A03 Injection | src/main/java/in/gov/sikkim/grievance/WebController.java:34 | sast,dast |
| V2 | Reflected cross-site scripting | CWE-79 | A03 Injection | src/main/java/in/gov/sikkim/grievance/WebController.java:40 | sast,dast |
| V3 | Stored cross-site scripting | CWE-79 | A03 Injection | src/main/java/in/gov/sikkim/grievance/WebController.java:46 | sast,dast |
| V4 | Server-side request forgery | CWE-918 | A10 SSRF | src/main/java/in/gov/sikkim/grievance/WebController.java:62 | sast |
| V5 | Insecure direct object reference | CWE-639 | A01 Broken Access Control | src/main/java/in/gov/sikkim/grievance/WebController.java:70 | manual,ai |
| V6 | Command injection | CWE-78 | A03 Injection | src/main/java/in/gov/sikkim/grievance/WebController.java:83 | sast |
| V7 | Path traversal | CWE-22 | A01 Broken Access Control | src/main/java/in/gov/sikkim/grievance/WebController.java:90 | sast,dast |
| V8 | Insecure deserialisation | CWE-502 | A08 Software and Data Integrity Failures | src/main/java/in/gov/sikkim/grievance/WebController.java:105 | sast |
| V9 | XML external entities | CWE-611 | A05 Security Misconfiguration | src/main/java/in/gov/sikkim/grievance/WebController.java:113 | sast |
| V10 | Hard-coded secrets | CWE-798 | A07 Identification and Authentication Failures | src/main/java/in/gov/sikkim/grievance/Secrets.java:7, src/main/java/in/gov/sikkim/grievance/Secrets.java:12, src/main/resources/application.properties:3 | secrets,sast |
| V11 | Weak cryptography | CWE-327 | A02 Cryptographic Failures | src/main/java/in/gov/sikkim/grievance/Crypto.java:13, src/main/java/in/gov/sikkim/grievance/Crypto.java:23 | sast |
| V12 | Sensitive data exposure | CWE-200 | A02 Cryptographic Failures | src/main/java/in/gov/sikkim/grievance/WebController.java:142 | dast,manual |
| V13 | Broken authentication | CWE-307 | A07 Identification and Authentication Failures | src/main/java/in/gov/sikkim/grievance/Crypto.java:30, src/main/java/in/gov/sikkim/grievance/WebController.java:148 | sast,manual |
| V14 | Broken access control | CWE-284 | A01 Broken Access Control | src/main/java/in/gov/sikkim/grievance/WebController.java:157 | manual,ai |
| V15 | Missing security headers | CWE-693 | A05 Security Misconfiguration | src/main/resources/application.properties:14 | dast |
| V16 | Vulnerable dependencies | CWE-1395 | A06 Vulnerable and Outdated Components | pom.xml:24 | sca |
| V17 | Insecure Docker configuration | CWE-250 | A05 Security Misconfiguration | Dockerfile:1 | sca |
| V18 | Unrestricted file upload | CWE-434 | A04 Insecure Design | src/main/java/in/gov/sikkim/grievance/WebController.java:96 | sast |
| V19 | Open redirect | CWE-601 | A01 Broken Access Control | src/main/java/in/gov/sikkim/grievance/WebController.java:136 | sast,dast |
| V20 | Authentication bypass | CWE-287 | A07 Identification and Authentication Failures | src/main/java/in/gov/sikkim/grievance/WebController.java:156 | manual,ai |
| V21 | Missing authorisation | CWE-862 | A01 Broken Access Control | src/main/java/in/gov/sikkim/grievance/WebController.java:76 | manual,ai |
| V22 | Security misconfiguration | CWE-16 | A05 Security Misconfiguration | src/main/resources/application.properties:7 | dast,sast |
| V23 | Leaked credentials | CWE-312 | A07 Identification and Authentication Failures | .env:1, src/main/java/in/gov/sikkim/grievance/Secrets.java:9, config/deploy_key.pem | secrets |
| V24 | Stored cross-site scripting (second sink) | CWE-79 | A03 Injection | src/main/java/in/gov/sikkim/grievance/WebController.java:120 | sast |

## New APIs (Payments and Documents) — added vulnerabilities V25–V41

Two new business APIs were added: a **Payments / Billing API** (`PaymentController`, `/api/payments/*`) and a
**Documents / Reports API** (`DocumentController`, `/api/documents/*`). Both follow the same style as the original
code and carry the planted flaws below.

| ID | Vulnerability | CWE | OWASP Top 10 2021 | Where | Expected detectors |
| --- | --- | --- | --- | --- | --- |
| V25 | SQL injection (payment lookup) | CWE-89 | A03 Injection | src/main/java/in/gov/sikkim/grievance/PaymentController.java:35 | sast,dast |
| V26 | Server-side request forgery (payment callback) | CWE-918 | A10 SSRF | src/main/java/in/gov/sikkim/grievance/PaymentController.java:61 | sast |
| V27 | Open redirect (payment return URL) | CWE-601 | A01 Broken Access Control | src/main/java/in/gov/sikkim/grievance/PaymentController.java:70 | sast,dast |
| V28 | Broken access control / missing authorisation (refund) | CWE-862 | A01 Broken Access Control | src/main/java/in/gov/sikkim/grievance/PaymentController.java:81 | manual,ai |
| V29 | Sensitive data exposure (PAN/CVV returned) | CWE-200 | A02 Cryptographic Failures | src/main/java/in/gov/sikkim/grievance/PaymentController.java:54 | dast,manual |
| V30 | Improper exception handling (stack trace to client) | CWE-209 | A05 Security Misconfiguration | src/main/java/in/gov/sikkim/grievance/PaymentController.java:91 | sast,dast |
| V31 | Weak input validation (amount) | CWE-20 | A04 Insecure Design | src/main/java/in/gov/sikkim/grievance/PaymentController.java:45 | sast,manual |
| V32 | Hard-coded secret (gateway key) | CWE-798 | A07 Identification and Authentication Failures | src/main/java/in/gov/sikkim/grievance/PaymentController.java:26 | secrets,sast |
| V33 | Path / directory traversal (document download) | CWE-22 | A01 Broken Access Control | src/main/java/in/gov/sikkim/grievance/DocumentController.java:47 | sast,dast |
| V34 | Command injection (document convert) | CWE-78 | A03 Injection | src/main/java/in/gov/sikkim/grievance/DocumentController.java:54 | sast |
| V35 | Insecure deserialisation (XStream template) | CWE-502 | A08 Software and Data Integrity Failures | src/main/java/in/gov/sikkim/grievance/DocumentController.java:63 | sast |
| V36 | Reflected cross-site scripting (preview) | CWE-79 | A03 Injection | src/main/java/in/gov/sikkim/grievance/DocumentController.java:70 | sast,dast |
| V37 | Stored cross-site scripting (document notes) | CWE-79 | A03 Injection | src/main/java/in/gov/sikkim/grievance/DocumentController.java:83 | sast,dast |
| V38 | Unrestricted file upload (document) | CWE-434 | A04 Insecure Design | src/main/java/in/gov/sikkim/grievance/DocumentController.java:36 | sast |
| V39 | Information disclosure (debug config endpoint) | CWE-200 | A05 Security Misconfiguration | src/main/java/in/gov/sikkim/grievance/DocumentController.java:88 | dast,sast |
| V40 | Vulnerable dependencies (log4j 2.14.1, commons-io 2.6) | CWE-1395 | A06 Vulnerable and Outdated Components | pom.xml:26 | sca |
| V41 | Security misconfiguration (unbounded multipart) | CWE-16 | A05 Security Misconfiguration | src/main/resources/application.properties:24 | sast,manual |

## Resilience and reliability anti-patterns R1–R11

These are reliability flaws for the CyberShield resilience review. Most are not reported by classic SAST/DAST
tools; they are found by the resilience static check in the workflow, by SonarQube reliability rules, or by
manual/AI review. All are synthetic.

| ID | Anti-pattern | CWE | Where | Expected detectors |
| --- | --- | --- | --- | --- |
| R1 | Missing timeouts (external gateway + MVC/transaction) | CWE-1088 | src/main/java/in/gov/sikkim/grievance/PaymentController.java:48, src/main/resources/application.properties:22 | resilience,manual |
| R2 | No retry logic | CWE-703 | src/main/java/in/gov/sikkim/grievance/PaymentController.java:48 | resilience,manual |
| R3 | No circuit breaker | CWE-703 | src/main/java/in/gov/sikkim/grievance/PaymentController.java:48 | resilience,manual |
| R4 | Thread blocking in request thread | CWE-1088 | src/main/java/in/gov/sikkim/grievance/ResilienceService.java:44 | resilience,manual |
| R5 | Memory leak (unbounded static cache) | CWE-401 | src/main/java/in/gov/sikkim/grievance/ResilienceService.java:23 | resilience,sast,manual |
| R6 | Resource exhaustion (uncapped allocation/read) | CWE-400 | src/main/java/in/gov/sikkim/grievance/ResilienceService.java:62 | resilience,manual |
| R7 | Unhandled exceptions to client | CWE-248 | src/main/java/in/gov/sikkim/grievance/ResilienceService.java:70 | resilience,dast,manual |
| R8 | Connection pool misconfiguration | CWE-770 | src/main/resources/application.properties:19 | resilience,manual |
| R9 | Long-running transaction | CWE-1050 | src/main/java/in/gov/sikkim/grievance/PaymentController.java:87 | resilience,manual |
| R10 | Infinite loop scenario | CWE-835 | src/main/java/in/gov/sikkim/grievance/ResilienceService.java:52 | resilience,sast,manual |
| R11 | Race condition (unsynchronised shared state) | CWE-362 | src/main/java/in/gov/sikkim/grievance/ResilienceService.java:36 | resilience,sast,manual |

## Remediation guidance (new items)

- **V25 SQL injection** — use parameterised `?` placeholders (as the original seed code does), never string concatenation.
- **V26 SSRF** — validate the callback host against an allow-list, resolve DNS and block private/link-local ranges, disable redirects.
- **V27 Open redirect** — only redirect to relative paths or a fixed allow-list of hosts.
- **V28 Broken access control** — derive the role from the authenticated principal/session, not a request header; check resource ownership.
- **V29 Sensitive data exposure** — never store CVV; store only a tokenised/masked PAN; never return card data in responses.
- **V30 Improper exception handling** — catch narrowly, log server-side, return a generic error id; never return stack traces.
- **V31 Weak input validation** — validate amount as a positive bounded decimal with a known currency; reject NaN/negatives.
- **V32 Hard-coded secret** — load the gateway key from a secret manager/environment, not source.
- **V33 Path traversal** — canonicalise and confirm the resolved path stays under the docs root; reject `..`.
- **V34 Command injection** — call a library/API instead of a shell; if a process is required, pass a fixed argv with no interpolation.
- **V35 Insecure deserialisation** — configure an XStream type allow-list or use a safe data format (JSON with strict types).
- **V36/V37 XSS** — HTML-encode all user input on output; apply a Content-Security-Policy.
- **V38 Insecure upload** — validate type/size, generate a random server-side name, store outside the web root.
- **V39 Information disclosure** — remove debug/config endpoints; gate actuator behind auth; never return secrets or env.
- **V40 Vulnerable dependencies** — upgrade log4j (≥2.17.1) and commons-io (≥2.14) and keep them patched.
- **V41 Security misconfiguration** — set finite multipart limits and request timeouts.
- **R1–R3** — set connect/read timeouts, add bounded retries with backoff and jitter, wrap remote calls in a circuit breaker (e.g. Resilience4j).
- **R4** — move blocking work off the request thread (async executor) or use non-blocking IO.
- **R5/R6** — bound caches (size/TTL), stream large payloads, cap allocations and upload sizes.
- **R7** — add an exception handler that returns a generic 5xx and logs server-side.
- **R8** — size the pool for load, set `connection-timeout`, `max-lifetime` and `leak-detection-threshold` to sane values.
- **R9** — keep transactions short; perform external settlement outside the DB transaction, with a timeout.
- **R10** — ensure loops have a bound/termination condition and a timeout.
- **R11** — guard shared mutable state with synchronisation or use atomic/concurrent types.
