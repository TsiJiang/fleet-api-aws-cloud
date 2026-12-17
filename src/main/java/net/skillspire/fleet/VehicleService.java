package net.skillspire.fleet;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

// The service HAS A VehicleRepository (Wednesday) and turns rows into VehicleSummary objects.
@Service
public class VehicleService {
    private final VehicleRepository repository;

    public VehicleService(VehicleRepository repository) {
        this.repository = repository;
        System.out.println("VehicleService created; Spring passed in the VehicleRepository");
    }

    public VehicleSummary findById(String id) {
        System.out.println("VehicleService.findById(" + id + ") asks the VehicleRepository");
        VehicleEntity row = repository.findById(id).orElse(null);
        if (row == null) {
            return null;                             // the controller turns this into a 404
        }
        return new VehicleSummary(row.getId(), row.getBrand(), row.getYear(), row.getDailyRate());
    }

    // TODO 2a done. findAll() is one of the methods JpaRepository brings.
    public List<VehicleSummary> findAll() {
        return toSummaries(repository.findAll());
    }

    // TODO 3a done. One small report for the whole fleet.
    public FleetSummary summary() {
        List<VehicleSummary> all = findAll();
        int totalDailyRate = 0;
        for (VehicleSummary v : all) {
            totalDailyRate += v.getDailyRate();
        }
        return new FleetSummary(all.size(), totalDailyRate);
    }

    // TODO 5b done (if ahead). Spring Data writes the query from the method name (TODO 5a).
    public List<VehicleSummary> findByBrand(String brand) {
        return toSummaries(repository.findByBrand(brand));
    }

    // Wednesday's optional lab, unchanged. save() inserts the row, or replaces it if the ID exists.
    public VehicleSummary add(VehicleEntity vehicle) {
        VehicleEntity saved = repository.save(vehicle);
        return new VehicleSummary(saved.getId(), saved.getBrand(), saved.getYear(), saved.getDailyRate());
    }

    // Given. Turns a list of rows into the list of VehicleSummary objects that clients see as JSON.
    private List<VehicleSummary> toSummaries(List<VehicleEntity> rows) {
        List<VehicleSummary> result = new ArrayList<>();
        for (VehicleEntity row : rows) {
            result.add(new VehicleSummary(row.getId(), row.getBrand(), row.getYear(), row.getDailyRate()));
        }
        return result;
    }
}
