package net.skillspire.fleet;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/fleet")
public class FleetController {
    private final VehicleService service;
    private static final Logger log = LoggerFactory.getLogger(FleetController.class);

    public FleetController(VehicleService service) {
        this.service = service;
    }

    @GetMapping("/summary")
    public FleetSummary getSummary() {
        long start = System.currentTimeMillis();
        log.info("GET /fleet/summary -> FleetController.getSummary");
        FleetSummary result = service.summary();
        long elapsed = System.currentTimeMillis() - start;
        log.info("GET /fleet/summary completed in {} ms", elapsed);
        return result;
    }
//    Old version
//    @PostMapping("/summary/export")
//    public ResponseEntity<Map<String, String>> exportSummary() {
//        System.out.println("POST /fleet/summary/export -> FleetController.exportSummary");
//        String s3Key = service.exportSummaryToS3();
//        return ResponseEntity.ok(Map.of(
//                "message", "Fleet summary exported to S3",
//                "bucket", "jcc-fleet-reports-xavier-2026",
//                "key", s3Key
//        ));
//    }
    @PostMapping("/summary/export")
    public ResponseEntity<Map<String, String>> exportSummary() {
        long start = System.currentTimeMillis();
        log.info("POST /fleet/summary/export started");

        String s3Key = service.exportSummaryToS3();

        long elapsed = System.currentTimeMillis() - start;
        log.info("POST /fleet/summary/export completed in {} ms", elapsed);

        return ResponseEntity.ok(Map.of(
                "message", "Fleet summary exported to S3",
                "bucket", "jcc-fleet-reports-xavier-2026",
                "key", s3Key
        ));
    }
}
