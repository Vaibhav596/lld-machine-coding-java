package parkinglot.codeStructure.CabBookingSystem;

public class CabBookingSystem {
    // Perform Lifecycle events

    // Collect enterd information
    // User and Driver information will be setup
    // by Constructor

    // Some properties of ride like user and driver will
    // be first set by constructor
    Ride ride = new Ride();

    // Later driver will be updated

    // User enters pickUp and DropLocation and hits search
    DriverMatchStrategy driverMatchStrategy = new NearestDriverMatchStrategy();
    Driver driver = driverMatchStrategy.findDriver(ride);
    boolean assignedDriver = ride.assignDriver(driver);

    // Update RideStatus

    // After completion, confirm payment.

    // Update RideStatus

    // Generate Invoice/Receipt

}

enum CabType{
    FOUR_SEATER,
    SEVEN_SEATER
}
class Cab {
    String vehicleNum;
    CabType cabType;
    String vehicleName;
}

class Driver {
    String name;
    Cab cab;
}

enum RideState {
    REQUESTED,
    DRIVER_ASSIGNED,
    IN_PROGRESS,
    COMPLETED,
    CANCELLED
}

class Ride {
    User user;
    Driver driver;
    String pickUpLocation;
    String dropLocation;
    RideState rideState;
    PricingStrategy pricingStrategy;
    public synchronized boolean assignDriver(Driver driver){
        if(this.driver != null){
            return false;
        }
        this.driver = driver;
        rideState = RideState.DRIVER_ASSIGNED;
        return true;
    }
}

class User {
    String userName;
}

interface PricingStrategy {
    Double calculatePrice(Ride ride);
}

class TimeBasedPricingStrategy implements PricingStrategy {
    public Double calculatePrice(Ride ride){
        System.out.println("Triggered TimeBasedPricingStrategy");
        return 0.0;
    }
}

class DistanceBasedPricingStrategy implements PricingStrategy {
    public Double calculatePrice(Ride ride){
        System.out.println("Triggered DistanceBasedPricingStrategy");
        return 0.0;
    }
}

interface DriverMatchStrategy {
    Driver findDriver(Ride ride);
}

class NearestDriverMatchStrategy implements DriverMatchStrategy {
    public Driver findDriver(Ride ride){
        System.out.println("Triggered NearestDriverMatchStrategy");
        return new Driver();
    }
}

class HighestRatedDriverMatchStrategy implements DriverMatchStrategy {
    public Driver findDriver(Ride ride){
        System.out.println("Triggered HighestRatedDriverMatchStrategy");
        return new Driver();
    }
}