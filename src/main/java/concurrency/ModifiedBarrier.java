package concurrency;

public class ModifiedBarrier {

    private final int requiredPlayers;
    private int currentPlayers;
    private boolean released;

    public ModifiedBarrier(int requiredPlayers) {
        this.requiredPlayers = requiredPlayers;
    }

    public synchronized void await() throws InterruptedException {
        currentPlayers++;

        if (currentPlayers == requiredPlayers) {
            released = true;
            notifyAll();
            return;
        }

        while (!released) {
            wait();
        }
    }

    public synchronized void release() {
        released = true;
        notifyAll();
    }
}