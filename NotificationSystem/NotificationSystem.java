package parkinglot.codeStructure.NotificationSystem;

import java.util.*;
import java.util.concurrent.*;

enum ChannelType { EMAIL, SMS, PUSH }

class NotificationRequest {
    String userId, message;

    NotificationRequest(String userId, String message) {
        this.userId = userId;
        this.message = message;
    }
}

interface Channel {
    void send(NotificationRequest request);
}

class EmailChannel implements Channel {
    public void send(NotificationRequest r) {}
}
class SMSChannel implements Channel {
    public void send(NotificationRequest r) {}
}
class PushChannel implements Channel {
    public void send(NotificationRequest r) {}
}

// Strategy
interface ExecutionStrategy {
    void execute(List<Runnable> tasks);
}

class ExecutorStrategy implements ExecutionStrategy {
    Executor executor;

    ExecutorStrategy(Executor executor) {
        this.executor = executor;
    }

    public void execute(List<Runnable> tasks) {
        for (Runnable task : tasks) {
            executor.execute(task);
        }
    }
}

// Main system
class NotificationSystem {
    BlockingQueue<NotificationRequest> queue =
            new ArrayBlockingQueue<>(100);

    Map<ChannelType, Channel> channels =
            new ConcurrentHashMap<>();

    Map<String, Set<ChannelType>> preferences =
            new ConcurrentHashMap<>();

    ExecutionStrategy strategy;

    NotificationSystem(ExecutionStrategy strategy) {
        this.strategy = strategy;
    }

    void subscribe(String userId, ChannelType type) {
        preferences.computeIfAbsent(userId,
                k -> ConcurrentHashMap.newKeySet()).add(type);
    }

    boolean receive(NotificationRequest r) {
        return queue.offer(r);
    }

    void register(ChannelType type, Channel channel) {
        channels.put(type, channel);
    }

    void remove(ChannelType type) {
        channels.remove(type);
    }

    void processNext() throws InterruptedException {
        NotificationRequest r = queue.take();
        List<Runnable> tasks = new ArrayList<>();

        for (ChannelType type :
                preferences.getOrDefault(r.userId, Collections.emptySet())) {
            Channel channel = channels.get(type);
            if (channel != null)
                tasks.add(() -> channel.send(r));
        }

        strategy.execute(tasks);
    }
}

class Worker implements Runnable {
    NotificationSystem system;

    Worker(NotificationSystem system) {
        this.system = system;
    }

    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                system.processNext();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}

class Main {
    public static void main(String[] args) {
        /*
main method

// 1. Sync — calling thread
ExecutionStrategy sync =
    new ExecutorStrategy(Runnable::run);

// 2. Async — background, sequential
ExecutionStrategy async =
    new ExecutorStrategy(Executors.newSingleThreadExecutor());

// 3. Parallel — background, concurrent
ExecutionStrategy parallel =
    new ExecutorStrategy(Executors.newFixedThreadPool(4));
 */
    }
}