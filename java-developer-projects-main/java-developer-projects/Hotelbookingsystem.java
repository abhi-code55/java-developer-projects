import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

class Room {
    private final int roomNo;
    private final String type;
    private final double pricePerNight;
    private boolean booked;
    private String guestName;

    public Room(int roomNo, String type, double pricePerNight) {
        this.roomNo = roomNo;
        this.type = type;
        this.pricePerNight = pricePerNight;
        this.booked = false;
    }

    public int getRoomNo() { return roomNo; }
    public String getType() { return type; }
    public double getPricePerNight() { return pricePerNight; }
    public boolean isBooked() { return booked; }
    public String getGuestName() { return guestName; }

    public void book(String guestName) {
        this.booked = true;
        this.guestName = guestName;
    }

    public void checkout() {
        this.booked = false;
        this.guestName = null;
    }
}

public class Hotelbookingsystem {
    private final List<Room> rooms = new ArrayList<>();

    public void addRoom(int roomNo, String type, double price) {
        rooms.add(new Room(roomNo, type, price));
    }

    public void showAvailableRooms() {
        System.out.println("\n--- Available Rooms ---");
        boolean any = false;
        for (Room r : rooms) {
            if (!r.isBooked()) {
                System.out.printf("Room %d | %s | Rs.%.2f/night\n", r.getRoomNo(), r.getType(), r.getPricePerNight());
                any = true;
            }
        }
        if (!any) System.out.println("No rooms available.");
    }

    public void bookRoom(int roomNo, String guestName, int nights) {
        for (Room r : rooms) {
            if (r.getRoomNo() == roomNo) {
                if (r.isBooked()) {
                    System.out.println("Room " + roomNo + " is already booked.");
                    return;
                }
                r.book(guestName);
                double bill = r.getPricePerNight() * nights;
                System.out.printf("Room %d booked for %s. Total bill for %d nights: Rs.%.2f\n",
                        roomNo, guestName, nights, bill);
                return;
            }
        }
        System.out.println("Room " + roomNo + " not found.");
    }

    public void checkoutRoom(int roomNo) {
        for (Room r : rooms) {
            if (r.getRoomNo() == roomNo) {
                if (!r.isBooked()) {
                    System.out.println("Room " + roomNo + " is not currently booked.");
                    return;
                }
                System.out.println("Room " + roomNo + " (" + r.getGuestName() + ") checked out.");
                r.checkout();
                return;
            }
        }
        System.out.println("Room " + roomNo + " not found.");
    }

    public void showAllRooms() {
        System.out.println("\n--- All Rooms Status ---");
        for (Room r : rooms) {
            System.out.printf("Room %d | %s | Rs.%.2f/night | %s\n",
                    r.getRoomNo(), r.getType(), r.getPricePerNight(),
                    r.isBooked() ? "Booked (" + r.getGuestName() + ")" : "Available");
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Hotelbookingsystem hotel = new Hotelbookingsystem();

        hotel.addRoom(101, "Single", 1500);
        hotel.addRoom(102, "Double", 2500);
        hotel.addRoom(103, "Suite", 5000);
        hotel.addRoom(104, "Single", 1500);

        int choice;
        do {
            System.out.println("\n=== Hotel Booking System ===");
            System.out.println("1. Show Available Rooms");
            System.out.println("2. Book a Room");
            System.out.println("3. Checkout a Room");
            System.out.println("4. Show All Rooms");
            System.out.println("5. Exit");
            System.out.print("Enter choice: ");
            choice = Integer.parseInt(sc.nextLine().trim());

            switch (choice) {
                case 1 -> hotel.showAvailableRooms();
                case 2 -> {
                    System.out.print("Room No: ");
                    int roomNo = Integer.parseInt(sc.nextLine().trim());
                    System.out.print("Guest Name: ");
                    String name = sc.nextLine().trim();
                    System.out.print("Nights: ");
                    int nights = Integer.parseInt(sc.nextLine().trim());
                    hotel.bookRoom(roomNo, name, nights);
                }
                case 3 -> {
                    System.out.print("Room No: ");
                    int roomNo = Integer.parseInt(sc.nextLine().trim());
                    hotel.checkoutRoom(roomNo);
                }
                case 4 -> hotel.showAllRooms();
                case 5 -> System.out.println("Exiting...");
                default -> System.out.println("Invalid choice.");
            }
        } while (choice != 5);

        sc.close();
    }
}