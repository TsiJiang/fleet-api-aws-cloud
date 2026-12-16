package net.skillspire.fleet;

// From Week 12 Fleet Manager Part C. Only the package line is new.
class ElectricScooter extends Vehicle implements Chargeable {
    private Battery battery;

    ElectricScooter(String id, String brand, int year) {
        super(id, brand, year);
        battery = new Battery();
    }

    @Override
    int dailyRate() {
        return 25;
    }

    @Override
    public int getBatteryPercent() {
        return battery.getPercent();
    }

    @Override
    public void charge(int percent) {
        battery.charge(percent);
    }

    @Override
    public String toString() {
        return super.toString() + " scooter";
    }
}
