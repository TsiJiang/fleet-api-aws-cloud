package net.skillspire.fleet;

// From Week 12 Fleet Manager Part C. Only the package line is new.
interface Chargeable {
    int getBatteryPercent();
    void charge(int percent);
}
