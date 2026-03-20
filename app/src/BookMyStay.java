/**
 * Book My Stay Application
 *
 * Use Case 7: Add-On Service Selection
 * - Attach optional services to reservations
 * - Map reservation -> list of services
 * - Calculate additional cost
 * - Keep booking & inventory unchanged
 *
 * @author YourName
 * @version 1.0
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

    public int getAvailability(String type) {
        return inventory.getOrDefault(type, 0);
    }

    public void decrement(String type) {
        inventory.put(type, inventory.get(type) - 1);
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

// -------------------- BOOKING SERVICE --------------------
class BookingService {

    private RoomInventory inventory;

    private Set<String> allocatedRoomIds = new HashSet<>();
    private Map<String, Set<String>> allocations = new HashMap<>();

    // Store reservationId -> guest (for reference)
    private Map<String, String> reservationMap = new HashMap<>();

    public BookingService(RoomInventory inventory) {
        this.inventory = inventory;
    }

    public List<String> processBookings(BookingQueue queue) {

        List<String> confirmedReservationIds = new ArrayList<>();

        while (!queue.isEmpty()) {

            Reservation req = queue.dequeue();
            String type = req.getRoomType();

            if (inventory.getAvailability(type) <= 0) {
                System.out.println("Booking FAILED for " + req.getGuestName());
                continue;
            }

            String roomId = generateRoomId(type);

            if (allocatedRoomIds.contains(roomId)) continue;

            // Atomic operation
            allocatedRoomIds.add(roomId);
            inventory.decrement(type);

            allocations.putIfAbsent(type, new HashSet<>());
            allocations.get(type).add(roomId);

            reservationMap.put(roomId, req.getGuestName());

            confirmedReservationIds.add(roomId);

            System.out.println("CONFIRMED: " + req.getGuestName()
                    + " | " + type + " | ID: " + roomId);
        }

        return confirmedReservationIds;
    }

    private String generateRoomId(String type) {
        return type.substring(0, 2).toUpperCase() + "-"
                + UUID.randomUUID().toString().substring(0, 4);
    }
}

// -------------------- ADD-ON SERVICE --------------------
class AddOnService {
    private String name;
    private double price;

    public AddOnService(String name, double price) {
        this.name = name;
        this.price = price;
    }

    public String getName() { return name; }
    public double getPrice() { return price; }
}

// -------------------- ADD-ON MANAGER --------------------
class AddOnServiceManager {

    // reservationId -> list of services
    private Map<String, List<AddOnService>> serviceMap = new HashMap<>();

    // Add service to reservation
    public void addService(String reservationId, AddOnService service) {
        serviceMap.putIfAbsent(reservationId, new ArrayList<>());
        serviceMap.get(reservationId).add(service);

        System.out.println("Added service: " + service.getName()
                + " to Reservation ID: " + reservationId);
    }

    // Calculate total cost
    public double calculateTotalCost(String reservationId) {
        double total = 0;

        List<AddOnService> services = serviceMap.get(reservationId);

        if (services != null) {
            for (AddOnService s : services) {
                total += s.getPrice();
            }
        }

        return total;
    }

    // Display services
    public void displayServices(String reservationId) {
        System.out.println("\nServices for Reservation " + reservationId);

        List<AddOnService> services = serviceMap.get(reservationId);

        if (services == null || services.isEmpty()) {
            System.out.println("No services selected.");
            return;
        }

        for (AddOnService s : services) {
            System.out.println("- " + s.getName() + " (₹" + s.getPrice() + ")");
        }

        System.out.println("Total Add-On Cost: ₹" + calculateTotalCost(reservationId));
    }
}

// -------------------- MAIN --------------------
public class BookMyStay {

    public static void main(String[] args) {

        System.out.println("===== Book My Stay App =====");

        // Step 1: Setup
        RoomInventory inventory = new RoomInventory();
        BookingQueue queue = new BookingQueue();

        // Step 2: Add booking requests
        queue.addRequest(new Reservation("Alice", "Single Room"));
        queue.addRequest(new Reservation("Bob", "Double Room"));

        // Step 3: Process bookings
        BookingService bookingService = new BookingService(inventory);
        List<String> reservationIds = bookingService.processBookings(queue);

        // Step 4: Add-On Services
        AddOnServiceManager addOnManager = new AddOnServiceManager();

        AddOnService breakfast = new AddOnService("Breakfast", 500);
        AddOnService wifi = new AddOnService("WiFi", 200);
        AddOnService spa = new AddOnService("Spa", 1500);

        // Attach services to first reservation
        if (!reservationIds.isEmpty()) {
            String resId = reservationIds.get(0);

            addOnManager.addService(resId, breakfast);
            addOnManager.addService(resId, wifi);
            addOnManager.addService(resId, spa);

            // Display services
            addOnManager.displayServices(resId);
        }

        System.out.println("\nCore booking system remains unchanged.");
    }
}