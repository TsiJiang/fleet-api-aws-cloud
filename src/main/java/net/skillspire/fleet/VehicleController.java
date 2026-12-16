package net.skillspire.fleet;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// The controller handles HTTP only and HAS A VehicleService.
@RestController
@RequestMapping("/vehicles")
public class VehicleController {
    private final VehicleService service;

    public VehicleController(VehicleService service) {
        this.service = service;
        System.out.println("VehicleController created; Spring passed in the VehicleService");
    }

    // TODO 1 done. ResponseEntity lets the method choose the status code as well as the body.
    @GetMapping("/{id}")
    public ResponseEntity<VehicleSummary> getVehicle(@PathVariable("id") String id) {
        System.out.println("GET /vehicles/" + id + " -> VehicleController.getVehicle");
        VehicleSummary found = service.findById(id);
        if (found == null) {
            return ResponseEntity.notFound().build();   // 404, no body
        }
        return ResponseEntity.ok(found);                // 200 with the JSON
    }

    // TODO 2b done. GET /vehicles returns every vehicle as a JSON list.
    // TODO 5c done (if ahead). ?brand=Volvo keeps only that brand. With no brand, all four.
    @GetMapping
    public List<VehicleSummary> getVehicles(@RequestParam(name = "brand", required = false) String brand) {
        System.out.println("GET /vehicles -> VehicleController.getVehicles");
        if (brand == null) {
            return service.findAll();
        }
        return service.findByBrand(brand);
    }

    // Wednesday's optional lab, unchanged.
    @PostMapping
    public ResponseEntity<VehicleSummary> addVehicle(@RequestBody VehicleEntity vehicle) {
        System.out.println("POST /vehicles -> VehicleController.addVehicle");
        VehicleSummary saved = service.add(vehicle);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);   // 201
    }
}
