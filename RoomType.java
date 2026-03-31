public enum RoomType {
    SINGLE(1000, "WiFi, TV, Single Bed, AC"),
    DOUBLE(2000, "WiFi, TV, Double Bed, AC"),
    DELUXE(3500, "WiFi, TV, King Bed, AC, Minibar, Room Service");

    private double price;
    private String amenities;

    RoomType(double price, String amenities) {
        this.price = price;
        this.amenities = amenities;
    }

    public double getPrice() {
        return price;
    }

    public String getAmenities() {
        return amenities;
    }
}