package net.skillspire.fleet;

// From Week 12 Fleet Manager Part C. Only the package line is new.
class Truck extends Vehicle {
    private int payloadTons;

    Truck(String id, String brand, int year, int payloadTons) {
        super(id, brand, year);
        this.payloadTons = payloadTons;
    }

    int getPayloadTons() {
        return payloadTons;
    }

    @Override
    int dailyRate() {
        return 80 + 10 * payloadTons;
    }

    @Override
    public String toString() {
        return super.toString() + ", " + payloadTons + " t payload";
    }
}
