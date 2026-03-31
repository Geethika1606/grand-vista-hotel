import java.io.Serializable;

public class Guest extends Person implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String phone;
    private String address;
    private String idProofType;   // AADHAAR or PASSPORT
    private String idProofNumber;
    private int loyaltyPoints = 0;

    public Guest(int id, String name, String phone, String address,
                 String idProofType, String idProofNumber) {
        super(name);

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }

        if (phone == null || !phone.matches("\\d{10}")) {
            throw new IllegalArgumentException("Phone must be 10 digits");
        }

        if (address == null || address.trim().isEmpty()) {
            throw new IllegalArgumentException("Address cannot be empty");
        }

        if (idProofType == null ||
                (!idProofType.equals("AADHAAR") && !idProofType.equals("PASSPORT"))) {
            throw new IllegalArgumentException("Select Aadhaar or Passport");
        }

        if (idProofType.equals("AADHAAR")) {
            if (idProofNumber == null || !idProofNumber.matches("\\d{12}")) {
                throw new IllegalArgumentException("Aadhaar must be 12 digits");
            }
        } else {
            if (idProofNumber == null || !idProofNumber.matches("[A-Za-z0-9]{6,9}")) {
                throw new IllegalArgumentException("Passport must be 6 to 9 letters/digits");
            }
        }

        this.id = id;
        this.phone = phone;
        this.address = address;
        this.idProofType = idProofType;
        this.idProofNumber = idProofNumber.toUpperCase();
    }

    public int getId() {
        return id;
    }

    public String getPhone() {
        return phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        if (address == null || address.trim().isEmpty()) {
            throw new IllegalArgumentException("Address cannot be empty");
        }
        this.address = address;
    }

    public String getIdProofType() {
        return idProofType;
    }

    public String getIdProofNumber() {
        return idProofNumber;
    }

    public int getLoyaltyPoints() {
        return loyaltyPoints;
    }

    public void addLoyaltyPoints(int points) {
        this.loyaltyPoints += points;
    }

    public void useLoyaltyPoints() {
        this.loyaltyPoints = 0;
    }

    @Override
    public void displayRole() {
        System.out.println("Guest: " + name);
    }
}