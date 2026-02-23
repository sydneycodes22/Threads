import java.util.Random;

public class Producer implements Runnable {
    private final SharedState state;
    private final int index;
    private final double min;
    private final double max;
    private final int sleepMs;
    private final Random rand = new Random();

    public Producer(SharedState state, int index, double min, double max, int sleepMs) {
        this.state = state;
        this.index = index;
        this.min = min;
        this.max = max;
        this.sleepMs = sleepMs;
    }

    @Override
    public void run() {
        while (state.isRunning()) {
            double value = min + (max - min) * rand.nextDouble();

            synchronized (state.lock(index)) {
                state.queue(index).offer(value);
            }

            try {
                Thread.sleep(sleepMs);
            } catch (InterruptedException e) {
                if (!state.isRunning()) break;
            }
        }
    }
}