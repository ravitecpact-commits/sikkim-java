package in.gov.sikkim.grievance;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * DELIBERATELY UNRELIABLE service: a catalogue of resilience and reliability anti-patterns (R*) for the
 * CyberShield resilience review. Synthetic only. Tagged in VULNERABILITIES.md. Do not deploy.
 */
@Service
@RestController
@RequestMapping("/api/ops")
public class ResilienceService {

    // R5 memory leak (CWE-401): a static cache that only ever grows, never evicts, never clears.
    private static final Map<String, byte[]> FOREVER_CACHE = new HashMap<>();
    // R11 race condition (CWE-362): shared mutable state mutated without synchronisation.
    private int hitCounter = 0;
    private final List<byte[]> retained = new ArrayList<>();

    public void cacheForever(String key, byte[] value) {
        FOREVER_CACHE.put(key + ":" + System.nanoTime(), value); // key is unique, so it never overwrites
    }

    // R11 race condition: read-modify-write on a shared field from many request threads, no locking.
    @GetMapping("/hit")
    public Map<String, Object> hit() {
        int current = hitCounter;
        current = current + 1;
        hitCounter = current; // lost updates under concurrency
        return Map.of("hits", hitCounter);
    }

    // R4 thread blocking (CWE-1088): blocks the request/servlet thread for a long fixed sleep.
    @GetMapping("/block")
    public String block(@RequestParam(defaultValue = "30000") long ms) throws InterruptedException {
        Thread.sleep(ms);
        return "unblocked after " + ms + "ms";
    }

    // R10 infinite loop (CWE-835): caller-controlled flag can spin a CPU core forever.
    @GetMapping("/spin")
    public String spin(@RequestParam(defaultValue = "false") boolean forever) {
        long i = 0;
        while (forever || i < Long.MAX_VALUE) {
            i++; // no break, no backoff; pins the thread at 100% CPU
        }
        return "done " + i;
    }

    // R6 resource exhaustion (CWE-400): allocates caller-controlled memory with no cap.
    // R7 unhandled exception (CWE-248): OOM / negative size propagates straight out.
    @GetMapping("/alloc")
    public String alloc(@RequestParam int megabytes) {
        byte[] chunk = new byte[megabytes * 1024 * 1024];
        retained.add(chunk); // R5/R6: also kept referenced so GC can't reclaim it
        return "allocated " + chunk.length + " bytes, retained=" + retained.size();
    }

    // R7 unhandled exception (CWE-248): no null/zero handling; throws to the client as a 500.
    @GetMapping("/divide")
    public String divide(@RequestParam int a, @RequestParam int b) {
        return "result=" + (a / b);
    }
}
