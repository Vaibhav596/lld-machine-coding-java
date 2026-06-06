//package parkinglot.machinecoding;
//
//import java.util.*;
//
//enum LIFT_STATE{
//    UP,
//    DOWN,
//    IDLE
//}
//enum DIRECTION{
//    U,
//    D,
//    I
//}
//class Lift{
//    int currFloor;
//    LIFT_STATE state;
//    DIRECTION committedDirection;
//    Set<Integer> requestFloors;
//    Lift(int cF, LIFT_STATE st, DIRECTION cD, Set<Integer> reqFloors){
//        currFloor = cF;
//        state = st;
//        committedDirection = cD;
//        requestFloors = reqFloors;
//    }
//}
//public class Elevator {
//
//    int numFloors;
//    int numLifts;
//    int capacity;
//    List<Lift> liftList;
//
//    void init(int floors, int lifts, int capacity){
//        numFloors = floors;
//        numLifts = lifts;
//        this.capacity = capacity;
//        liftList = new ArrayList<>();
//        for(int i = 0;i<numLifts;i++){
//            liftList.add(new Lift(0, LIFT_STATE.IDLE, DIRECTION.I, new LinkedHashSet<>()));
//        }
//    }
//
//    boolean isLiftEligible(Lift lift, int floor, char direction){
//        if(lift.state == LIFT_STATE.IDLE){
//            return true;
//        }
////        boolean dirMatch = false;
////        DIRECTION reqDir = 'I';
////        if(direction == 'U'){
////            reqDir  = DIRECTION.U;
////        }
////        if(direction == 'D'){
////            reqDir = DIRECTION.D;
////        }
////        if(lift.committedDirection == reqDir){
////            dirMatch = true;
////        }
//
//        int topCommittedFloor = Integer.MIN_VALUE;
//        int bottomCommittedFloor = Integer.MAX_VALUE;
//        if(lift.requestFloors.size() != 0){
//            for(int reqFloor: lift.requestFloors.stream().toList()) {
//                if(bottomCommittedFloor < reqFloor){
//                    bottomCommittedFloor = reqFloor;
//                }
//                if(topCommittedFloor > reqFloor) {
//                    topCommittedFloor = reqFloor;
//                }
//            }
//        }
//        if(bottomCommittedFloor == Integer.MIN_VALUE){
//            bottomCommittedFloor = 0;
//        }
//
//        if(lift.committedDirection == DIRECTION.U && (floor >= lift.currFloor && floor <= topCommittedFloor)){
//            return true;
//        }
//
//        if(lift.committedDirection == DIRECTION.D && (floor <= lift.currFloor && floor >= bottomCommittedFloor)){
//            return true;
//        }
//        return false;
//    }
//
//    int requestLift(int floor, char direction){
//        int liftIndex = -1;
//        int minDistance = Integer.MAX_VALUE;
//        for(int i = 0;i<liftList.size();i++){
//            Lift lift = liftList.get(i);
//            boolean isEligible = isLiftEligible(lift, floor, direction);
//            if(Math.abs(floor - lift.currFloor) < minDistance){
//                minDistance = Math.abs(floor - lift.currFloor);
//                liftIndex = i;
//            }
//        }
//        return liftIndex;
//    }
//
//    void pressFloor(int liftIndex, int destinationFloor){
//        liftList.get(liftIndex).requestFloors.add(destinationFloor);
//    }
//
//    void tick(){
//        for(int i = 0;i<liftList.size();i++){
//            Lift lift = liftList.get(i);
//            if(lift.requestFloors.size() == 0){
//                lift.state = LIFT_STATE.IDLE;
//                lift.committedDirection = DIRECTION.I;
//                continue;
//            }else {
//                DIRECTION currDirection = DIRECTION.I;
//                int length = (int)lift.requestFloors.toArray().length;
//                if(lift.currFloor < (int)lift.requestFloors.toArray()[0]){
//                    currDirection = DIRECTION.U;
//                    lift.currFloor++;
//                    lift.state = LIFT_STATE.UP;
//                } else if(lift.currFloor > (int)lift.requestFloors.toArray()[length-1]){
//                    currDirection = DIRECTION.D;
//                    lift.currFloor--;
//                    lift.state = LIFT_STATE.DOWN;
//                } else{
//                    if (!lift.requestFloors.isEmpty()) {
//                        Iterator<String> iterator = lift.requestFloors.iterator();
//
//                        iterator.next();     // Move to the first element ("Apple")
//                        iterator.remove();   // Safely remove it from the set
//                    }
//                    if (!lift.requestFloors.isEmpty()) {
//                        currDirection = DIRECTION.I;
//                        length = (int)lift.requestFloors.toArray().length;
//                        if(lift.currFloor < (int)lift.requestFloors.toArray()[0]){
//                            currDirection = DIRECTION.U;
//                            lift.state = LIFT_STATE.UP;
//                            lift.currFloor++;
//                        } else if(lift.currFloor > (int)lift.requestFloors.toArray()[length-1]){
//                            currDirection = DIRECTION.D;
//                            lift.state = LIFT_STATE.DOWN;
//                            lift.currFloor--;
//                        }
//
//                    }else{
//                        lift.state = LIFT_STATE.IDLE;
//                        lift.committedDirection = DIRECTION.I;
//                    }
//                }
//            }
//
//        }
//    }
//
//    String getState(int liftIndex){
//        if (liftList.get(liftIndex).state == LIFT_STATE.IDLE){
//            return "IDLE";
//        }
//        return liftList.get(liftIndex).state == LIFT_STATE.UP ? "UP" : "DOWN";
//    }
//
//}

































