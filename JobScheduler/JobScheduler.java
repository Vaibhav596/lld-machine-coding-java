package parkinglot.codeStructure.JobScheduler;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;
import java.util.concurrent.DelayQueue;
import java.util.concurrent.Delayed;
import java.util.concurrent.TimeUnit;

public class JobScheduler {
    // Orchestrator

    // Does infinite polling
//    PriorityQueue<Job> jobPQ =
//            new PriorityQueue<>(Comparator.comparing(job -> job.localDateTime));

    DelayQueue<Job> jobPQ = new DelayQueue<>();


    Executor executor = new Executor();

    // Gets input from user about job, creates the job via JobFactory,
    // and puts it into the priority queue.
    // "job" here is a temp reference local to this method — not a field
    // on JobScheduler.
    public void submitJob(JOB_TYPE type, int jobId, String jobName, LocalDateTime executionTime) {
        Job job = JobFactory.createJob(type, jobId, jobName, executionTime);
        jobPQ.offer(job);
    }

    // Schedules jobs as per the priority queue: a loop keeps checking whether
    // current time == top of PQ's execution time.
    // On time, dispatches it and calls the executor.
    public void run() {
        while (true) {
            Job nextJob = jobPQ.take();
            executor.executeJob(nextJob);
//            if (!LocalDateTime.now().isBefore(nextJob.localDateTime)) {
//                jobPQ.poll();
//
//            }
        }
    }
}

enum JOB_TYPE {
    ONE_TIME,
    DELAYED,
    RECURRING
}

class JobFactory {
    public static Job createJob(
            JOB_TYPE type,
            int jobId,
            String jobName,
            LocalDateTime executionTime) {

        switch (type) {
            case ONE_TIME:
                return new OneTimeJob();

            case DELAYED:
                return new DelayedJob();

            case RECURRING:
                return new RecurringJob();

            default:
                throw new IllegalArgumentException("Invalid job type");
        }
    }
}

abstract class Job implements Delayed {
    int jobId;
    String jobName;
    JOB_TYPE jobType;
    LocalDateTime localDateTime;

    public abstract void execute();
    @Override
    public long getDelay(TimeUnit unit) {
        long delay = 90; // executionTime - currentTime
        return unit.convert(delay, TimeUnit.MILLISECONDS);
    }

    @Override
    public int compareTo(Delayed other) {
        Job otherJob = (Job) other;
        return this.localDateTime.compareTo(otherJob.localDateTime);
    }
}

class OneTimeJob extends Job {
    public void execute() {
        // run once, no follow-up scheduling
    }
}

class DelayedJob extends Job {
    Duration delay;

    public void execute() {
        // run once after the initial delay has elapsed
    }
}

class RecurringJob extends Job {
    Duration interval;

    public void execute() {
        // run this occurrence, then re-submit with
        // localDateTime advanced by `interval` for the next run
    }
}

class Executor {
    // Use worker pool
    WorkerPool workerPool;

    public void executeJob(Job job){
        // Get worker
        // Choose one worker and execute the job
        Worker worker = workerPool.getFreeWorker();

        // Execute job
        worker.assignJob(job);
        worker.runJob();
    }

}
class WorkerPool {
    List<Worker> workerPool;
    public Worker getFreeWorker(){
        // Get free worker from workerPool and return
        // else create new worker, add it in pool and return it
        return new Worker();
    }
}

class Worker {
    int workerId;
    Job job;
    public void assignJob(Job job){

    }
    public void runJob(){
        job.execute();
    }
}


