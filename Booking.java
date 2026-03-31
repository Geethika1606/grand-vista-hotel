import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Booking implements Serializable {

    private static final long serialVersionUID = 1L;

    private Room room;
    private Guest guest;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private long totalDays;
    private double totalAmount;
    private boolean checkoutRequested;

    private String paymentMode;   // PREPAID or PAY_AT_CHECKOUT
    private boolean paid;
    private String bookingStatus = "ACTIVE";

    public Booking(Room room, Guest guest, LocalDate checkIn,
                   LocalDate checkOut, String paymentMode, String promoCode, boolean usePoints) {

        if (room == null) {
            throw new IllegalArgumentException("Room cannot be null");
        }

        if (guest == null) {
            throw new IllegalArgumentException("Guest cannot be null");
        }

        if (checkIn == null || checkOut == null) {
            throw new IllegalArgumentException("Select check-in and check-out dates");
        }

        if (checkIn.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Check-in date cannot be in the past");
        }

        if (!checkOut.isAfter(checkIn)) {
            throw new IllegalArgumentException("Check-out must be after check-in");
        }

        if (paymentMode == null ||
                (!paymentMode.equals("PREPAID") && !paymentMode.equals("PAY_AT_CHECKOUT"))) {
            throw new IllegalArgumentException("Invalid payment mode");
        }

        this.room = room;
        this.guest = guest;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.totalDays = ChronoUnit.DAYS.between(checkIn, checkOut);
        
        double subtotal = 0;
        double basePrice = room.getType().getPrice();
        for (int i = 0; i < totalDays; i++) {
            LocalDate d = checkIn.plusDays(i);
            if (d.getDayOfWeek() == java.time.DayOfWeek.SATURDAY || d.getDayOfWeek() == java.time.DayOfWeek.SUNDAY) {
                subtotal += basePrice * 1.2;
            } else {
                subtotal += basePrice;
            }
        }
        
        if (usePoints && guest.getLoyaltyPoints() > 0) {
            double discount = Math.min(subtotal, guest.getLoyaltyPoints());
            subtotal -= discount;
            guest.useLoyaltyPoints();
        }
        
        if ("WELCOME10".equalsIgnoreCase(promoCode)) {
            subtotal *= 0.9;
        }
        
        this.totalAmount = subtotal;
        
        // Grant 10% back to guest
        guest.addLoyaltyPoints((int) (this.totalAmount * 0.1));

        this.checkoutRequested = false;
        this.paymentMode = paymentMode;
        this.paid = paymentMode.equals("PREPAID");
    }

    public Room getRoom() {
        return room;
    }

    public Guest getGuest() {
        return guest;
    }

    public LocalDate getCheckIn() {
        return checkIn;
    }

    public LocalDate getCheckOut() {
        return checkOut;
    }

    public long getTotalDays() {
        return totalDays;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public boolean isCheckoutRequested() {
        return checkoutRequested;
    }

    public void setCheckoutRequested(boolean checkoutRequested) {
        this.checkoutRequested = checkoutRequested;
    }

    public String getPaymentMode() {
        return paymentMode;
    }

    public boolean isPaid() {
        return paid;
    }

    public void markAsPaid() {
        this.paid = true;
    }

    public String getBookingStatus() {
        return bookingStatus;
    }

    public void setBookingStatus(String bookingStatus) {
        this.bookingStatus = bookingStatus;
    }

    @Override
    public String toString() {
        return guest.getName()
                + " | Room " + room.getRoomNumber()
                + " | " + checkIn + " to " + checkOut
                + " | ₹" + totalAmount
                + " | " + paymentMode
                + " | " + (paid ? "PAID" : "UNPAID")
                + (checkoutRequested ? " | Checkout Requested" : "");
    }
}
