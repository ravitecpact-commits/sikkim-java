package in.gov.sikkim.grievance;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * sikkim-java: a DELIBERATELY VULNERABLE grievance portal used to measure CyberShield Sikkim's scanners.
 * Every flaw is listed in VULNERABILITIES.md. Synthetic data only. Never deploy where people can reach it.
 */
@SpringBootApplication
public class GrievanceApplication {
    public static void main(String[] args) {
        SpringApplication.run(GrievanceApplication.class, args);
    }
}
