package net.skillspire.fleet;

// From Week 12 Fleet Manager Part C. Only the package line is new.
class Car extends Vehicle {
    private int seats;

    Car(String id, String brand, int year, int seats) {
        super(id, brand, year);
        this.seats = seats;
    }

    int getSeats() {
        return seats;
    }

    @Override
    int dailyRate() {
        return 60;
    }

    @Override
    public String toString() {
        return super.toString() + ", " + seats + " seats";
    }
}
