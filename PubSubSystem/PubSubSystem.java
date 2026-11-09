package parkinglot.codeStructure.PubSubSystem;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

// 1. Event
class Event {
    private final String id;
    private final Object payload;

    Event(String id, Object payload) {
        this.id = id;
        this.payload = payload;
    }

    public Object getPayload() {
        return payload;
    }
}

// 2. Observer
interface Subscriber {
    void onMessage(Event event);
}

// 3. Topic (Subject)
class Topic {
    private final String name;
    private final Set<Subscriber> subscribers =
            ConcurrentHashMap.newKeySet();

    Topic(String name) {
        this.name = name;
    }

    public void subscribe(Subscriber subscriber) {
        subscribers.add(subscriber);
    }

    public void unsubscribe(Subscriber subscriber) {
        subscribers.remove(subscriber);
    }

    public void publish(Event event) {
        for (Subscriber subscriber : subscribers) {
            subscriber.onMessage(event);
        }
    }
}

// 4. PubSubSystem (Broker / Coordinator)
class PubSubSystem {
    private final Map<String, Topic> topics =
            new ConcurrentHashMap<>();

    public void createTopic(String name) {
        if (topics.putIfAbsent(name, new Topic(name)) != null) {
            throw new IllegalArgumentException("Topic already exists");
        }
    }

    public void deleteTopic(String name) {
        topics.remove(name);
    }

    public void publish(String topicName, Event event) {
        getTopic(topicName).publish(event);
    }

    public void subscribe(String topicName, Subscriber subscriber) {
        getTopic(topicName).subscribe(subscriber);
    }

    public void unsubscribe(String topicName, Subscriber subscriber) {
        getTopic(topicName).unsubscribe(subscriber);
    }

    private Topic getTopic(String name) {
        Topic topic = topics.get(name);
        if (topic == null) {
            throw new IllegalArgumentException("Topic not found");
        }
        return topic;
    }
}

// 5. Producer
class Producer {
    private final PubSubSystem broker;

    Producer(PubSubSystem broker) {
        this.broker = broker;
    }

    public void publishEvent(String topicName, Event event) {
        broker.publish(topicName, event);
    }
}

// 6. Concrete Subscribers
class EmailSubscriber implements Subscriber {
    public void onMessage(Event event) {
        System.out.println("Email: " + event.getPayload());
    }
}

class SMSSubscriber implements Subscriber {
    public void onMessage(Event event) {
        System.out.println("SMS: " + event.getPayload());
    }
}

// 7. Example usage
class Main {
    public static void main(String[] args) {
        PubSubSystem broker = new PubSubSystem();

        broker.createTopic("OrderCreated");

        Producer producer = new Producer(broker);

        Subscriber email = new EmailSubscriber();
        Subscriber sms = new SMSSubscriber();

        broker.subscribe("OrderCreated", email);
        broker.subscribe("OrderCreated", sms);

        producer.publishEvent(
                "OrderCreated",
                new Event("101", "Order placed")
        );

        broker.unsubscribe("OrderCreated", sms);
    }
}
