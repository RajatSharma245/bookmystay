/**
 * Book My Stay Application
 *
 * Use Case 11: Concurrent Booking Simulation (Thread Safety)
 * - Multiple guests submit booking requests concurrently
 * - Thread-safe booking queue and inventory updates
 * - Prevents double allocation and inconsistent state
 *
 * Author: YourName
 * Version: 1.0
 */

import java.util.*;
import java.util.concurrent.*;

// -------------------- THREAD-SAFE INVENTORY --------------------
class RoomInventory {

    private final Map<String, Integer> inventory = new HashMap<>();

    public RoomInventory() {
        inventory.put("Single Room", 2);
        inventory.put("Double Room", 1);
        inventory.put("Suite Room", 1);
    }

    // Synchronized decrement to ensure thread safety
    public synchronized boolean allocate(String roomType) {
        int available = inventory.getOrDefault(roomType, 0);
        if (available > 0) {
            inventory.put(roomType, available - 1);
            return true;
        }
        return false;
    }

    // Synchronized increment for rollback or cancellation
    public synchronized void release(String roomType) {
        inventory.put(roomType, inventory.getOrDefault(roomType, 0) + 1);
    }

    public synchronized void displayInventory() {
        System.out.println("\n--- Inventory Status ---");
        inventory.forEach((type, count) -> System.out.println(type + ": " + count));
    }
}

// -------------------- RESERVATION --------------------
class Reservation {
    private String guestName;
    private String roomType;
    private String roomId;

    public Reservation(String guestName, String roomType) {
        this.guestName = guestName;
        this.roomType = roomType;
    }

    public String getGuestName() { return guestName; }
    public String getRoomType() { return roomType; }
    public void setRoomId(String roomId) { this.roomId = roomId; }
    public String getRoomId() { return roomId; }
}

// -------------------- BOOKING SERVICE --------------------
class BookingService {

    private final RoomInventory inventory;
    private final Set<String> allocatedRoomIds = ConcurrentHashMap.newKeySet();

    public BookingService(RoomInventory inventory) {
        this.inventory = inventory;
    }

    public void processBooking(Reservation reservation) {

        synchronized (this) {
            // Attempt to allocate room
            if (!inventory.allocate(reservation.getRoomType())) {
                System.out.println("Booking FAILED for " + reservation.getGuestName()
                        + ": No rooms available for " + reservation.getRoomType());
                return;
            }

            // Generate unique room ID
            String roomId = reservation.getRoomType().substring(0, 2).toUpperCase() + "-"
                    + UUID.randomUUID().toString().substring(0, 4);

            if (allocatedRoomIds.contains(roomId)) {
                System.out.println("Booking FAILED: Duplicate Room ID detected");
                inventory.release(reservation.getRoomType());
                return;
            }

            allocatedRoomIds.add(roomId);
            reservation.setRoomId(roomId);

            System.out.println("Booking CONFIRMED -> " + reservation.getGuestName()
                    + " | " + reservation.getRoomType() + " | Room ID: " + roomId);
        }
    }
}

// -------------------- MAIN --------------------
public class BookMyStay {

    public static void main(String[] args) throws InterruptedException {

        System.out.println("===== Book My Stay App: Concurrent Booking Simulation =====");

        RoomInventory inventory = new RoomInventory();
        BookingService bookingService = new BookingService(inventory);

        // Simulate multiple guests submitting booking requests concurrently
        List<Reservation> reservations = Arrays.asList(
                new Reservation("Alice", "Single Room"),
                new Reservation("Bob", "Single Room"),
                new Reservation("Charlie", "Double Room"),
                new Reservation("David", "Suite Room"),
                new Reservation("Eve", "Single Room") // Overbooking case
        );

        ExecutorService executor = Executors.newFixedThreadPool(3);

        for (Reservation res : reservations) {
            executor.submit(() -> bookingService.processBooking(res));
        }

        // Shutdown executor and wait for threads to finish
        executor.shutdown();
        executor.awaitTermination(5, TimeUnit.SECONDS);

        inventory.displayInventory();
        System.out.println("\nAll concurrent bookings processed safely.");
    }
}