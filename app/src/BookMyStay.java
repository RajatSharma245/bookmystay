/**
 * Book My Stay Application
 *
 * Use Case 6: Reservation Confirmation & Room Allocation
 * - FIFO booking processing
 * - Unique room ID assignment
 * - Prevent double booking using Set
 * - Inventory synchronization
 *
 * @author YourName
 * @version 1.0
 */

import java.util.*;

// -------------------- INVENTORY SERVICE --------------------
class RoomInventory {

    private Map<String, Integer> inventory = new HashMap<>();

    public RoomInventory() {
        inventory.put("Single Room", 2);
        inventory.put("Double Room", 1);
        inventory.put("Suite Room", 1);
    }

    public int getAvailability(String roomType) {
        return inventory.getOrDefault(roomType, 0);
    }

    public void decrement(String roomType) {
        inventory.put(roomType, inventory.get(roomType) - 1);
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

    public Reservation(String guestName, String roomType) {
        this.guestName = guestName;
        this.roomType = roomType;
    }

    public String getGuestName() { return guestName; }
    public String getRoomType() { return roomType; }
}

// -------------------- BOOKING QUEUE (FIFO) --------------------
class BookingQueue {

    private Queue<Reservation> queue = new LinkedList<>();

    public void addRequest(Reservation r) {
        queue.offer(r);
        System.out.println("Request added: " + r.getGuestName());
    }

    public Reservation dequeue() {
        return queue.poll();
    }

    public boolean isEmpty() {
        return queue.isEmpty();
    }
}

// -------------------- BOOKING SERVICE --------------------
class BookingService {

    private RoomInventory inventory;

    // Track all allocated room IDs (global uniqueness)
    private Set<String> allocatedRoomIds = new HashSet<>();

    // Track room type -> allocated IDs
    private Map<String, Set<String>> allocations = new HashMap<>();

    public BookingService(RoomInventory inventory) {
        this.inventory = inventory;
    }

    public void processBookings(BookingQueue queue) {

        System.out.println("\n--- Processing Booking Requests ---");

        while (!queue.isEmpty()) {

            Reservation request = queue.dequeue();
            String roomType = request.getRoomType();

            // Step 1: Check availability
            if (inventory.getAvailability(roomType) <= 0) {
                System.out.println("Booking FAILED for " + request.getGuestName()
                        + " (No " + roomType + " available)");
                continue;
            }

            // Step 2: Generate unique room ID
            String roomId = generateRoomId(roomType);

            // Step 3: Ensure uniqueness (Set)
            if (allocatedRoomIds.contains(roomId)) {
                System.out.println("Duplicate Room ID detected. Skipping...");
                continue;
            }

            // Step 4: Atomic allocation
            allocatedRoomIds.add(roomId);
            inventory.decrement(roomType);

            allocations.putIfAbsent(roomType, new HashSet<>());
            allocations.get(roomType).add(roomId);

            // Step 5: Confirm reservation
            System.out.println("Booking CONFIRMED -> Guest: " + request.getGuestName()
                    + " | Room: " + roomType
                    + " | Room ID: " + roomId);
        }
    }

    // Generate unique room ID
    private String generateRoomId(String roomType) {
        return roomType.substring(0, 2).toUpperCase() + "-"
                + UUID.randomUUID().toString().substring(0, 5);
    }

    public void displayAllocations() {
        System.out.println("\n--- Allocated Rooms ---");
        for (Map.Entry<String, Set<String>> entry : allocations.entrySet()) {
            System.out.println(entry.getKey() + " -> " + entry.getValue());
        }
    }
}

// -------------------- MAIN APPLICATION --------------------
public class BookMyStay {

    public static void main(String[] args) {

        System.out.println("===== Book My Stay App =====");

        // Initialize inventory
        RoomInventory inventory = new RoomInventory();

        // Initialize queue
        BookingQueue queue = new BookingQueue();

        // Add booking requests (FIFO)
        queue.addRequest(new Reservation("Alice", "Single Room"));
        queue.addRequest(new Reservation("Bob", "Single Room"));
        queue.addRequest(new Reservation("Charlie", "Single Room")); // Should fail
        queue.addRequest(new Reservation("David", "Suite Room"));

        // Booking service
        BookingService bookingService = new BookingService(inventory);

        // Process bookings
        bookingService.processBookings(queue);

        // Display results
        bookingService.displayAllocations();
        inventory.displayInventory();

        System.out.println("\nAll bookings processed successfully.");
    }
}