package net.skillspire.fleet;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/fleet")
public class FleetController {
    private final VehicleService service;

    public FleetController(VehicleService service) {
        this.service = service;
    }

    @GetMapping("/summary")
    public FleetSummary getSummary() {
        System.out.println("GET /fleet/summary -> FleetController.getSummary");
        return service.summary();
    }

    @PostMapping("/summary/export")
    public ResponseEntity<Map<String, String>> exportSummary() {
        System.out.println("POST /fleet/summary/export -> FleetController.exportSummary");
        String s3Key = service.exportSummaryToS3();
        return ResponseEntity.ok(Map.of(
                "message", "Fleet summary exported to S3",
                "bucket", "jcc-fleet-reports-xavier-2026",
                "key", s3Key
        ));
    }
}
