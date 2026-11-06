package parkinglot.codeStructure.MessageBus;

import java.util.List;
import java.util.Map;
import java.util.Queue;

public class MessageBus {
    private Broker broker;

    void publish(String topic, Message msg, String key) {
        broker.publish(topic, msg, key);
    }

    void subscribe(String topic, ConsumerGroup group) {
        group.subscribe(broker.getTopic(topic));
    }
}

class Broker {
    Map<String, Topic> topics;

    void publish(String topic, Message msg, String key) {
        Topic t = topics.get(topic);
        Partition p = t.selectPartition(key);
        p.append(msg);
    }

    Topic getTopic(String name) {
        return topics.get(name);
    }
}

class Topic {
    String name;
    List<Partition> partitions;
    PartitionStrategy partitionStrategy;

    Partition selectPartition(String key) {
        return partitionStrategy.select(partitions, key);
    }
}

interface PartitionStrategy {
    Partition select(List<Partition> partitions, String key);
}

class Partition {
    int id;
    Queue<Message> messages;
    long nextOffset;

    synchronized void append(Message msg) {}

    synchronized List<Message> readFrom(long offset, int limit) {}
}

class Message {
    String id;
    String payload;
    long offset;
}

class Producer {
    MessageBus bus;

    void publish(String topic, Message msg, String key) {
        bus.publish(topic, msg, key);
    }
}

class ConsumerGroup {
    String id;
    Set<Topic> subscribedTopics;
    List<Consumer> consumers;

    // Independent offset for each partition
    Map<Partition, Long> committedOffsets;

    void subscribe(Topic topic) {}

    void commitOffset(Partition partition, long offset) {}
}

class Consumer {
    String id;
    ConsumerGroup group;
    List<Partition> assignedPartitions;

    List<Message> poll(int limit) {}

    void ack(Partition partition, long offset) {
        group.commitOffset(partition, offset);
    }
}