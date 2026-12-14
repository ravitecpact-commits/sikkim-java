package in.gov.sikkim.grievance;

/** V10 hard-coded secrets and V23 leaked credentials (all synthetic, none valid anywhere). */
public final class Secrets {
    private Secrets() {}

    // V10: signing secret in source code
    public static final String JWT_SECRET = "sikkim-grievance-jwt-secret-2026-do-not-share";
    // V23: cloud credentials committed to the repository (AWS documentation example values)
    public static final String AWS_ACCESS_KEY_ID = "AKIAIOSFODNN7EXAMPLE";
    public static final String AWS_SECRET_ACCESS_KEY = "wJalrXUtnFEMI/K7MDENG/bPxRfiCYEXAMPLEKEY";
    // V10: payment gateway key in code
    public static final String PAYMENT_API_KEY = "pg_live_7f3c9a1b2d4e6f8a0b1c2d3e4f5a6b7c";
}
