import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

public class Sorter implements Runnable {
    private final SharedState state;
    private final Random rand = new Random();

    public Sorter(SharedState state) {
        this.state = state;
    }

    @Override
    public void run() {
        while (state.isRunning()) {
            // Random interval
            int sleepMs = 200 + rand.nextInt(1001);

            try {
                Thread.sleep(sleepMs);
            } catch (InterruptedException e) {
                if (!state.isRunning()) break;
            }

            // Sort each queue + record its size after sorting
            for (int i = 0; i < 5; i++) {
                synchronized (state.lock(i)) {
                    ArrayList<Double> temp = new ArrayList<>();
                    Double x;
                    while ((x = state.queue(i).poll()) != null) {
                        temp.add(x);
                    }

                    Collections.sort(temp);

                    for (Double d : temp) {
                        state.queue(i).offer(d);
                    }

                    state.sizeHistory(i).add(state.queue(i).size());
                }
            }
        }
    }
}