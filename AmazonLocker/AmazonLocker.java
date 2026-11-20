import java.util.*;

enum Size {
    SMALL, MEDIUM, LARGE
}

enum CompartmentStatus {
    AVAILABLE, OCCUPIED
}

// Entity
class User {
    private String userId;
}

// Entity
class LockerPackage {
    private String packageBarcode;  // Existing shipping barcode
    private Size size;
    private User customer;
    private PickupCredential pickupCredential;
}

// Entity
class PickupCredential {
    private String pinCode;
    private String barcodeValue;   // Customer's pickup QR/barcode
}

// Entity
class Compartment {
    private String compartmentId;
    private Size size;
    private CompartmentStatus status;
    private LockerPackage currentPackage;

    void assignPackage(LockerPackage pkg) {
        // Mark occupied and assign package
    }

    void releasePackage() {
        // Remove package and mark available
    }
}

// Entity
class Locker {
    private String lockerId;
    private List<Compartment> compartments;
}

// Strategy
interface CompartmentAllocationStrategy {
    Compartment findCompartment(Locker locker, LockerPackage pkg);
}

// Representative strategy
class FirstFitAllocationStrategy implements CompartmentAllocationStrategy {
    public Compartment findCompartment(Locker locker, LockerPackage pkg) {
        return null; // Allocation logic omitted
    }
}

// Generator
class PickupCredentialGenerator {
    PickupCredential generate() {
        return null; // Generate unique PIN and barcode credential
    }
}

// Orchestrator
class AmazonLockerManager {

    private Map<String, Locker> lockers;

    // Both PIN and pickup barcode map to the same compartment
    private Map<String, Compartment> credentialToCompartment;

    private CompartmentAllocationStrategy allocationStrategy;
    private PickupCredentialGenerator credentialGenerator;

    void depositPackage(Locker locker, LockerPackage pkg) {
        // 1. Find compatible available compartment
        // 2. Generate pickup credentials
        // 3. Assign package to compartment
        // 4. Map PIN and barcode to compartment
        // 5. Notify customer
        // Allocation and assignment must be atomic
    }

    boolean pickupPackage(String credential) {
        // 1. Find compartment using PIN or barcode
        // 2. Validate credential
        // 3. Open compartment
        // 4. Release package and compartment
        return false;
    }
}