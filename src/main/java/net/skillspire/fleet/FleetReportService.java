package net.skillspire.fleet;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;


// Wed TODO 3a: after Wed TODO 1, add the imports (lesson Part 4, step 3): Value (Spring),
// JsonProcessingException and ObjectMapper (Jackson), and the four AWS SDK classes RequestBody
// (software.amazon.awssdk.core.sync, not Spring's), Region, S3Client and PutObjectRequest.

// Writes the fleet summary report to the S3 bucket as a JSON file (Week 14 Wednesday).
@Service
public class FleetReportService {
    // Given. The object key: the file's path inside the bucket. Each export replaces the file.
    static final String KEY = "reports/fleet-summary.json";

    // Wed TODO 3b: four private final fields: VehicleService vehicles, ObjectMapper mapper,
    // String bucket, S3Client s3.
    private final VehicleService vehicles;
    private final ObjectMapper mapper;
    private final String bucket;
    private final S3Client s3;

    // Wed TODO 3c: a constructor with four parameters: VehicleService, ObjectMapper,
    // @Value("${fleet.report.bucket}") String bucket and @Value("${fleet.report.region}") String region.
    // Save the first three. Build the client with S3Client.builder().region(Region.of(region)).build().
    // Give it no keys: on EC2 the SDK finds the instance's IAM role itself.

    public FleetReportService(VehicleService vehicles, ObjectMapper mapper,
                              @Value("${fleet.report.bucket}") String bucket,
                              @Value("${fleet.report.region}") String region) {
        this.vehicles = vehicles;
        this.mapper = mapper;
        this.bucket = bucket;
        this.s3 = S3Client.builder().region(Region.of(region)).build();
    }

    // Wed TODO 3d: public boolean isConfigured(), true when bucket is not blank.

    public boolean isConfigured() {
        return !bucket.isBlank();
    }

    // Wed TODO 3e: public String export() throws JsonProcessingException.
    // Turn vehicles.summary() into JSON with mapper.writeValueAsString, build a PutObjectRequest
    // (bucket, KEY, content type application/json), call s3.putObject(request, RequestBody.fromString(json)),
    // then print and return "s3://" + bucket + "/" + KEY.

    public String export() throws JsonProcessingException {
        String json = mapper.writeValueAsString(vehicles.summary());
        PutObjectRequest request = PutObjectRequest.builder()
                .bucket(bucket)
                .key(KEY)
                .contentType("application/json")
                .build();
        s3.putObject(request, RequestBody.fromString(json));
        String location = "s3://" + bucket + "/" + KEY;
        System.out.println("FleetReportService: wrote " + json + " to " + location);
        return location;
    }
}
