# Grand Palace Hotel — Reservation System
**Java Swing GUI Application | OOP + File I/O**

---

## Project Requirements Fulfilled

| Requirement | Status | Details |
|---|---|---|
| Search & Book Rooms | ✅ | Filter by category + date range |
| Room Categorization | ✅ | Standard, Deluxe, Suite |
| Make Reservations | ✅ | Full guest details + date picker |
| Cancel Reservations | ✅ | With confirmation dialog |
| Payment Simulation | ✅ | 5 payment methods |
| Booking Details View | ✅ | Formatted receipt |
| OOP Design | ✅ | Room, Booking, HotelManager classes |
| File I/O (Persistence) | ✅ | Java Serialization (.dat files) |

---

## Project Structure

```
HotelReservationSystem/
├── src/hotel/
│   ├── Room.java          ← Room entity (OOP model)
│   ├── Booking.java       ← Booking entity (OOP model)
│   ├── HotelManager.java  ← Business logic + File I/O
│   └── HotelGUI.java      ← Full Swing GUI + main()
├── data/                  ← Auto-created; stores .dat files
├── out/                   ← Compiled .class files (auto-created)
├── run.bat                ← Windows launcher
├── run.sh                 ← Linux/Mac launcher
└── README.md
```

---

## How to Run

### Windows
```
run.bat
```

### Linux / macOS
```bash
chmod +x run.sh
./run.sh
```

### Manual (any OS)
```bash
mkdir -p out data
javac -d out src/hotel/*.java
java -cp out hotel.HotelGUI
```

**Requirement:** JDK 8 or higher

---

## GUI Features

### Tab 1 — Search & Book
- Filter rooms by **category** (Standard / Deluxe / Suite / All)
- Enter **check-in and check-out dates**
- View available rooms in a sortable table
- Click **"Book Now"** inline to open booking dialog
- Auto-calculates **total cost** based on nights

### Tab 2 — My Bookings
- View **all reservations** in a table
- Click a row to auto-fill booking ID
- **Cancel** any booking (with confirmation)
- **Process Payment** with choice of 5 payment methods
- **View Details** — formatted booking receipt

### Tab 3 — All Rooms
- See all 12 rooms colour-coded by category
- Dashboard stats: total rooms per category + total bookings

---

## OOP Design

```
Room          — roomNumber, category, pricePerNight, available, description
Booking       — bookingId, guestName, phone, room, checkIn, checkOut, payment
HotelManager  — manages rooms & bookings, all business logic, File I/O
HotelGUI      — full Swing UI (extends JFrame)
```

## Data Persistence
Bookings and room data are saved to `data/rooms.dat` and `data/bookings.dat` using **Java Object Serialization**. Data persists across sessions automatically.

---

## Pre-loaded Rooms

| Room | Category | Price/Night |
|------|----------|------------|
| 101–105 | Standard | ₹1,500–1,800 |
| 201–204 | Deluxe | ₹3,000–3,500 |
| 301–303 | Suite | ₹6,000–7,500 |