package parkinglot.machinecoding;

import java.util.*;

/*
 * ELEVATOR SYSTEM — corrected version.
 * Every FIX is marked with  // FIX(n):  referencing the original bug.
 * Study the comments — this is a learning artifact, not just an answer.
 */

enum LiftState {
    UP, DOWN, IDLE
}

// FIX(4/5): we no longer need a separate DIRECTION enum that drifts out of sync
// with LiftState. committedDirection IS a LiftState (UP/DOWN/IDLE). One source of truth.

class Lift {
    int currFloor;
    LiftState state;              // physical movement this tick (UP/DOWN/IDLE)
    LiftState committedDirection; // FIX(5): the sweep the lift is committed to. Was never set before.

    // FIX(7): TreeSet, not LinkedHashSet.
    // TreeSet keeps floors SORTED, so first() = lowest target, last() = highest target.
    // The old code used LinkedHashSet + toArray()[0], which gave the first *inserted*
    // floor, not the lowest — breaking every up/down decision.
    TreeSet<Integer> requestFloors;

    int passengers;               // FIX(6): track people inside. Was completely missing.

    Lift() {
        this.currFloor = 0;
        this.state = LiftState.IDLE;
        this.committedDirection = LiftState.IDLE;
        this.requestFloors = new TreeSet<>();
        this.passengers = 0;
    }
}

public class Elevator {

    int numFloors;
    int numLifts;
    int capacity;
    List<Lift> liftList;

    String init(int floors, int lifts, int capacity) {
        // FIX: validate config and return the spec's strings.
        if (floors < 2 || lifts < 1 || capacity < 1) {
            return "INVALID_CONFIG";
        }
        this.numFloors = floors;
        this.numLifts = lifts;
        this.capacity = capacity;
        this.liftList = new ArrayList<>();
        for (int i = 0; i < numLifts; i++) {
            liftList.add(new Lift());
        }
        return "INITIALIZED";
    }

    /*
     * Eligibility — your two-check approach, now with CORRECT bounds.
     * check 1: direction match (or IDLE)
     * check 2: reqFloor within the lift's live sweep window
     */
    private boolean isLiftEligible(Lift lift, int floor, char direction) {
        // IDLE lift can commit to anything — always eligible.  (this part was already right)
        if (lift.state == LiftState.IDLE) {
            return true;
        }

        // FIX(3): direction match was COMMENTED OUT in the original. Without it a DOWN
        // request could be served by an UP-committed lift. Re-added and simplified.
        LiftState reqDir = (direction == 'U') ? LiftState.UP : LiftState.DOWN;
        if (lift.committedDirection != reqDir) {
            return false;
        }

        // FIX(2): top/bottom were INVERTED in the original.
        // It initialised top=MIN_VALUE, bottom=MAX_VALUE and then used backwards
        // comparisons, so neither ever updated correctly.
        // With a TreeSet this is now trivial and correct:
        int topCommittedFloor = lift.requestFloors.last();    // highest target
        int bottomCommittedFloor = lift.requestFloors.first(); // lowest target

        // UP sweep window: from where it is now, up to its highest target.
        // (cannot serve floors below current — already passed them)
        if (lift.committedDirection == LiftState.UP) {
            return floor >= lift.currFloor && floor <= topCommittedFloor;
        }

        // DOWN sweep window: from its lowest target, up to where it is now.
        if (lift.committedDirection == LiftState.DOWN) {
            return floor <= lift.currFloor && floor >= bottomCommittedFloor;
        }

        return false;
    }

