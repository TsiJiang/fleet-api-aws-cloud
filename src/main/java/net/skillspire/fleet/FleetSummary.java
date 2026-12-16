package net.skillspire.fleet;

// Given. The JSON shape of the fleet report:
// {"vehicleCount":4,"totalDailyRate":360}
// In Week 14 this is the small report the app can store in S3.
public class FleetSummary {
    private final int vehicleCount;
    private final int totalDailyRate;

    public FleetSummary(int vehicleCount, int totalDailyRate) {
        this.vehicleCount = vehicleCount;
        this.totalDailyRate = totalDailyRate;
    }

    public int getVehicleCount() {
        return vehicleCount;
    }

    public int getTotalDailyRate() {
        return totalDailyRate;
    }
}
