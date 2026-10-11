package parkinglot.codeStructure;

import java.util.*;
import java.util.concurrent.*;

class BlockingTaskQueue {
    private final BlockingQueue<Runnable> queue;

    BlockingTaskQueue(int capacity) {
        this.queue = new ArrayBlockingQueue<>(capacity);
    }

    boolean offer(Runnable task) {
        return queue.offer(task);
    }

    Runnable take() throws InterruptedException {
        return queue.take();
    }
}

class Worker implements Runnable {
    private final int id;
    private final BlockingTaskQueue taskQueue;

    Worker(int id, BlockingTaskQueue taskQueue) {
        this.id = id;
        this.taskQueue = taskQueue;
    }

    @Override
    public void run() {
        // Continuously fetch and execute tasks.
    }
}

public class ThreadPool {
    private final BlockingTaskQueue taskQueue;
    private final List<Thread> workers = new ArrayList<>();
    private boolean shutdown = false;

    public ThreadPool(int poolSize, int queueCapacity) {
        // Initialize queue and start worker threads.
    }

    public synchronized void submit(Runnable task) {
        // Reject if shutdown or queue is full.
    }

    public synchronized void shutdown() {
        // Reject new submissions and drain accepted tasks.
    }
}