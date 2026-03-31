import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class MainTest {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        HotelDataService service = HotelDataService.getInstance();

        service.loadData();

        // 🔥 Add room safely
        try {
            service.addRoom(101, RoomType.SINGLE);
        } catch (Exception e) {
            System.out.println("Room already exists");
        }

        // ---------------- USER INPUT ----------------

        System.out.print("Enter Guest Name: ");
        String name = sc.nextLine();

        System.out.print("Enter Phone (10 digits): ");
        String phone = sc.nextLine();

        // 🔥 VALIDATION
        if (name.trim().isEmpty()) {
            System.out.println("Invalid name");
            return;
        }

        if (!phone.matches("\\d{10}")) {
            System.out.println("Invalid phone number");
            return;
        }

        Guest g1 = new Guest(1, name, phone);
        service.addGuest(g1);

        // ---------------- FIND ROOM ----------------

        Room r = null;
        for (Room room : service.getRooms()) {
            if (room.getRoomNumber() == 101) {
                r = room;
                break;
            }
        }

        if (r == null) {
            System.out.println("Room not found");
            return;
        }

        // ---------------- DATE INPUT ----------------

        System.out.print("Enter number of days to stay: ");
        int days = sc.nextInt();

        LocalDate in = LocalDate.now();
        LocalDate out = LocalDate.now().plusDays(days);

        // ---------------- AVAILABILITY CHECK ----------------

        if (!service.isRoomAvailable(r, in, out)) {
            System.out.println("Room not available for these dates");
            return;
        }

        // ---------------- BOOKING (THREAD) ----------------

        Thread t = new Thread(() -> {

            Booking b = new Booking(r, g1, in, out);
            service.addBooking(b);

            System.out.println("\n✅ Booking Successful!");
            System.out.println("Guest: " + g1.getName());
            System.out.println("Room: " + r.getRoomNumber());
            System.out.println("Amount: ₹" + b.getTotalAmount());
        });

        t.start();

        try {
            t.join();
        } catch (Exception e) {}

        // ---------------- SHOW BOOKINGS ----------------

        System.out.println("\n--- CURRENT BOOKINGS ---");

        List<Booking> list = service.getBookings();

        if (list.isEmpty()) {
            System.out.println("No bookings found");
        } else {
            for (int i = 0; i < list.size(); i++) {
                Booking b = list.get(i);
                System.out.println(i + ". " +
                        b.getGuest().getName() +
                        " | Room " +
                        b.getRoom().getRoomNumber() +
                        " | ₹" + b.getTotalAmount());
            }
        }

        // ---------------- CHECKOUT ----------------

        sc.nextLine(); // 🔥 FIX: clear buffer

        System.out.print("\nDo you want to checkout? (yes/no): ");
        String choice = sc.nextLine();

        if (choice.equalsIgnoreCase("yes")) {

            if (list.isEmpty()) {
                System.out.println("No bookings available");
            } else {

                System.out.print("Enter booking index to checkout: ");
                int idx = sc.nextInt();

                if (idx >= 0 && idx < list.size()) {

                    Booking removed = list.get(idx);
                    service.checkout(removed);

                    System.out.println("✅ Checked out: " +
                            removed.getGuest().getName());

                } else {
                    System.out.println("Invalid index");
                }
            }
        }

        // ---------------- SHOW AFTER CHECKOUT ----------------

        System.out.println("\n--- BOOKINGS AFTER CHECKOUT ---");

        list = service.getBookings();

        if (list.isEmpty()) {
            System.out.println("No active bookings");
        } else {
            for (Booking b : list) {
                System.out.println(
                        b.getGuest().getName() +
                        " | Room " +
                        b.getRoom().getRoomNumber()
                );
            }
        }

        service.saveData();
        sc.close();
    }
}