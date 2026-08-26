package parkinglot.codeStructure.ParkingLot;

import java.util.*;
import java.util.concurrent.locks.ReentrantLock;

// ─── Enums ─────────────────────────────────────────

enum VehicleType  { BIKE, CAR, TRUCK, EV }
enum SpotType     { SMALL, MEDIUM, LARGE, EV }
enum SpotStatus   { FREE, OCCUPIED }
enum TicketStatus { ACTIVE, PAID }

// ─── Data Classes ──────────────────────────────────

class Vehicle {
    int id;
    String vehicleNum;
    VehicleType type;
}

class Spot {
    int id;
    SpotType spotType;
    SpotStatus status;
    int floorNumber;

    boolean isAvailable() {
        return status == SpotStatus.FREE;
    }
}

class Floor {
    int floorNumber;
    List<Spot> spots;
}

class Ticket {
    int id;
    Vehicle vehicle;
    Spot spot;
    Date entryTime;
    Date exitTime;
    TicketStatus status;

    long getDurationMinutes() {
        Date end = exitTime != null ? exitTime : new Date();
        return (end.getTime() - entryTime.getTime()) / 60000;
    }
}

class Receipt {
    int id;
    Ticket ticket;
    double fare;
    Date paymentTime;
}

// ─── Payment ───────────────────────────────────────

class Payment {
    boolean processPayment(double amount) {
        return true; // 3rd party call
    }
}

// ─── Root Entity ───────────────────────────────────

class ParkingLot {
    int id;
    String name;
    List<Floor> floors;

    List<Spot> getAvailableSpots(VehicleType type) {
        return new ArrayList<>(); // impl omitted
    }
}

// ─── Interfaces ────────────────────────────────────

interface SpotAllocationStrategy {
    Spot allocate(List<Spot> availableSpots);
}

interface FareCalculationStrategy {
    double calculateFare(VehicleType type, long durationMinutes);
}

// ─── Implementations ───────────────────────────────

class NearestFirstStrategy implements SpotAllocationStrategy {
    public Spot allocate(List<Spot> availableSpots) {
        return availableSpots.getFirst();
    }
}

class RandomStrategy implements SpotAllocationStrategy {
    public Spot allocate(List<Spot> availableSpots) {
        return availableSpots.get(new Random().nextInt(availableSpots.size()));
    }
}

class HourlyFareStrategy implements FareCalculationStrategy {
    public double calculateFare(VehicleType type, long durationMinutes) {
        return 0.0; // impl omitted
    }
}

class FlatFareStrategy implements FareCalculationStrategy {
    public double calculateFare(VehicleType type, long durationMinutes) {
        return 0.0; // impl omitted
    }
}

// ─── Orchestrator (Thread-Safe) ────────────────────

class ParkingLotManager {
    private static ParkingLotManager instance;

    private final ParkingLot lot;
    private final SpotAllocationStrategy allocationStrategy;
    private final FareCalculationStrategy fareStrategy;
    private final Payment payment;
    private final ReentrantLock lock = new ReentrantLock();  // ← added

    private ParkingLotManager(ParkingLot lot,
                              SpotAllocationStrategy allocationStrategy,
                              FareCalculationStrategy fareStrategy) {
        this.lot = lot;
        this.allocationStrategy = allocationStrategy;
        this.fareStrategy = fareStrategy;
        this.payment = new Payment();
    }

    static ParkingLotManager getInstance(ParkingLot lot,
                                         SpotAllocationStrategy allocationStrategy,
                                         FareCalculationStrategy fareStrategy) {
        if (instance == null)
            instance = new ParkingLotManager(lot, allocationStrategy, fareStrategy);
        return instance;
    }

    // ── Entry flow ──
    Ticket parkVehicle(Vehicle vehicle) {
        lock.lock();                                          // ← lock
        try {
            List<Spot> available = lot.getAvailableSpots(vehicle.type);
            if (available.isEmpty())
                throw new RuntimeException("No spots available");
            Spot spot = allocationStrategy.allocate(available);
            spot.status = SpotStatus.OCCUPIED;
            return generateTicket(vehicle, spot);
        } finally {
            lock.unlock();                                    // ← always unlock
        }
    }

    // ── Exit flow ──
    Receipt unparkVehicle(Ticket ticket) {
        lock.lock();                                          // ← lock
        try {
            ticket.exitTime = new Date();
            double fare = fareStrategy.calculateFare(
                    ticket.vehicle.type,
                    ticket.getDurationMinutes()
            );
            payment.processPayment(fare);
            ticket.spot.status = SpotStatus.FREE;
            ticket.status = TicketStatus.PAID;
            return generateReceipt(ticket, fare);
        } finally {
            lock.unlock();                                    // ← always unlock
        }
    }

    private Ticket generateTicket(Vehicle vehicle, Spot spot) {
        Ticket t = new Ticket();
        t.vehicle = vehicle;
        t.spot = spot;
        t.entryTime = new Date();
        t.status = TicketStatus.ACTIVE;
        return t;
    }

    private Receipt generateReceipt(Ticket ticket, double fare) {
        Receipt r = new Receipt();
        r.ticket = ticket;
        r.fare = fare;
        r.paymentTime = new Date();
        return r;
    }
}