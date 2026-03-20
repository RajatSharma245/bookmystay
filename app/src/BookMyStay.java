/**
 * Book My Stay Application
 *
 * Use Case 10: Booking Cancellation & Inventory Rollback
 * - Cancel confirmed bookings safely
 * - Restore inventory and allocated room IDs
 * - Maintain booking history and prevent invalid cancellations
 *
 * Author: YourName
 * Version: 1.0
 */

import java.util.*;

// -------------------- INVENTORY --------------------
class RoomInventory {

    private Map<String, Integer> inventory = new HashMap<>();

    public RoomInventory() {
        inventory.put("Single Room", 2);
        inventory.put("Double Room", 1);
        inventory.put("Suite Room", 1);
    }

    public void increment(String roomType) {
        inventory.put(roomType, inventory.getOrDefault(roomType, 0) + 1);
    }

    public void decrement(String roomType) {
        inventory.put(roomType, inventory.getOrDefault(roomType, 0) - 1);
    }

    public int getAvailability(String roomType) {
        return inventory.getOrDefault(roomType, 0);
    }

    public void displayInventory() {
        System.out.println("\n--- Inventory Status ---");
        for (Map.Entry<String, Integer> entry : inventory.entrySet()) {
            System.out.println(entry.getKey() + " : " + entry.getValue());
        }
    }
}

// -------------------- RESERVATION --------------------
class Reservation {
    private String guestName;
    private String roomType;
    private String roomId;

    public Reservation(String guestName, String roomType, String roomId) {
        this.guestName = guestName;
        this.roomType = roomType;
        this.roomId = roomId;
    }

    public String getGuestName() { return guestName; }
    public String getRoomType() { return roomType; }
    public String getRoomId() { return roomId; }
}

// -------------------- BOOKING SERVICE --------------------
class BookingService {

    private RoomInventory inventory;
    private Map<String, Reservation> confirmedBookings = new HashMap<>();
    private Stack<String> rollbackStack = new Stack<>();

    public BookingService(RoomInventory inventory) {
        this.inventory = inventory;
    }

    // Confirm a booking
    public Reservation confirmBooking(String guestName, String roomType) {

        if (inventory.getAvailability(roomType) <= 0) {
            System.out.println("Booking FAILED for " + guestName + ": No rooms available");
            return null;
        }

        // Generate unique room ID
        String roomId = roomType.substring(0, 2).toUpperCase() + "-"
                + UUID.randomUUID().toString().substring(0, 4);

        // Update inventory and track booking
        inventory.decrement(roomType);
        Reservation res = new Reservation(guestName, roomType, roomId);
        confirmedBookings.put(roomId, res);

        // Track for rollback
        rollbackStack.push(roomId);

        System.out.println("Booking CONFIRMED -> " + guestName
                + " | " + roomType + " | Room ID: " + roomId);

        return res;
    }

    // Cancel booking by Room ID
    public void cancelBooking(String roomId) {

        if (!confirmedBookings.containsKey(roomId)) {
            System.out.println("Cancellation FAILED: No booking found with Room ID " + roomId);
            return;
        }

        Reservation res = confirmedBookings.get(roomId);

        // Rollback: remove booking, restore inventory
        confirmedBookings.remove(roomId);
        inventory.increment(res.getRoomType());

        // Remove from rollback stack safely
        rollbackStack.remove(roomId);

        System.out.println("Booking CANCELLED -> " + res.getGuestName()
                + " | " + res.getRoomType() + " | Room ID: " + roomId);
    }

    public void displayConfirmedBookings() {
        System.out.println("\n--- Confirmed Bookings ---");
        if (confirmedBookings.isEmpty()) {
            System.out.println("No confirmed bookings.");
            return;
        }
        for (Reservation res : confirmedBookings.values()) {
            System.out.println(res.getGuestName() + " | "
                    + res.getRoomType() + " | Room ID: " + res.getRoomId());
        }
    }
}

// -------------------- MAIN --------------------
public class BookMyStay {

    public static void main(String[] args) {

        System.out.println("===== Book My Stay App =====");

        RoomInventory inventory = new RoomInventory();
        BookingService bookingService = new BookingService(inventory);

        // Step 1: Confirm bookings
        Reservation r1 = bookingService.confirmBooking("Alice", "Single Room");
        Reservation r2 = bookingService.confirmBooking("Bob", "Double Room");
        Reservation r3 = bookingService.confirmBooking("Charlie", "Suite Room");

        bookingService.displayConfirmedBookings();
        inventory.displayInventory();

        // Step 2: Cancel a booking
        if (r2 != null) bookingService.cancelBooking(r2.getRoomId());

        // Step 3: Attempt invalid cancellation
        bookingService.cancelBooking("XX-1234"); // Non-existent room ID

        bookingService.displayConfirmedBookings();
        inventory.displayInventory();
    }
}