package net.skillspire.fleet;

// From Week 12 Fleet Manager Part C. Only the package line is new.
abstract class Vehicle {
    private String id;
    private String brand;
    private int year;

    Vehicle(String id, String brand, int year) {
        this.id = id;
        this.brand = brand;
        this.year = year;
    }

    String getId() {
        return id;
    }

    String getBrand() {
        return brand;
    }

    int getYear() {
        return year;
    }

    abstract int dailyRate();

    @Override
    public String toString() {
        return id + " " + year + " " + brand;
    }
}
