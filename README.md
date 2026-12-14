# sikkim-java: deliberately vulnerable test application

**Warning: this application is insecure on purpose.** It exists to measure CyberShield Sikkim's scanners against a
known answer key ([VULNERABILITIES.md](VULNERABILITIES.md)). All data is synthetic and every secret is fake.
Never deploy it where people or the internet can reach it; run it only in CI or an isolated test network.

- Stack: Spring Boot 3.3, Java 21, in-memory H2 with synthetic seed data.
- Run locally: `mvn package -DskipTests && java -jar target/sikkim-java-0.1.0.jar` (binds to port 8080).
- Security pipeline: `.github/workflows/cybershield-security.yml` (CodeQL, Semgrep, SonarQube when configured,
  OWASP ZAP against a throwaway container on the runner, OWASP Dependency-Check, Trivy, Gitleaks). CyberShield's
  Sikimvulnerability page starts it and collects the reports.
- Optional repository secrets: `SONAR_TOKEN` and `SONAR_HOST_URL` (SonarQube), `NVD_API_KEY` (faster Dependency-Check).
