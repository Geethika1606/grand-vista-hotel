import java.io.Serializable;
import java.time.LocalDate;

public class ServiceRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private Booking booking;
    private String serviceType;
    private String status;
    private LocalDate requestDate;

    public ServiceRequest(Booking booking, String serviceType) {
        if (booking == null) {
            throw new IllegalArgumentException("Booking cannot be null");
        }

        if (serviceType == null || serviceType.trim().isEmpty()) {
            throw new IllegalArgumentException("Select a service");
        }

        this.booking = booking;
        this.serviceType = serviceType;
        this.status = "PENDING";
        this.requestDate = LocalDate.now();
    }

    public Booking getBooking() {
        return booking;
    }

    public String getServiceType() {
        return serviceType;
    }

    public String getStatus() {
        return status;
    }

    public LocalDate getRequestDate() {
        return requestDate;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}