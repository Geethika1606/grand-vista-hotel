import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class HotelDataService {

    private static HotelDataService instance;

    private List<Room> rooms = new ArrayList<>();
    private List<Guest> guests = new ArrayList<>();
    private List<Booking> bookings = new ArrayList<>();
    private List<Booking> history = new ArrayList<>();
    private List<ServiceRequest> serviceRequests = new ArrayList<>();

    private HotelDataService() {}

    public static HotelDataService getInstance() {
        if (instance == null) {
            instance = new HotelDataService();
        }
        return instance;
    }

    public void addRoom(int num, RoomType type) {
        for (Room r : rooms) {
            if (r.getRoomNumber() == num) {
                throw new IllegalArgumentException("Room already exists");
            }
        }
        rooms.add(new Room(num, type));
        saveData();
    }

    public List<Room> getRooms() {
        return rooms;
    }

    private boolean isDateOverlap(LocalDate newCheckIn, LocalDate newCheckOut,
                                  LocalDate existingCheckIn, LocalDate existingCheckOut) {
        return newCheckIn.isBefore(existingCheckOut) && newCheckOut.isAfter(existingCheckIn);
    }

    public boolean isRoomAvailable(Room room, LocalDate in, LocalDate out) {

        if (room == null || in == null || out == null) {
            return false;
        }

        if (!out.isAfter(in)) {
            return false;
        }

        for (Booking b : bookings) {
            if (b.getRoom().getRoomNumber() == room.getRoomNumber()) {
                if (isDateOverlap(in, out, b.getCheckIn(), b.getCheckOut())) {
                    return false;
                }
            }
        }
        return true;
    }

    public List<Room> getAvailableRooms(LocalDate in, LocalDate out) {
        List<Room> available = new ArrayList<>();

        if (in == null || out == null || !out.isAfter(in)) {
            return available;
        }

        for (Room room : rooms) {
            if (isRoomAvailable(room, in, out)) {
                available.add(room);
            }
        }

        return available;
    }

    public void addGuest(Guest g) {
        if (g == null) {
            throw new IllegalArgumentException("Guest cannot be null");
        }
        guests.add(g);
        saveData();
    }

    public List<Guest> getGuests() {
        return guests;
    }

    public Guest getGuestByPhone(String phone) {
        if (phone == null) return null;
        for (Guest g : guests) {
            if (g.getPhone().equals(phone)) {
                return g;
            }
        }
        return null;
    }

    public void addBooking(Booking b) {
        if (b == null) {
            throw new IllegalArgumentException("Booking cannot be null");
        }

        if (!isRoomAvailable(b.getRoom(), b.getCheckIn(), b.getCheckOut())) {
            throw new IllegalArgumentException("Room is already booked for selected dates");
        }

        bookings.add(b);
        saveData();
    }

    public List<Booking> getBookings() {
        return bookings;
    }

    public List<Booking> getPendingCheckoutRequests() {
        List<Booking> pending = new ArrayList<>();

        for (Booking b : bookings) {
            if (b.isCheckoutRequested()) {
                pending.add(b);
            }
        }

        return pending;
    }

    public void requestCheckout(Booking b) {
        if (b != null) {
            b.setCheckoutRequested(true);
            saveData();
        }
    }

    public void rejectCheckoutRequest(Booking b) {
        if (b != null) {
            b.setCheckoutRequested(false);
            saveData();
        }
    }

    public void checkout(Booking b) {
        if (b != null) {
            b.setBookingStatus("COMPLETED");
            bookings.remove(b);
            history.add(b);
            saveData();
        }
    }

    public void cancelBooking(Booking b) {
        if (b != null) {
            b.setBookingStatus("CANCELLED");
            bookings.remove(b);
            history.add(b);
            saveData();
        }
    }

    public String generateInvoice(Booking b) {
        if (b == null) return null;

        String filename = "Invoice_" + b.getGuest().getName().replaceAll("\\s+", "_") + "_Room" + b.getRoom().getRoomNumber() + ".txt";
        
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            writer.println("=================================================");
            writer.println("               GRAND VISTA HOTEL                 ");
            writer.println("              OFFICIAL INVOICE                   ");
            writer.println("=================================================");
            writer.println("Date Generated : " + LocalDate.now());
            writer.println("-------------------------------------------------");
            writer.println("GUEST DETAILS:");
            writer.println("Name           : " + b.getGuest().getName());
            writer.println("Phone          : " + b.getGuest().getPhone());
            writer.println("ID Proof       : " + b.getGuest().getIdProofType() + " (" + b.getGuest().getIdProofNumber() + ")");
            writer.println("-------------------------------------------------");
            writer.println("STAY DETAILS:");
            writer.println("Room Number    : " + b.getRoom().getRoomNumber() + " (" + b.getRoom().getType() + ")");
            writer.println("Check-In       : " + b.getCheckIn());
            writer.println("Check-Out      : " + b.getCheckOut());
            writer.println("Total Days     : " + b.getTotalDays());
            writer.println("-------------------------------------------------");
            writer.println("BILLING:");
            writer.println("Total Amount   : ₹" + String.format("%.2f", b.getTotalAmount()));
            writer.println("Payment Mode   : " + b.getPaymentMode());
            writer.println("Payment Status : " + (b.isPaid() ? "PAID IN FULL" : "PENDING"));
            writer.println("=================================================");
            writer.println("      Thank you for staying at Grand Vista!      ");
            writer.println("=================================================");
            
            return filename;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<Booking> getHistory() {
        return history;
    }

    public void addServiceRequest(ServiceRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Service request cannot be null");
        }
        serviceRequests.add(request);
        saveData();
    }

    public List<ServiceRequest> getServiceRequests() {
        return serviceRequests;
    }

    public void markServiceInProgress(ServiceRequest request) {
        if (request != null) {
            request.setStatus("IN_PROGRESS");
            saveData();
        }
    }

    public void completeServiceRequest(ServiceRequest request) {
        if (request != null) {
            request.setStatus("COMPLETED");
            saveData();
        }
    }

    public double getPaidRevenue() {
        double total = 0;

        for (Booking b : bookings) {
            if (b.isPaid()) {
                total += b.getTotalAmount();
            }
        }

        for (Booking b : history) {
            if (b.isPaid()) {
                total += b.getTotalAmount();
            }
        }

        return total;
    }

    public double getPendingRevenue() {
        double total = 0;

        for (Booking b : bookings) {
            if (!b.isPaid()) {
                total += b.getTotalAmount();
            }
        }

        return total;
    }

    public double getTotalRevenue() {
        return getPaidRevenue() + getPendingRevenue();
    }

    public void saveData() {
        try (ObjectOutputStream out =
                     new ObjectOutputStream(new FileOutputStream("hotel.ser"))) {

            out.writeObject(rooms);
            out.writeObject(guests);
            out.writeObject(bookings);
            out.writeObject(history);
            out.writeObject(serviceRequests);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @SuppressWarnings("unchecked")
    public void loadData() {
        try (ObjectInputStream in =
                     new ObjectInputStream(new FileInputStream("hotel.ser"))) {

            rooms = (List<Room>) in.readObject();
            guests = (List<Guest>) in.readObject();
            bookings = (List<Booking>) in.readObject();
            history = (List<Booking>) in.readObject();
            serviceRequests = (List<ServiceRequest>) in.readObject();

        } catch (Exception e) {
            System.out.println("No old data");
        }
    }

    public void resetDataFile() {
        rooms.clear();
        guests.clear();
        bookings.clear();
        history.clear();
        serviceRequests.clear();

        File file = new File("hotel.ser");
        if (file.exists()) {
            file.delete();
        }
    }
}