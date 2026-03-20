/**
 * Book My Stay Application
 *
 * Use Case 12: Data Persistence & System Recovery
 * - Persist inventory and booking state to a file
 * - Restore system state on startup
 *
 * Author: YourName
 * Version: 1.0
 */

import java.io.*;
import java.util.*;

// -------------------- ROOM INVENTORY --------------------
class RoomInventory implements Serializable {

    private static final long serialVersionUID = 1L;
    private Map<String, Integer> inventory = new HashMap<>();

    public RoomInventory() {
        inventory.put("Single Room", 2);
        inventory.put("Double Room", 1);
        inventory.put("Suite Room", 1);
    }

    public boolean allocate(String roomType) {
        int available = inventory.getOrDefault(roomType, 0);
        if (available > 0) {
            inventory.put(roomType, available - 1);
            return true;
        }
        return false;
    }

    public void release(String roomType) {
        inventory.put(roomType, inventory.getOrDefault(roomType, 0) + 1);
    }

    public void displayInventory() {
        System.out.println("\n--- Inventory Status ---");
        inventory.forEach((type, count) -> System.out.println(type + ": " + count));
    }
}

// -------------------- RESERVATION --------------------
class Reservation implements Serializable {

    private static final long serialVersionUID = 1L;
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

    @Override
    public String toString() {
        return guestName + " | " + roomType + " | Room ID: " + roomId;
    }
}

// -------------------- BOOKING SERVICE --------------------
class BookingService implements Serializable {

    private static final long serialVersionUID = 1L;
    private RoomInventory inventory;
    private Map<String, Reservation> confirmedBookings = new HashMap<>();

    public BookingService(RoomInventory inventory) {
        this.inventory = inventory;
    }

    public Reservation confirmBooking(String guestName, String roomType) {
        if (!inventory.allocate(roomType)) {
            System.out.println("Booking FAILED for " + guestName + ": No rooms available");
            return null;
        }

        String roomId = roomType.substring(0, 2).toUpperCase() + "-"
                + UUID.randomUUID().toString().substring(0, 4);
        Reservation res = new Reservation(guestName, roomType, roomId);
        confirmedBookings.put(roomId, res);

        System.out.println("Booking CONFIRMED -> " + res);
        return res;
    }

    public void cancelBooking(String roomId) {
        Reservation res = confirmedBookings.remove(roomId);
        if (res != null) {
            inventory.release(res.getRoomType());
            System.out.println("Booking CANCELLED -> " + res);
        } else {
            System.out.println("Cancellation FAILED: No booking found for Room ID " + roomId);
        }
    }

    public void displayConfirmedBookings() {
        System.out.println("\n--- Confirmed Bookings ---");
        if (confirmedBookings.isEmpty()) {
            System.out.println("No confirmed bookings.");
        } else {
            confirmedBookings.values().forEach(System.out::println);
        }
    }

    // -------------------- PERSISTENCE --------------------
    public void saveState(String filename) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(this);
            System.out.println("\nSystem state saved to " + filename);
        } catch (IOException e) {
            System.out.println("Error saving system state: " + e.getMessage());
        }
    }

    public static BookingService loadState(String filename) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
            BookingService service = (BookingService) ois.readObject();
            System.out.println("\nSystem state loaded from " + filename);
            return service;
        } catch (FileNotFoundException e) {
            System.out.println("Persistence file not found, starting fresh system.");
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error loading system state: " + e.getMessage());
        }
        return null;
    }
}

// -------------------- MAIN --------------------
public class BookMyStay {

    public static void main(String[] args) {

        System.out.println("===== Book My Stay App: Data Persistence & Recovery =====");

        String persistenceFile = "booking_state.ser";

        // Try to load previous system state
        BookingService bookingService = BookingService.loadState(persistenceFile);
        RoomInventory inventory;
        if (bookingService == null) {
            inventory = new RoomInventory();
            bookingService = new BookingService(inventory);
        } else {
            inventory = bookingService.inventory;
        }

        // Example bookings
        Reservation r1 = bookingService.confirmBooking("Alice", "Single Room");
        Reservation r2 = bookingService.confirmBooking("Bob", "Double Room");

        bookingService.displayConfirmedBookings();
        inventory.displayInventory();

        // Save system state
        bookingService.saveState(persistenceFile);

        // Simulate system restart by loading again
        BookingService restoredService = BookingService.loadState(persistenceFile);
        if (restoredService != null) {
            restoredService.displayConfirmedBookings();
            restoredService.inventory.displayInventory();
        }
    }
}