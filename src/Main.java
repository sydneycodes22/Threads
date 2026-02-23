import java.util.List;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        SharedState state = new SharedState(5);

        double[] min = {5, 15, 25, 25, 45};
        double[] max = {10, 20, 30, 40, 50};

        int[] sleepMs = {120, 200, 300, 450, 600};

        // Start 5 producer threads
        Thread[] producers = new Thread[5];
        for (int i = 0; i < 5; i++) {
            producers[i] = new Thread(new Producer(state, i, min[i], max[i], sleepMs[i]));
            producers[i].start();
        }

        // Start 6th sorting thread
        Thread sorter = new Thread(new Sorter(state));
        sorter.start();

        System.out.println("Program is running for 300 seconds (5 minutes)...");

        // Sleep for 5 minutes
        Thread.sleep(5L * 60L * 1000L);

        // Stop all threads
        state.stop();
        for (Thread t : producers) {
            t.interrupt();
        }
        
        sorter.interrupt();

        for (Thread t : producers) {
            t.join();
        }
        sorter.join();

        // Report size + to what extent sorted
        for (int i = 0; i < 5; i++) {
            int size = state.queue(i).size();
            double sortedness = sortednessPercent(state, i);
            List<Integer> recordedSizes = state.sizeHistory(i);

            System.out.printf(
                    "Thread %d: final size=%d, sortedness=%.2f%%, recordedSizesCount=%d%n",
                    (i + 1), size, sortedness, recordedSizes.size()
            );
        }
    }

    private static double sortednessPercent(SharedState state, int i) {
        Double[] snapshot;
        synchronized (state.lock(i)) {
            snapshot = state.queue(i).toArray(new Double[0]);
        }
        if (snapshot.length < 2) return 100.0;

        int ok = 0;
        for (int j = 0; j < snapshot.length - 1; j++) {
            if (snapshot[j] <= snapshot[j + 1]) ok++;
        }
        return ok * 100.0 / (snapshot.length - 1);
    }
}