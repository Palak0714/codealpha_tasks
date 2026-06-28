package hotel;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

public class HotelGUI extends JFrame {

    private HotelManager manager;
    private JTabbedPane tabbedPane;

    // Colors
    private static final Color PRIMARY      = new Color(0x1A2E4A);
    private static final Color ACCENT       = new Color(0xC8A96E);
    private static final Color BG           = new Color(0xF5F0E8);
    private static final Color CARD_BG      = Color.WHITE;
    private static final Color SUCCESS      = new Color(0x2E7D32);
    private static final Color DANGER       = new Color(0xC62828);
    private static final Color TEXT_DARK    = new Color(0x1A1A1A);
    private static final Color TEXT_MUTED   = new Color(0x6B6B6B);
    private static final Color STANDARD_CLR = new Color(0x4A90D9);
    private static final Color DELUXE_CLR   = new Color(0x9B59B6);
    private static final Color SUITE_CLR    = new Color(0xC8A96E);

    public HotelGUI() {
        manager = new HotelManager();
        initUI();
    }

    private void initUI() {
        setTitle("Grand Palace Hotel — Reservation System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 720);
        setLocationRelativeTo(null);
        setBackground(BG);

        // Header
        JPanel header = buildHeader();
        add(header, BorderLayout.NORTH);

        // Tabs
        tabbedPane = new JTabbedPane(JTabbedPane.TOP);
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabbedPane.setBackground(BG);
        tabbedPane.setForeground(PRIMARY);

        tabbedPane.addTab("🔍  Search & Book", buildSearchTab());
        tabbedPane.addTab("📋  My Bookings", buildBookingsTab());
        tabbedPane.addTab("🏨  All Rooms", buildRoomsTab());

        add(tabbedPane, BorderLayout.CENTER);

        // Footer
        JLabel footer = new JLabel("Grand Palace Hotel  •  Reservations open 24/7  •  reception@grandpalace.com", SwingConstants.CENTER);
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        footer.setForeground(CARD_BG);
        footer.setBackground(PRIMARY);
        footer.setOpaque(true);
        footer.setBorder(new EmptyBorder(8, 0, 8, 0));
        add(footer, BorderLayout.SOUTH);
    }

    private JPanel buildHeader() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(PRIMARY);
        panel.setBorder(new EmptyBorder(18, 30, 18, 30));

        JLabel title = new JLabel("GRAND PALACE HOTEL");
        title.setFont(new Font("Georgia", Font.BOLD, 26));
        title.setForeground(ACCENT);

        JLabel subtitle = new JLabel("Luxury • Comfort • Excellence");
        subtitle.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        subtitle.setForeground(new Color(0xCCCCCC));

        JPanel left = new JPanel(new GridLayout(2, 1));
        left.setBackground(PRIMARY);
        left.add(title);
        left.add(subtitle);

        JLabel stars = new JLabel("★ ★ ★ ★ ★", SwingConstants.RIGHT);
        stars.setFont(new Font("Segoe UI", Font.BOLD, 20));
        stars.setForeground(ACCENT);

        panel.add(left, BorderLayout.WEST);
        panel.add(stars, BorderLayout.EAST);
        return panel;
    }

