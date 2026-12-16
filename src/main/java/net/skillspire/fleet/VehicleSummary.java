package net.skillspire.fleet;

// Given. The JSON shape of one vehicle. Jackson turns each public getter into a JSON field:
// {"id":"T-301","brand":"Volvo","year":2020,"dailyRate":200}
// The Vehicle classes stay as they are; this class is what clients see.
public class VehicleSummary {
    private final String id;
    private final String brand;
    private final int year;
    private final int dailyRate;

    public VehicleSummary(String id, String brand, int year, int dailyRate) {
        this.id = id;
        this.brand = brand;
        this.year = year;
        this.dailyRate = dailyRate;
    }

    public String getId() {
        return id;
    }

    public String getBrand() {
        return brand;
    }

    public int getYear() {
        return year;
    }

    public int getDailyRate() {
        return dailyRate;
    }
}
