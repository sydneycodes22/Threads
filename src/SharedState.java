import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;

public class SharedState {
    private volatile boolean running = true;

    private final List<ConcurrentLinkedQueue<Double>> queues = new ArrayList<>();
    private final List<Object> locks = new ArrayList<>();
    private final List<List<Integer>> sizeHistory = new ArrayList<>();

    public SharedState(int n) {
        for (int i = 0; i < n; i++) {
            queues.add(new ConcurrentLinkedQueue<>());
            locks.add(new Object());
            sizeHistory.add(new ArrayList<>());
        }
    }

    public boolean isRunning() { return running; }
    public void stop() { running = false; }

    public ConcurrentLinkedQueue<Double> queue(int i) { return queues.get(i); }
    public Object lock(int i) { return locks.get(i); }
    public List<Integer> sizeHistory(int i) { return sizeHistory.get(i); }
}