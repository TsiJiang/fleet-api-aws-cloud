package net.skillspire.fleet;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// Given. One row of the vehicles table. A flat class with no inheritance, so the Week 12
// Vehicle classes stay plain Java. The type column records which Week 12 class the row came from.
@Entity
@Table(name = "vehicles")
public class VehicleEntity {
    @Id
    private String id;          // "T-301". We choose the ID, so there is no @GeneratedValue.
    private String type;        // "Car", "Truck", "ElectricCar" or "ElectricScooter"
    private String brand;
    private int year;
    private int dailyRate;      // column daily_rate

    // JPA needs a no-argument constructor. Hibernate calls it, then fills the fields, for each row it reads.
    // Jackson (the optional POST) and BeanPropertyRowMapper (Week 7) call it and then the setters.
    public VehicleEntity() {
    }

    public VehicleEntity(String id, String type, String brand, int year, int dailyRate) {
        this.id = id;
        this.type = type;
        this.brand = brand;
        this.year = year;
        this.dailyRate = dailyRate;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public int getDailyRate() {
        return dailyRate;
    }

    public void setDailyRate(int dailyRate) {
        this.dailyRate = dailyRate;
    }
}
