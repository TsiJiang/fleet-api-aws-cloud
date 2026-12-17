package net.skillspire.fleet;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/fleet")
public class FleetController {
    private final VehicleService service;
    private final FleetReportService reports;

    public FleetController(VehicleService service, FleetReportService reports) {
        this.service = service;
        this.reports = reports;
    }

    @GetMapping("/summary")
    public FleetSummary getSummary() {
        System.out.println("GET /fleet/summary -> FleetController.getSummary");
        return service.summary();
    }

    @PostMapping("/export")
    public ResponseEntity<String> exportSummary() throws JsonProcessingException {
        System.out.println("POST /fleet/export -> FleetController.exportSummary");
        if (!reports.isConfigured()) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body("No report bucket set. On EC2 the service sets FLEET_REPORT_BUCKET.");
        }
        String location = reports.export();
        return ResponseEntity.ok("Saved " + location);
    }
}
