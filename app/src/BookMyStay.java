/**
 * Book My Stay Application
 *
 * Use Case 9: Error Handling & Validation
 * - Input validation
 * - Custom exceptions
 * - Fail-fast design
 * - Prevent invalid system state
 *
 * @author YourName
 * @version 1.0
 */

import java.util.*;

// -------------------- CUSTOM EXCEPTION --------------------
class InvalidBookingException extends Exception {
    public InvalidBookingException(String message) {
        super(message);
    }
}

// -------------------- INVENTORY --------------------
class RoomInventory {

    private Map<String, Integer> inventory = new HashMap<>();

    public RoomInventory() {
        inventory.put("Single Room", 2);
        inventory.put("Double Room", 1);
        inventory.put("Suite Room", 1);
    }

    public boolean isValidRoomType(String type) {
        return inventory.containsKey(type);
    }

    public int getAvailability(String type) {
        return inventory.getOrDefault(type, 0);
    }

    public void decrement(String type) throws InvalidBookingException {
        int current = getAvailability(type);

        if (current <= 0) {
            throw new InvalidBookingException("No rooms available for: " + type);
        }

        inventory.put(type, current - 1);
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
    }

    public Reservation dequeue() {
        return queue.poll();
    }

    public boolean isEmpty() {
        return queue.isEmpty();
    }
}

// -------------------- VALIDATOR --------------------
class BookingValidator {

    public static void validate(Reservation r, RoomInventory inventory)
            throws InvalidBookingException {

        if (r.getGuestName() == null || r.getGuestName().isEmpty()) {
            throw new InvalidBookingException("Guest name cannot be empty.");
        }

        if (!inventory.isValidRoomType(r.getRoomType())) {
            throw new InvalidBookingException("Invalid room type: " + r.getRoomType());
        }

        if (inventory.getAvailability(r.getRoomType()) <= 0) {
            throw new InvalidBookingException("No availability for: " + r.getRoomType());
        }
    }
}

// -------------------- BOOKING SERVICE --------------------
class BookingService {

    private RoomInventory inventory;

    private Set<String> allocatedRoomIds = new HashSet<>();

    public BookingService(RoomInventory inventory) {
        this.inventory = inventory;
    }

    public void processBookings(BookingQueue queue) {

        System.out.println("\n--- Processing Bookings with Validation ---");

        while (!queue.isEmpty()) {

            Reservation req = queue.dequeue();

            try {
                // Step 1: Validate (Fail-Fast)
                BookingValidator.validate(req, inventory);

                // Step 2: Generate unique ID
                String roomId = generateRoomId(req.getRoomType());

                if (allocatedRoomIds.contains(roomId)) {
                    throw new InvalidBookingException("Duplicate Room ID detected.");
                }

                // Step 3: Allocate + update inventory
                allocatedRoomIds.add(roomId);
                inventory.decrement(req.getRoomType());

                // Step 4: Confirm booking
                System.out.println("CONFIRMED: " + req.getGuestName()
                        + " | " + req.getRoomType()
                        + " | Room ID: " + roomId);

            } catch (InvalidBookingException e) {
                // Graceful failure handling
                System.out.println("ERROR for " + req.getGuestName() + ": " + e.getMessage());
            }
        }
    }

    private String generateRoomId(String type) {
        return type.substring(0, 2).toUpperCase() + "-"
                + UUID.randomUUID().toString().substring(0, 4);
    }
}

// -------------------- MAIN --------------------
public class BookMyStay {

    public static void main(String[] args) {

        System.out.println("===== Book My Stay App =====");

        RoomInventory inventory = new RoomInventory();
        BookingQueue queue = new BookingQueue();

        // Valid request
        queue.addRequest(new Reservation("Alice", "Single Room"));

        // Invalid room type
        queue.addRequest(new Reservation("Bob", "Luxury Room"));

        // Empty name
        queue.addRequest(new Reservation("", "Double Room"));

        // Overbooking case
        queue.addRequest(new Reservation("Charlie", "Suite Room"));
        queue.addRequest(new Reservation("David", "Suite Room")); // should fail

        BookingService service = new BookingService(inventory);

        // Process safely
        service.processBookings(queue);

        System.out.println("\nSystem remains stable after handling errors.");
    }
}