    // ──────────── SEARCH & BOOK TAB ────────────
    private JPanel buildSearchTab() {
        JPanel outer = new JPanel(new BorderLayout(15, 15));
        outer.setBackground(BG);
        outer.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Search form card
        JPanel searchCard = makeCard("Search Available Rooms");
        searchCard.setLayout(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(8, 10, 8, 10);
        gc.anchor = GridBagConstraints.WEST;

        // Category
        gc.gridx = 0; gc.gridy = 0;
        searchCard.add(makeLabel("Room Category:"), gc);
        gc.gridx = 1;
        String[] cats = {"All Categories", "STANDARD", "DELUXE", "SUITE"};
        JComboBox<String> catBox = new JComboBox<>(cats);
        styleCombo(catBox);
        searchCard.add(catBox, gc);

        // Check-in
        gc.gridx = 2;
        searchCard.add(makeLabel("Check-in (YYYY-MM-DD):"), gc);
        gc.gridx = 3;
        JTextField checkInField = new JTextField(LocalDate.now().plusDays(1).toString(), 12);
        styleField(checkInField);
        searchCard.add(checkInField, gc);

        // Check-out
        gc.gridx = 4;
        searchCard.add(makeLabel("Check-out (YYYY-MM-DD):"), gc);
        gc.gridx = 5;
        JTextField checkOutField = new JTextField(LocalDate.now().plusDays(3).toString(), 12);
        styleField(checkOutField);
        searchCard.add(checkOutField, gc);

        // Search btn
        gc.gridx = 6;
        JButton searchBtn = makeButton("Search Rooms", ACCENT, PRIMARY);
        searchCard.add(searchBtn, gc);

        // Results table
        String[] cols = {"Room No.", "Category", "Price/Night", "Description", "Action"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return c == 4; }
        };
        JTable table = buildTable(model);

        // Button column renderer/editor
        table.getColumnModel().getColumn(4).setCellRenderer(new ButtonRenderer("Book Now", ACCENT));
        table.getColumnModel().getColumn(4).setCellEditor(new ButtonEditor("Book Now", ACCENT, e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                int roomNum = (int) model.getValueAt(row, 0);
                Room selectedRoom = getRoomByNumber(roomNum);
                openBookingDialog(selectedRoom, checkInField.getText(), checkOutField.getText());
            }
        }));

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(0xDDDDDD)));

        searchBtn.addActionListener(e -> {
            model.setRowCount(0);
            try {
                LocalDate ci = LocalDate.parse(checkInField.getText().trim());
                LocalDate co = LocalDate.parse(checkOutField.getText().trim());
                if (!co.isAfter(ci)) { showError("Check-out must be after check-in."); return; }

                String sel = (String) catBox.getSelectedItem();
                Room.Category cat = sel.equals("All Categories") ? null : Room.Category.valueOf(sel);
                List<Room> results = manager.searchRooms(cat, ci, co);
                if (results.isEmpty()) {
                    showInfo("No rooms available for selected dates and category.");
                } else {
                    for (Room r : results) {
                        model.addRow(new Object[]{r.getRoomNumber(), r.getCategory(),
                                "₹" + r.getPricePerNight(), r.getDescription(), "Book Now"});
                    }
                }
            } catch (DateTimeParseException ex) {
                showError("Invalid date format. Use YYYY-MM-DD.");
            }
        });

        // Trigger default search
        searchBtn.doClick();

        outer.add(searchCard, BorderLayout.NORTH);
        outer.add(scroll, BorderLayout.CENTER);
        return outer;
    }

    // ──────────── BOOKINGS TAB ────────────
    private JPanel buildBookingsTab() {
        JPanel outer = new JPanel(new BorderLayout(10, 10));
        outer.setBackground(BG);
        outer.setBorder(new EmptyBorder(20, 20, 20, 20));

        String[] cols = {"Booking ID", "Guest Name", "Phone", "Room", "Category", "Check-in", "Check-out", "Nights", "Total", "Payment"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = buildTable(model);

        Runnable refresh = () -> {
            model.setRowCount(0);
            for (Booking b : manager.getAllBookings()) {
                model.addRow(new Object[]{
                        b.getBookingId(), b.getGuestName(), b.getGuestPhone(),
                        "Room " + b.getRoom().getRoomNumber(), b.getRoom().getCategory(),
                        b.getCheckIn(), b.getCheckOut(), b.getNights() + " night(s)",
                        "₹" + b.getTotalAmount(),
                        b.isPaymentDone() ? "✅ " + b.getPaymentMethod() : "⏳ Pending"
                });
            }
        };
        refresh.run();

        // Action panel
        JPanel actions = makeCard("Booking Actions");
        actions.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 8));

        JTextField bookingIdField = new JTextField(20);
        styleField(bookingIdField);
        actions.add(makeLabel("Booking ID:"));
        actions.add(bookingIdField);

        // Auto-fill from table selection
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) bookingIdField.setText(model.getValueAt(row, 0).toString());
        });

        JButton cancelBtn = makeButton("Cancel Booking", DANGER, Color.WHITE);
        cancelBtn.addActionListener(e -> {
            String id = bookingIdField.getText().trim();
            if (id.isEmpty()) { showError("Enter a Booking ID to cancel."); return; }
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to cancel booking " + id + "?",
                    "Confirm Cancellation", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                if (manager.cancelBooking(id)) {
                    showInfo("Booking " + id + " cancelled successfully.");
                    refresh.run();
                    bookingIdField.setText("");
                } else {
                    showError("Booking ID not found.");
                }
            }
        });

        JButton payBtn = makeButton("Process Payment", SUCCESS, Color.WHITE);
        payBtn.addActionListener(e -> {
            String id = bookingIdField.getText().trim();
            if (id.isEmpty()) { showError("Select a booking first."); return; }
            Booking b = manager.findBookingById(id);
            if (b == null) { showError("Booking not found."); return; }
            if (b.isPaymentDone()) { showInfo("Payment already done via " + b.getPaymentMethod()); return; }
            openPaymentDialog(b, refresh);
        });

        JButton viewBtn = makeButton("View Details", PRIMARY, Color.WHITE);
        viewBtn.addActionListener(e -> {
            String id = bookingIdField.getText().trim();
            if (id.isEmpty()) { showError("Select a booking first."); return; }
            Booking b = manager.findBookingById(id);
            if (b == null) { showError("Booking not found."); return; }
            showBookingDetails(b);
        });

        JButton refreshBtn = makeButton("↻ Refresh", new Color(0x607D8B), Color.WHITE);
        refreshBtn.addActionListener(e -> refresh.run());

        actions.add(cancelBtn);
        actions.add(payBtn);
        actions.add(viewBtn);
        actions.add(refreshBtn);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(0xDDDDDD)));

        outer.add(actions, BorderLayout.NORTH);
        outer.add(scroll, BorderLayout.CENTER);
        return outer;
    }

    // ──────────── ALL ROOMS TAB ────────────
    private JPanel buildRoomsTab() {
        JPanel outer = new JPanel(new BorderLayout(10, 10));
        outer.setBackground(BG);
        outer.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Legend
        JPanel legend = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 5));
        legend.setBackground(BG);
        legend.add(makeLegendDot(STANDARD_CLR, "Standard — Budget-friendly comfort"));
        legend.add(makeLegendDot(DELUXE_CLR, "Deluxe — Enhanced amenities"));
        legend.add(makeLegendDot(SUITE_CLR, "Suite — Ultimate luxury experience"));

        String[] cols = {"Room No.", "Category", "Price/Night", "Status", "Description"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = buildTable(model);

        // Color rows by category
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                                                           boolean foc, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                if (!sel) {
                    String cat = (String) model.getValueAt(r, 1);
                    if ("STANDARD".equals(cat)) comp.setBackground(new Color(0xEAF4FD));
                    else if ("DELUXE".equals(cat)) comp.setBackground(new Color(0xF5EEF8));
                    else comp.setBackground(new Color(0xFDF6E3));
                }
                return comp;
            }
        });

        for (Room r : manager.getAllRooms()) {
            model.addRow(new Object[]{r.getRoomNumber(), r.getCategory().name(),
                    "₹" + r.getPricePerNight(), r.isAvailable() ? "Available" : "Booked",
                    r.getDescription()});
        }

        // Summary cards
        long std = manager.getAllRooms().stream().filter(r -> r.getCategory() == Room.Category.STANDARD).count();
        long dlx = manager.getAllRooms().stream().filter(r -> r.getCategory() == Room.Category.DELUXE).count();
        long ste = manager.getAllRooms().stream().filter(r -> r.getCategory() == Room.Category.SUITE).count();
        long totalBookings = manager.getAllBookings().size();

        JPanel statsRow = new JPanel(new GridLayout(1, 4, 10, 0));
        statsRow.setBackground(BG);
        statsRow.add(makeStat("Standard Rooms", String.valueOf(std), STANDARD_CLR));
        statsRow.add(makeStat("Deluxe Rooms", String.valueOf(dlx), DELUXE_CLR));
        statsRow.add(makeStat("Suites", String.valueOf(ste), SUITE_CLR));
        statsRow.add(makeStat("Total Bookings", String.valueOf(totalBookings), PRIMARY));

        JPanel top = new JPanel(new BorderLayout(5, 5));
        top.setBackground(BG);
        top.add(legend, BorderLayout.NORTH);
        top.add(statsRow, BorderLayout.CENTER);

        outer.add(top, BorderLayout.NORTH);
        outer.add(new JScrollPane(table), BorderLayout.CENTER);
        return outer;
    }

    // ──────────── DIALOGS ────────────
    private void openBookingDialog(Room room, String checkInStr, String checkOutStr) {
        JDialog dlg = new JDialog(this, "Book Room " + room.getRoomNumber(), true);
        dlg.setSize(480, 400);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(CARD_BG);
        form.setBorder(new EmptyBorder(20, 30, 20, 30));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(8, 8, 8, 8);
        gc.anchor = GridBagConstraints.WEST;
        gc.fill = GridBagConstraints.HORIZONTAL;

        // Room info banner
        gc.gridx = 0; gc.gridy = 0; gc.gridwidth = 2;
        JLabel info = new JLabel("Room " + room.getRoomNumber() + " — " + room.getCategory() + " | ₹" + room.getPricePerNight() + "/night");
        info.setFont(new Font("Segoe UI", Font.BOLD, 14));
        info.setForeground(PRIMARY);
        info.setBorder(new CompoundBorder(new MatteBorder(0, 0, 2, 0, ACCENT), new EmptyBorder(0, 0, 10, 0)));
        form.add(info, gc);
        gc.gridwidth = 1;

        String[] labels = {"Guest Name:", "Phone:", "Check-in:", "Check-out:"};
        JTextField[] fields = {
                new JTextField(20), new JTextField(20),
                new JTextField(checkInStr, 20), new JTextField(checkOutStr, 20)
        };

        for (int i = 0; i < labels.length; i++) {
            gc.gridx = 0; gc.gridy = i + 1;
            form.add(makeLabel(labels[i]), gc);
            gc.gridx = 1;
            styleField(fields[i]);
            form.add(fields[i], gc);
        }

        JLabel totalLabel = new JLabel("Total: —");
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        totalLabel.setForeground(SUCCESS);
        gc.gridx = 0; gc.gridy = 5; gc.gridwidth = 2;
        form.add(totalLabel, gc);

        // Update total on date change
        ActionListener updateTotal = e -> {
            try {
                LocalDate ci = LocalDate.parse(fields[2].getText().trim());
                LocalDate co = LocalDate.parse(fields[3].getText().trim());
                if (co.isAfter(ci)) {
                    long nights = java.time.temporal.ChronoUnit.DAYS.between(ci, co);
                    totalLabel.setText("Total: ₹" + (nights * room.getPricePerNight()) + " (" + nights + " nights)");
                }
            } catch (Exception ignored) {}
        };
        fields[2].addActionListener(updateTotal);
        fields[3].addActionListener(updateTotal);

        JButton confirmBtn = makeButton("Confirm Booking", ACCENT, PRIMARY);
        confirmBtn.addActionListener(e -> {
            String name = fields[0].getText().trim();
            String phone = fields[1].getText().trim();
            if (name.isEmpty() || phone.isEmpty()) { showError("Name and phone are required."); return; }
            try {
                LocalDate ci = LocalDate.parse(fields[2].getText().trim());
                LocalDate co = LocalDate.parse(fields[3].getText().trim());
                if (!co.isAfter(ci)) { showError("Check-out must be after check-in."); return; }
                if (!manager.isRoomAvailable(room, ci, co)) { showError("Room not available for these dates."); return; }
                Booking b = manager.makeBooking(name, phone, room, ci, co);
                dlg.dispose();
                showBookingSuccess(b);
                refreshTabs();
            } catch (DateTimeParseException ex) {
                showError("Invalid date format. Use YYYY-MM-DD.");
            }
        });

        gc.gridy = 6;
        form.add(confirmBtn, gc);

        dlg.add(form, BorderLayout.CENTER);
        dlg.setVisible(true);
    }

    private void openPaymentDialog(Booking b, Runnable refresh) {
        JDialog dlg = new JDialog(this, "Payment — " + b.getBookingId(), true);
        dlg.setSize(420, 380);
        dlg.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(CARD_BG);
        panel.setBorder(new EmptyBorder(25, 30, 25, 30));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(8, 6, 8, 6);
        gc.anchor = GridBagConstraints.WEST;
        gc.fill = GridBagConstraints.HORIZONTAL;

        gc.gridx = 0; gc.gridy = 0; gc.gridwidth = 2;
        JLabel heading = new JLabel("Payment Summary");
        heading.setFont(new Font("Georgia", Font.BOLD, 17));
        heading.setForeground(PRIMARY);
        panel.add(heading, gc);

        gc.gridy++; panel.add(new JSeparator(), gc);

        String[][] rows = {
                {"Guest:", b.getGuestName()},
                {"Room:", "Room " + b.getRoom().getRoomNumber() + " (" + b.getRoom().getCategory() + ")"},
                {"Check-in:", b.getCheckIn().toString()},
                {"Check-out:", b.getCheckOut().toString()},
                {"Nights:", b.getNights() + " night(s)"},
                {"Amount Due:", "₹" + b.getTotalAmount()}
        };

        for (String[] row : rows) {
            gc.gridwidth = 1; gc.gridy++;
            gc.gridx = 0;
            JLabel lbl = makeLabel(row[0]);
            panel.add(lbl, gc);
            gc.gridx = 1;
            JLabel val = new JLabel(row[1]);
            val.setFont(new Font("Segoe UI", Font.BOLD, 13));
            if (row[0].equals("Amount Due:")) val.setForeground(SUCCESS);
            panel.add(val, gc);
        }

        gc.gridy++; gc.gridx = 0; gc.gridwidth = 2;
        panel.add(makeLabel("Payment Method:"), gc);
        gc.gridy++;
        String[] methods = {"Credit Card", "Debit Card", "UPI", "Net Banking", "Cash"};
        JComboBox<String> methodBox = new JComboBox<>(methods);
        styleCombo(methodBox);
        panel.add(methodBox, gc);

        gc.gridy++;
        JButton payBtn = makeButton("Pay ₹" + b.getTotalAmount(), SUCCESS, Color.WHITE);
        payBtn.addActionListener(e -> {
            manager.processPayment(b, (String) methodBox.getSelectedItem());
            dlg.dispose();
            showInfo("✅ Payment of ₹" + b.getTotalAmount() + " received via " + methodBox.getSelectedItem() + ".\nBooking confirmed!");
            refresh.run();
        });
        panel.add(payBtn, gc);

        dlg.add(panel);
        dlg.setVisible(true);
    }

    private void showBookingDetails(Booking b) {
        String details = String.format(
                "╔══════════════════════════════════╗%n" +
                "         BOOKING CONFIRMATION         %n" +
                "╚══════════════════════════════════╝%n%n" +
                "  Booking ID   : %s%n" +
                "  Guest Name   : %s%n" +
                "  Phone        : %s%n%n" +
                "  Room Number  : %d%n" +
                "  Category     : %s%n" +
                "  Description  : %s%n%n" +
                "  Check-in     : %s%n" +
                "  Check-out    : %s%n" +
                "  Duration     : %d night(s)%n%n" +
                "  Total Amount : ₹%.2f%n" +
                "  Payment      : %s%n",
                b.getBookingId(), b.getGuestName(), b.getGuestPhone(),
                b.getRoom().getRoomNumber(), b.getRoom().getCategory(), b.getRoom().getDescription(),
                b.getCheckIn(), b.getCheckOut(), b.getNights(),
                b.getTotalAmount(),
                b.isPaymentDone() ? "✅ Paid via " + b.getPaymentMethod() : "⏳ Pending"
        );
        JTextArea ta = new JTextArea(details);
        ta.setFont(new Font("Monospaced", Font.PLAIN, 13));
        ta.setEditable(false);
        ta.setBackground(new Color(0xFAFAFA));
        JOptionPane.showMessageDialog(this, new JScrollPane(ta), "Booking Details", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showBookingSuccess(Booking b) {
        JOptionPane.showMessageDialog(this,
                "🎉 Booking Confirmed!\n\n" +
                "Booking ID: " + b.getBookingId() + "\n" +
                "Room " + b.getRoom().getRoomNumber() + " (" + b.getRoom().getCategory() + ")\n" +
                "Dates: " + b.getCheckIn() + " → " + b.getCheckOut() + "\n" +
                "Total: ₹" + b.getTotalAmount() + "\n\n" +
                "Go to 'My Bookings' to complete payment.",
                "Booking Successful", JOptionPane.INFORMATION_MESSAGE);
    }

    // ──────────── HELPERS ────────────
    private Room getRoomByNumber(int num) {
        return manager.getAllRooms().stream().filter(r -> r.getRoomNumber() == num).findFirst().orElse(null);
    }

    private void refreshTabs() {
        tabbedPane.setComponentAt(1, buildBookingsTab());
        tabbedPane.setComponentAt(2, buildRoomsTab());
    }

    private JPanel makeCard(String title) {
        JPanel card = new JPanel();
        card.setBackground(CARD_BG);
        card.setBorder(new CompoundBorder(
                new MatteBorder(0, 4, 0, 0, ACCENT),
                new CompoundBorder(new LineBorder(new Color(0xE0E0E0)), new EmptyBorder(12, 16, 12, 16))
        ));
        TitledBorder tb = BorderFactory.createTitledBorder(
                BorderFactory.createEmptyBorder(), title, TitledBorder.LEFT, TitledBorder.TOP,
                new Font("Georgia", Font.BOLD, 14), PRIMARY);
        card.setBorder(new CompoundBorder(card.getBorder(), tb));
        return card;
    }

    private JLabel makeLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lbl.setForeground(TEXT_DARK);
        return lbl;
    }

    private void styleField(JTextField f) {
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setBorder(new CompoundBorder(new LineBorder(new Color(0xCCCCCC)), new EmptyBorder(5, 8, 5, 8)));
    }

    private void styleCombo(JComboBox<?> c) {
        c.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        c.setBackground(Color.WHITE);
    }

    private JButton makeButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(9, 18, 9, 18));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(bg.darker()); }
            public void mouseExited(MouseEvent e) { btn.setBackground(bg); }
        });
        return btn;
    }

    private JTable buildTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(32);
        table.setGridColor(new Color(0xEEEEEE));
        table.setSelectionBackground(new Color(0xD6EAF8));
        table.setSelectionForeground(TEXT_DARK);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(PRIMARY);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setBorder(new EmptyBorder(4, 8, 4, 8));
        table.setShowVerticalLines(false);
        return table;
    }

    private JPanel makeStat(String label, String value, Color color) {
        JPanel p = new JPanel(new GridLayout(2, 1));
        p.setBackground(CARD_BG);
        p.setBorder(new CompoundBorder(new LineBorder(new Color(0xE0E0E0)), new EmptyBorder(12, 20, 12, 20)));
        JLabel val = new JLabel(value, SwingConstants.CENTER);
        val.setFont(new Font("Georgia", Font.BOLD, 32));
        val.setForeground(color);
        JLabel lbl = new JLabel(label, SwingConstants.CENTER);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lbl.setForeground(TEXT_MUTED);
        p.add(val); p.add(lbl);
        return p;
    }

    private JPanel makeLegendDot(Color color, String text) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        p.setBackground(BG);
        JLabel dot = new JLabel("●");
        dot.setForeground(color);
        dot.setFont(new Font("Segoe UI", Font.BOLD, 18));
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lbl.setForeground(TEXT_DARK);
        p.add(dot); p.add(lbl);
        return p;
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showInfo(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    // Button renderer for table
    static class ButtonRenderer extends JButton implements TableCellRenderer {
        ButtonRenderer(String text, Color bg) {
            setText(text);
            setBackground(bg);
            setForeground(new Color(0x1A2E4A));
            setFont(new Font("Segoe UI", Font.BOLD, 12));
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(true);
        }
        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            return this;
        }
    }

    static class ButtonEditor extends DefaultCellEditor {
        private final JButton btn;
        ButtonEditor(String text, Color bg, ActionListener listener) {
            super(new JCheckBox());
            btn = new JButton(text);
            btn.setBackground(bg);
            btn.setForeground(new Color(0x1A2E4A));
            btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
            btn.setFocusPainted(false);
            btn.setBorderPainted(false);
            btn.setOpaque(true);
            btn.addActionListener(listener);
            btn.addActionListener(e -> fireEditingStopped());
        }
        public Component getTableCellEditorComponent(JTable t, Object v, boolean s, int r, int c) { return btn; }
        public Object getCellEditorValue() { return btn.getText(); }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> new HotelGUI().setVisible(true));
    }
}
