package hotel;

import java.io.*;
import java.time.LocalDate;
import java.util.*;

public class HotelManager {
    private List<Room> rooms;
    private List<Booking> bookings;
    private static final String ROOMS_FILE = "data/rooms.dat";
    private static final String BOOKINGS_FILE = "data/bookings.dat";

    public HotelManager() {
        rooms = new ArrayList<>();
        bookings = new ArrayList<>();
        loadData();
        if (rooms.isEmpty()) initializeRooms();
    }

    private void initializeRooms() {
        // Standard Rooms (101-105)
        rooms.add(new Room(101, Room.Category.STANDARD, 1500, "Cozy room with garden view, single bed, AC, TV"));
        rooms.add(new Room(102, Room.Category.STANDARD, 1500, "Comfortable room with street view, single bed, AC, TV"));
        rooms.add(new Room(103, Room.Category.STANDARD, 1800, "Spacious standard room, double bed, AC, TV, mini-fridge"));
        rooms.add(new Room(104, Room.Category.STANDARD, 1800, "Corner room, double bed, AC, TV, mini-fridge, balcony"));
        rooms.add(new Room(105, Room.Category.STANDARD, 1500, "Standard room, single bed, AC, TV, city view"));

        // Deluxe Rooms (201-204)
        rooms.add(new Room(201, Room.Category.DELUXE, 3000, "Deluxe room, king bed, AC, Smart TV, mini-bar, pool view"));
        rooms.add(new Room(202, Room.Category.DELUXE, 3000, "Deluxe room, queen bed, AC, Smart TV, bathtub, garden view"));
        rooms.add(new Room(203, Room.Category.DELUXE, 3500, "Premium deluxe, king bed, Jacuzzi, Smart TV, city view"));
        rooms.add(new Room(204, Room.Category.DELUXE, 3500, "Deluxe corner room, double bed, lounge area, Smart TV"));

        // Suites (301-303)
        rooms.add(new Room(301, Room.Category.SUITE, 6000, "Executive Suite, separate living room, king bed, kitchenette"));
        rooms.add(new Room(302, Room.Category.SUITE, 7500, "Presidential Suite, 2 bedrooms, private dining, panoramic view"));
        rooms.add(new Room(303, Room.Category.SUITE, 6500, "Honeymoon Suite, king bed, Jacuzzi, private balcony, roses"));

        saveData();
    }

    public List<Room> getAllRooms() { return rooms; }
    public List<Booking> getAllBookings() { return bookings; }

    public List<Room> searchRooms(Room.Category category, LocalDate checkIn, LocalDate checkOut) {
        List<Room> result = new ArrayList<>();
        for (Room room : rooms) {
            if ((category == null || room.getCategory() == category) && isRoomAvailable(room, checkIn, checkOut)) {
                result.add(room);
            }
        }
        return result;
    }

    public boolean isRoomAvailable(Room room, LocalDate checkIn, LocalDate checkOut) {
        for (Booking b : bookings) {
            if (b.getRoom().getRoomNumber() == room.getRoomNumber()) {
                // Check overlap
                if (!(checkOut.compareTo(b.getCheckIn()) <= 0 || checkIn.compareTo(b.getCheckOut()) >= 0)) {
                    return false;
                }
            }
        }
        return true;
    }

    public Booking makeBooking(String guestName, String guestPhone, Room room, LocalDate checkIn, LocalDate checkOut) {
        String bookingId = "BK" + System.currentTimeMillis();
        Booking booking = new Booking(bookingId, guestName, guestPhone, room, checkIn, checkOut);
        bookings.add(booking);
        saveData();
        return booking;
    }

    public boolean cancelBooking(String bookingId) {
        Iterator<Booking> it = bookings.iterator();
        while (it.hasNext()) {
            Booking b = it.next();
            if (b.getBookingId().equals(bookingId)) {
                it.remove();
                saveData();
                return true;
            }
        }
        return false;
    }

    public Booking findBookingById(String bookingId) {
        for (Booking b : bookings) {
            if (b.getBookingId().equals(bookingId)) return b;
        }
        return null;
    }

    public void processPayment(Booking booking, String method) {
        booking.setPaymentDone(true);
        booking.setPaymentMethod(method);
        saveData();
    }

    @SuppressWarnings("unchecked")
    private void loadData() {
        File dir = new File("data");
        if (!dir.exists()) dir.mkdirs();

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(ROOMS_FILE))) {
            rooms = (List<Room>) ois.readObject();
        } catch (Exception e) { rooms = new ArrayList<>(); }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(BOOKINGS_FILE))) {
            bookings = (List<Booking>) ois.readObject();
        } catch (Exception e) { bookings = new ArrayList<>(); }
    }

    private void saveData() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(ROOMS_FILE))) {
            oos.writeObject(rooms);
        } catch (Exception e) { e.printStackTrace(); }

        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(BOOKINGS_FILE))) {
            oos.writeObject(bookings);
        } catch (Exception e) { e.printStackTrace(); }
    }
}
