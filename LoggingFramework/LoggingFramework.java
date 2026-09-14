package parkinglot.codeStructure.LoggingFramework;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class LoggingFramework {
    // Singleton pattern
    private static LoggingFramework instance;
    public static synchronized LoggingFramework getInstance() {
        if (instance == null) {
            instance = new LoggingFramework();
        }
        return instance;
    }

    // Orchestrates the flow
    // Stores reference to both strategies.

    EventPublisher eventPublisher;

    // Receives request
    public void log(LOG_LEVEL logLevel, String message){
        // create LogEvent instance via it's own
        // constructor

        // push the log Event via eventPublisher

    }

    // Assume magically worker gets to know about
    // which strategy to use

    // While deploying LogFramework
    // we should set FormatStrategy and outputStrategy


    /*If runtime configuration changes are required,
    configuration can be refreshed and Worker dependencies
    can be updated safely.*/

}


class Worker {
    FormatStrategy formatStrategy;
    List<OutputStrategy> outputStrategy;
    EventListener eventListener;
    // Subscribes to kafka partition in cons.

    // Picks LogEvent

    // Calls set formatting Strategy

    // Calls set outputStrategy
}

enum LOG_LEVEL {
    DEBUG,
    WARN,
    ERROR
}

class LogEvent {
    private LOG_LEVEL logLevel;
    private LocalDateTime timeStamp;
    private String message;
}

interface FormatStrategy {
    String getFormattedLog(LOG_LEVEL logLevel, LocalDateTime timeStamp, String message);
}

class standardFormatStrategy implements FormatStrategy {
    public String getFormattedLog(LOG_LEVEL logLevel, LocalDateTime timeStamp, String message){
        return "";
    }
}

interface OutputStrategy {
    void writeTo(String log);
}

class ConsoleOutputStrategy implements  OutputStrategy {
    public void writeTo(String log){
        return;
    }
}

class FileOutputStrategy implements OutputStrategy {
    // File reference will be established
    // in constructor
    public void writeTo(String log){
        return;
    }
}

class DBOutputStrategy implements OutputStrategy {
    // DB instance or connection will be established
    // in constructor
    public void writeTo(String log){
        return;
    }
}

interface EventPublisher {
    boolean publishEvent(LogEvent logEvent);
}

class KafkaEventPublisher implements EventPublisher {
    public boolean publishEvent(LogEvent logEvent){
        // publishes event to kafka
        return true;
    }
}

class APIEventPublisher implements EventPublisher {
    public boolean publishEvent(LogEvent logEvent){
        // publishes event via API POST request
        return true;
    }
}

interface EventListener {
    List<LogEvent> listenEvent();
}

class KafkaEventListener implements EventListener {
    public List<LogEvent> listenEvent(){
        // listens event
        return new ArrayList<>();
    }
}

class APIEventListener implements EventListener {
    public List<LogEvent> listenEvent(){
        // publishes event via API POST request
        return new ArrayList<>();
    }
}