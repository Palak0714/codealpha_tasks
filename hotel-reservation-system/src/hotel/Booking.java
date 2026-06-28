package hotel;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Booking implements Serializable {
    private static final long serialVersionUID = 1L;

    private String bookingId;
    private String guestName;
    private String guestPhone;
    private Room room;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private double totalAmount;
    private boolean paymentDone;
    private String paymentMethod;

    public Booking(String bookingId, String guestName, String guestPhone, Room room,
                   LocalDate checkIn, LocalDate checkOut) {
        this.bookingId = bookingId;
        this.guestName = guestName;
        this.guestPhone = guestPhone;
        this.room = room;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
        this.totalAmount = nights * room.getPricePerNight();
        this.paymentDone = false;
    }

    public String getBookingId() { return bookingId; }
    public String getGuestName() { return guestName; }
    public String getGuestPhone() { return guestPhone; }
    public Room getRoom() { return room; }
    public LocalDate getCheckIn() { return checkIn; }
    public LocalDate getCheckOut() { return checkOut; }
    public double getTotalAmount() { return totalAmount; }
    public boolean isPaymentDone() { return paymentDone; }
    public String getPaymentMethod() { return paymentMethod; }

    public void setPaymentDone(boolean paymentDone) { this.paymentDone = paymentDone; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public long getNights() {
        return ChronoUnit.DAYS.between(checkIn, checkOut);
    }

    @Override
    public String toString() {
        return bookingId + " | " + guestName + " | Room " + room.getRoomNumber() + " | " + checkIn + " to " + checkOut;
    }
}
