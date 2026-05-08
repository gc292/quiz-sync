package concurrency;

public class ModifiedCountdownLatch {

    private final int bonusFactor;
    private final int waitPeriod;

    private int bonusCount;
    private int count;

    public ModifiedCountdownLatch(
            int bonusFactor,
            int bonusCount,
            int waitPeriod,
            int count
    ) {
        this.bonusFactor = bonusFactor;
        this.bonusCount = bonusCount;
        this.waitPeriod = waitPeriod;
        this.count = count;
    }

    public synchronized int countdown() {

        if (count <= 0) {
            return 0;
        }

        count--;

        int factor = 1;

        if (bonusCount > 0) {
            bonusCount--;
            factor = bonusFactor;
        }

        if (count == 0) {
            notifyAll();
        }

        return factor;
    }

    public synchronized void await()
            throws InterruptedException {

        long endTime =
                System.currentTimeMillis() + waitPeriod;

        while (count > 0) {

            long remainingTime =
                    endTime - System.currentTimeMillis();

            if (remainingTime <= 0) {
                break;
            }

            wait(remainingTime);
        }
    }
}