package net.skillspire.fleet;

// From Week 12 Fleet Manager Part C. Only the package line is new.
class Battery {
    private int percent;

    int getPercent() {
        return percent;
    }

    void charge(int amount) {
        percent = percent + amount;
        if (percent > 100) {
            percent = 100;
        }
    }
}