    int requestLift(int floor, char direction) {
        // validate inputs
        if (floor < 0 || floor >= numFloors) return -1;
        if (direction != 'U' && direction != 'D') return -1;

        int liftIndex = -1;
        int minDistance = Integer.MAX_VALUE;

        for (int i = 0; i < liftList.size(); i++) {
            Lift lift = liftList.get(i);
            boolean isEligible = isLiftEligible(lift, floor, direction);

            // FIX(1): THE BIG ONE. The original computed isEligible then IGNORED it,
            // comparing every lift on distance alone. Now we gate on eligibility first.
            if (isEligible) {
                int distance = Math.abs(floor - lift.currFloor);
                if (distance < minDistance) {   // tie → smaller index kept (we use strict <)
                    minDistance = distance;
                    liftIndex = i;
                }
            }
        }

        // commit the chosen lift to this request
        if (liftIndex != -1) {
            Lift chosen = liftList.get(liftIndex);
            chosen.requestFloors.add(floor);
            // FIX(5): actually SET committedDirection (was never assigned before).
            if (chosen.committedDirection == LiftState.IDLE) {
                chosen.committedDirection = (direction == 'U') ? LiftState.UP : LiftState.DOWN;
            }
        }
        return liftIndex;
    }

    void pressFloor(int liftIndex, int destinationFloor) {
        Lift lift = liftList.get(liftIndex);
        lift.requestFloors.add(destinationFloor);
        lift.passengers++;   // FIX(6): a passenger boarded and selected a floor.

        // if lift had no committed direction yet, commit based on this destination
        if (lift.committedDirection == LiftState.IDLE) {
            lift.committedDirection =
                    destinationFloor > lift.currFloor ? LiftState.UP : LiftState.DOWN;
        }
    }

    void tick() {
        for (Lift lift : liftList) {
            // No work → go idle and clear commitment.
            if (lift.requestFloors.isEmpty()) {
                lift.state = LiftState.IDLE;
                lift.committedDirection = LiftState.IDLE;
                continue;
            }

            // FIX(7): with a TreeSet we get the next target cleanly by direction,
            // instead of the buggy toArray()[0] / [length-1] insertion-order logic.
            int nextTarget;
            if (lift.committedDirection == LiftState.UP) {
                // next target at or above current floor
                nextTarget = lift.requestFloors.ceiling(lift.currFloor) != null
                        ? lift.requestFloors.ceiling(lift.currFloor)
                        : lift.requestFloors.last();
            } else { // DOWN
                nextTarget = lift.requestFloors.floor(lift.currFloor) != null
                        ? lift.requestFloors.floor(lift.currFloor)
                        : lift.requestFloors.first();
            }

            if (lift.currFloor < nextTarget) {
                lift.currFloor++;
                lift.state = LiftState.UP;
            } else if (lift.currFloor > nextTarget) {
                lift.currFloor--;
                lift.state = LiftState.DOWN;
            }

            // Arrived at a target floor → stop (0 ticks), unload/serve it.
            if (lift.requestFloors.contains(lift.currFloor)) {
                lift.requestFloors.remove(lift.currFloor);
                if (lift.passengers > 0) lift.passengers--; // someone got off

                // no more work → become idle
                if (lift.requestFloors.isEmpty()) {
                    lift.state = LiftState.IDLE;
                    lift.committedDirection = LiftState.IDLE;
                }
            }
        }
    }

    String getState(int liftIndex) {
        if (liftIndex < 0 || liftIndex >= liftList.size()) {
            return "INVALID_LIFT";   // FIX: bounds check + spec string
        }
        Lift lift = liftList.get(liftIndex);

        // FIX(4): return the REQUIRED format "<floor>-<dir>-<count>",
        // not "UP"/"DOWN"/"IDLE". dir is U/D/I, count = passengers.
        char dir;
        switch (lift.state) {
            case UP:   dir = 'U'; break;
            case DOWN: dir = 'D'; break;
            default:   dir = 'I';
        }
        return lift.currFloor + "-" + dir + "-" + lift.passengers;
    }

    /* ----------------------------------------------------------
     * Quick self-test of Example 1 from the spec.
     * Always dry-run your OWN examples before saying "done" —
     * that habit would have caught FIX(1) immediately.
     * ---------------------------------------------------------- */
    public static void main(String[] args) {
        Elevator e = new Elevator();
        System.out.println(e.init(6, 2, 4));   // INITIALIZED
        System.out.println(e.requestLift(0, 'U')); // 0
        e.pressFloor(0, 3);
        e.tick();
        System.out.println(e.getState(0));     // 1-U-1
        e.tick();
        e.tick();
        System.out.println(e.getState(0));     // 3-I-0
    }
}