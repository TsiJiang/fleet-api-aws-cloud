package net.skillspire.fleet;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.ObjectMapper;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

@Service
public class VehicleService {
    private final VehicleRepository repository;
    private final S3Client s3Client;
    private final ObjectMapper objectMapper;
    private final String bucketName;

    private static final Logger log = LoggerFactory.getLogger(FleetController.class);

    public VehicleService(
            VehicleRepository repository,
            ObjectMapper objectMapper,
            @Value("${aws.s3.bucket-name}") String bucketName,
            @Value("${aws.region}") String region) {
        this.repository = repository;
        this.objectMapper = objectMapper;
        this.bucketName = bucketName;
        this.s3Client = S3Client.builder()
                .region(Region.of(region))
                .build();
        log.info("VehicleService created; Spring passed in the VehicleRepository and S3Client");
    }

    public VehicleSummary findById(String id) {
        log.info("VehicleService.findById(" + id + ") asks the VehicleRepository");
        VehicleEntity row = repository.findById(id).orElse(null);
        if (row == null) {
            return null;
        }
        return new VehicleSummary(row.getId(), row.getBrand(), row.getYear(), row.getDailyRate());
    }

    public List<VehicleSummary> findAll() {
        return toSummaries(repository.findAll());
    }

    public FleetSummary summary() {
        List<VehicleSummary> all = findAll();
        int totalDailyRate = 0;
        for (VehicleSummary v : all) {
            totalDailyRate += v.getDailyRate();
        }
        return new FleetSummary(all.size(), totalDailyRate);
    }

    public String exportSummaryToS3() {
        try {
            FleetSummary report = summary();
            String json = objectMapper.writeValueAsString(report);
            String key = "reports/fleet-summary-" + Instant.now().toEpochMilli() + ".json";

            PutObjectRequest request = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .contentType("application/json")
                    .build();

            s3Client.putObject(request, RequestBody.fromString(json));
            log.info("Uploaded fleet summary to s3://" + bucketName + "/" + key);
            return key;
        } catch (Exception e) {
            log.error("Failed to upload fleet summary to S3", e);
            throw new RuntimeException("Failed to upload fleet summary to S3", e);
        }
    }

    public List<VehicleSummary> findByBrand(String brand) {
        return toSummaries(repository.findByBrand(brand));
    }

    public VehicleSummary add(VehicleEntity vehicle) {
        VehicleEntity saved = repository.save(vehicle);
        return new VehicleSummary(saved.getId(), saved.getBrand(), saved.getYear(), saved.getDailyRate());
    }

    private List<VehicleSummary> toSummaries(List<VehicleEntity> rows) {
        List<VehicleSummary> result = new ArrayList<>();
        for (VehicleEntity row : rows) {
            result.add(new VehicleSummary(row.getId(), row.getBrand(), row.getYear(), row.getDailyRate()));
        }
        return result;
    }
}
