/**
 * Book My Stay Application
 *
 * Demonstrates Use Case 6:
 * - FIFO booking processing
 * - Room allocation with unique IDs
 * - Prevent double booking using Set
 * - Inventory synchronization
 *
 * @author YourName
 * @version 1.0
 */

import java.util.*;

// -------------------- ROOM DOMAIN --------------------
abstract class Room {
    private String roomType;
    private int beds;
    private double price;

    public Room(String roomType, int beds, double price) {
        this.roomType = roomType;
        this.beds = beds;
        this.price = price;
    }

    public String getRoomType() { return roomType; }
    public int getBeds() { return beds; }
    public double getPrice() { return price; }
}

class SingleRoom extends Room {
    public SingleRoom() { super("Single Room", 1, 2000); }
}

class DoubleRoom extends Room {
    public DoubleRoom() { super("Double Room", 2, 3500); }
}

class SuiteRoom extends Room {
    public SuiteRoom() { super("Suite Room", 3, 6000); }
}

// -------------------- INVENTORY --------------------
class RoomInventory {

    private Map<String, Integer> inventory = new HashMap<>();

    public RoomInventory() {
        inventory.put("Single Room", 2);
        inventory.put("Double Room", 1);
        inventory.put("Suite Room", 1);
    }

    public int getAvailability(String type) {
        return inventory.getOrDefault(type, 0);
    }

    public void reduceRoom(String type) {
        inventory.put(type, inventory.get(type) - 1);
    }

    public void displayInventory() {
        System.out.println("\n--- Current Inventory ---");
        for (String key : inventory.keySet()) {
            System.out.println(key + " : " + inventory.get(key));
        }
    }
}

// -------------------- RESERVATION --------------------
class Reservation {
    private String guestName;
    private String roomType;

    public Reservation(String guestName, String roomType) {
        this.guestName = guestName;
        this.roomType = roomType;
    }

    public String getGuestName() { return guestName; }
    public String getRoomType() { return roomType; }
}

// -------------------- QUEUE --------------------
class BookingQueue {

    private Queue<Reservation> queue = new LinkedList<>();

    public void addRequest(Reservation r) {
        queue.offer(r);
        System.out.println("Request added: " + r.getGuestName());
    }

    public Reservation getNext() {
        return queue.poll(); // FIFO
    }

    public boolean isEmpty() {
        return queue.isEmpty();
    }
}

// -------------------- BOOKING SERVICE --------------------
class BookingService {

    private RoomInventory inventory;

    // Track allocated IDs globally (no duplicates)
    private Set<String> allocatedRoomIds = new HashSet<>();

    // Map room type -> allocated IDs
    private Map<String, Set<String>> roomAllocations = new HashMap<>();

    public BookingService(RoomInventory inventory) {
        this.inventory = inventory;
    }

    public void processBookings(BookingQueue queue) {

        System.out.println("\n--- Processing Bookings ---");

        while (!queue.isEmpty()) {

            Reservation req = queue.getNext();
            String type = req.getRoomType();

            // Check availability
            if (inventory.getAvailability(type) <= 0) {
                System.out.println("Booking FAILED for " + req.getGuestName() +
                        " (No rooms available)");
                continue;
            }

            // Generate unique room ID
            String roomId = generateRoomId(type);

            // Ensure uniqueness using Set
            if (allocatedRoomIds.contains(roomId)) {
                System.out.println("Duplicate ID detected! Skipping...");
                continue;
            }

            // Atomic allocation
            allocatedRoomIds.add(roomId);
            inventory.reduceRoom(type);

            roomAllocations.putIfAbsent(type, new HashSet<>());
            roomAllocations.get(type).add(roomId);

            // Confirmation
            System.out.println("Booking CONFIRMED for " + req.getGuestName() +
                    " | Room Type: " + type +
                    " | Room ID: " + roomId);
        }
    }

    // Simple ID generator
    private String generateRoomId(String type) {
        return type.substring(0, 2).toUpperCase() + "-" + UUID.randomUUID().toString().substring(0, 4);
    }

    public void displayAllocations() {
        System.out.println("\n--- Allocated Rooms ---");

        for (String type : roomAllocations.keySet()) {
            System.out.println(type + " -> " + roomAllocations.get(type));
        }
    }
}

// -------------------- MAIN --------------------
public class BookMyStay {

    public static void main(String[] args) {

        System.out.println("===== Book My Stay App =====");

        // Inventory
        RoomInventory inventory = new RoomInventory();

        // Queue (FIFO)
        BookingQueue queue = new BookingQueue();

        // Add requests
        queue.addRequest(new Reservation("Alice", "Single Room"));
        queue.addRequest(new Reservation("Bob", "Single Room"));
        queue.addRequest(new Reservation("Charlie", "Single Room")); // Should fail
        queue.addRequest(new Reservation("David", "Suite Room"));

        // Booking Service
        BookingService service = new BookingService(inventory);

        // Process bookings
        service.processBookings(queue);

        // Display results
        service.displayAllocations();
        inventory.displayInventory();

        System.out.println("\nAll bookings processed safely.");
    }
}