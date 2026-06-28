import javax.swing.*;
import javax.swing.table.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.ArrayList;

public class StudentGradeTracker extends JFrame {

    // ── Data model ──────────────────────────────────────────────────────────
    static class Student {
        String name;
        ArrayList<Double> grades;

        Student(String name) {
            this.name = name;
            this.grades = new ArrayList<>();
        }

        double average() {
            if (grades.isEmpty()) return 0;
            double sum = 0;
            for (double g : grades) sum += g;
            return sum / grades.size();
        }

        double highest() {
            double max = Double.MIN_VALUE;
            for (double g : grades) if (g > max) max = g;
            return grades.isEmpty() ? 0 : max;
        }

        double lowest() {
            double min = Double.MAX_VALUE;
            for (double g : grades) if (g < min) min = g;
            return grades.isEmpty() ? 0 : min;
        }

        String letterGrade() {
            double avg = average();
            if (avg >= 90) return "A";
            if (avg >= 80) return "B";
            if (avg >= 70) return "C";
            if (avg >= 60) return "D";
            return "F";
        }

        Color gradeColor() {
            double avg = average();
            if (avg >= 90) return new Color(34, 197, 94);
            if (avg >= 80) return new Color(59, 130, 246);
            if (avg >= 70) return new Color(234, 179, 8);
            if (avg >= 60) return new Color(249, 115, 22);
            return new Color(239, 68, 68);
        }
    }

    // ── Palette ──────────────────────────────────────────────────────────────
    static final Color BG_DARK    = new Color(13, 17, 23);
    static final Color BG_CARD    = new Color(22, 27, 34);
    static final Color BG_INPUT   = new Color(33, 38, 45);
    static final Color ACCENT     = new Color(88, 166, 255);
    static final Color ACCENT_DIM = new Color(56, 139, 253, 60);
    static final Color TEXT_PRI   = new Color(230, 237, 243);
    static final Color TEXT_SEC   = new Color(125, 133, 144);
    static final Color BORDER_CLR = new Color(48, 54, 61);
    static final Color SUCCESS    = new Color(34, 197, 94);
    static final Color DANGER     = new Color(239, 68, 68);

    // ── State ────────────────────────────────────────────────────────────────
    ArrayList<Student> students = new ArrayList<>();
    int selectedIndex = -1;

    // ── UI refs ──────────────────────────────────────────────────────────────
    DefaultTableModel tableModel;
    JTable summaryTable;
    JTextField nameField, gradeField;
    JLabel avgVal, highVal, lowVal, letterVal, countVal;
    JList<String> studentList;
    DefaultListModel<String> listModel;
    JPanel statsPanel;
    JLabel statusLabel;

    // ════════════════════════════════════════════════════════════════════════
    public StudentGradeTracker() {
        super("Student Grade Tracker");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 720);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_DARK);
        setLayout(new BorderLayout(0, 0));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);

        setVisible(true);
    }

    // ── Header ───────────────────────────────────────────────────────────────
    JPanel buildHeader() {
        JPanel h = new JPanel(new BorderLayout()) {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, new Color(22, 27, 34),
                        getWidth(), 0, new Color(17, 22, 29));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(BORDER_CLR);
                g2.drawLine(0, getHeight() - 1, getWidth(), getHeight() - 1);
            }
        };
        h.setOpaque(false);
        h.setBorder(BorderFactory.createEmptyBorder(18, 28, 18, 28));

        JLabel title = new JLabel("Student Grade Tracker");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(TEXT_PRI);

        JLabel sub = new JLabel("Track, analyse, and report student performance");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        sub.setForeground(TEXT_SEC);

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.add(title);
        left.add(Box.createVerticalStrut(3));
        left.add(sub);
        h.add(left, BorderLayout.WEST);

        // class stat pills
        JPanel pills = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pills.setOpaque(false);
        countVal = pillLabel("0 Students");
        pills.add(countVal);
        h.add(pills, BorderLayout.EAST);
        return h;
    }

    JLabel pillLabel(String text) {
        JLabel l = new JLabel(text) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ACCENT_DIM);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.setColor(ACCENT);
                g2.setStroke(new BasicStroke(1));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setForeground(ACCENT);
        l.setBorder(BorderFactory.createEmptyBorder(5, 14, 5, 14));
        l.setOpaque(false);
        return l;
    }

    // ── Center ───────────────────────────────────────────────────────────────
    JSplitPane buildCenter() {
        JSplitPane sp = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                buildLeftPanel(), buildRightPanel());
        sp.setDividerLocation(320);
        sp.setDividerSize(1);
        sp.setBorder(null);
        sp.setBackground(BORDER_CLR);
        return sp;
    }

    // ── Left panel ───────────────────────────────────────────────────────────
    JPanel buildLeftPanel() {
        JPanel p = new JPanel(new BorderLayout(0, 0));
        p.setBackground(BG_CARD);
        p.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        // Add student section
        JPanel addSec = buildCard("Add Student");
        addSec.setLayout(new BoxLayout(addSec, BoxLayout.Y_AXIS));

        nameField = styledField("Student name…");
        addSec.add(label("Name"));
        addSec.add(Box.createVerticalStrut(6));
        addSec.add(nameField);
        addSec.add(Box.createVerticalStrut(14));

        gradeField = styledField("Grade (0 – 100)…");
        addSec.add(label("Grade"));
        addSec.add(Box.createVerticalStrut(6));
        addSec.add(gradeField);
        addSec.add(Box.createVerticalStrut(16));

        JPanel btnRow = new JPanel(new GridLayout(1, 2, 8, 0));
        btnRow.setOpaque(false);
        btnRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        JButton addStudentBtn = accentBtn("＋ Add Student", ACCENT);
        JButton addGradeBtn   = accentBtn("＋ Add Grade",   SUCCESS);
        addStudentBtn.addActionListener(e -> addStudent());
        addGradeBtn.addActionListener(e -> addGrade());
        btnRow.add(addStudentBtn);
        btnRow.add(addGradeBtn);
        addSec.add(btnRow);

        // Student list
        JPanel listSec = buildCard("Students");
        listSec.setLayout(new BorderLayout(0, 8));

        listModel = new DefaultListModel<>();
        studentList = new JList<>(listModel);
        studentList.setBackground(BG_INPUT);
        studentList.setForeground(TEXT_PRI);
        studentList.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        studentList.setSelectionBackground(ACCENT_DIM);
        studentList.setSelectionForeground(ACCENT);
        studentList.setFixedCellHeight(36);
        studentList.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        studentList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) selectStudent(studentList.getSelectedIndex());
        });
        JScrollPane sp = darkScroll(studentList);
        sp.setPreferredSize(new Dimension(0, 200));
        listSec.add(sp, BorderLayout.CENTER);

        JButton delBtn = accentBtn("🗑  Remove Selected", DANGER);
        delBtn.addActionListener(e -> removeStudent());
        listSec.add(delBtn, BorderLayout.SOUTH);

        JPanel left = new JPanel();
        left.setBackground(BG_CARD);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        left.add(addSec);
        left.add(Box.createVerticalStrut(12));
        left.add(listSec);
        left.add(Box.createVerticalGlue());

        p.add(left, BorderLayout.CENTER);
        return p;
    }

    // ── Right panel ──────────────────────────────────────────────────────────
    JPanel buildRightPanel() {
        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setBackground(BG_DARK);
        p.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        // Stats row
        statsPanel = new JPanel(new GridLayout(1, 4, 12, 0));
        statsPanel.setOpaque(false);
        statsPanel.setPreferredSize(new Dimension(0, 100));

        avgVal    = statCard("Average",  "—",  ACCENT);
        highVal   = statCard("Highest",  "—",  SUCCESS);
        lowVal    = statCard("Lowest",   "—",  new Color(249, 115, 22));
        letterVal = statCard("Grade",    "—",  new Color(168, 85, 247));
        p.add(statsPanel, BorderLayout.NORTH);

        // Summary table
        JPanel tableSec = buildCard("All Students — Summary Report");
        tableSec.setLayout(new BorderLayout(0, 10));

        String[] cols = {"#", "Name", "Grades", "Average", "Highest", "Lowest", "Letter"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        summaryTable = new JTable(tableModel) {
            public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                c.setBackground(row % 2 == 0 ? BG_INPUT : BG_CARD);
                c.setForeground(TEXT_PRI);
                if (isRowSelected(row)) {
                    c.setBackground(ACCENT_DIM);
                    c.setForeground(ACCENT);
                }
                return c;
            }
        };
        styleTable(summaryTable);
        tableSec.add(darkScroll(summaryTable), BorderLayout.CENTER);

        // Export/Clear row
        JPanel actRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actRow.setOpaque(false);
        JButton clearBtn  = ghostBtn("Clear All");
        JButton reportBtn = accentBtn("📋 Print Report", ACCENT);
        clearBtn.addActionListener(e -> clearAll());
        reportBtn.addActionListener(e -> printReport());
        actRow.add(clearBtn);
        actRow.add(reportBtn);
        tableSec.add(actRow, BorderLayout.SOUTH);

        p.add(tableSec, BorderLayout.CENTER);
        return p;
    }

    // ── Status bar ───────────────────────────────────────────────────────────
    JPanel buildStatusBar() {
        JPanel sb = new JPanel(new BorderLayout());
        sb.setBackground(BG_CARD);
        sb.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_CLR));
        sb.setPreferredSize(new Dimension(0, 32));
        statusLabel = new JLabel("  Ready — add a student to get started.");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(TEXT_SEC);
        sb.add(statusLabel, BorderLayout.WEST);
        return sb;
    }

    // ── Component helpers ─────────────────────────────────────────────────────
    JPanel buildCard(String title) {
        JPanel card = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(BORDER_CLR);
                g2.setStroke(new BasicStroke(1));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        if (title != null && !title.isEmpty()) {
            JLabel lbl = new JLabel(title);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
            lbl.setForeground(TEXT_PRI);
            lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
            lbl.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
            card.add(lbl);
            JSeparator sep = new JSeparator();
            sep.setForeground(BORDER_CLR);
            sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
            card.add(sep);
            card.add(Box.createVerticalStrut(10));
        }
        return card;
    }

    JLabel statCard(String title, String val, Color accent) {
        JLabel card = new JLabel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 40));
                g2.fillRoundRect(0, getHeight() - 4, getWidth(), 4, 0, 0);
                g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 80));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();

                FontMetrics fm1 = g.getFontMetrics(new Font("Segoe UI", Font.BOLD, 28));
                FontMetrics fm2 = g.getFontMetrics(new Font("Segoe UI", Font.PLAIN, 12));
                String valStr = getText();
                String titleStr = title;
                int vw = fm1.stringWidth(valStr);
                int tw = fm2.stringWidth(titleStr);
                g.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                g.setColor(TEXT_SEC);
                g.drawString(titleStr, (getWidth() - tw) / 2, 24);
                g.setFont(new Font("Segoe UI", Font.BOLD, 28));
                g.setColor(accent);
                g.drawString(valStr, (getWidth() - vw) / 2, 62);
            }
        };
        card.setText(val);
        statsPanel.add(card);
        return card;
    }

    JTextField styledField(String placeholder) {
        JTextField f = new JTextField() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty() && !isFocusOwner()) {
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setColor(TEXT_SEC);
                    g2.setFont(new Font("Segoe UI", Font.ITALIC, 13));
                    g2.drawString(placeholder, 10, getHeight() / 2 + 5);
                }
            }
        };
        f.setBackground(BG_INPUT);
        f.setForeground(TEXT_PRI);
        f.setCaretColor(ACCENT);
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_CLR, 1, true),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        f.setAlignmentX(Component.LEFT_ALIGNMENT);

        // highlight on focus
        f.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                f.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(ACCENT, 1, true),
                        BorderFactory.createEmptyBorder(8, 10, 8, 10)));
            }
            public void focusLost(FocusEvent e) {
                f.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER_CLR, 1, true),
                        BorderFactory.createEmptyBorder(8, 10, 8, 10)));
            }
        });
        f.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) addGrade();
            }
        });
        return f;
    }

    JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setForeground(TEXT_SEC);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    JButton accentBtn(String text, Color color) {
        JButton b = new JButton(text) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) g2.setColor(color.darker());
                else if (getModel().isRollover()) g2.setColor(color.brighter());
                else g2.setColor(color);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setForeground(Color.WHITE);
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        return b;
    }

    JButton ghostBtn(String text) {
        JButton b = new JButton(text) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isRollover()) g2.setColor(new Color(255, 255, 255, 15));
                else g2.setColor(new Color(0, 0, 0, 0));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(BORDER_CLR);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        b.setForeground(TEXT_SEC);
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        return b;
    }

    void styleTable(JTable t) {
        t.setBackground(BG_INPUT);
        t.setForeground(TEXT_PRI);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        t.setRowHeight(36);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 2));
        t.setSelectionBackground(ACCENT_DIM);
        t.setSelectionForeground(ACCENT);
        t.setFocusable(false);
        t.getTableHeader().setBackground(BG_CARD);
        t.getTableHeader().setForeground(TEXT_SEC);
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        t.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_CLR));
        t.getTableHeader().setReorderingAllowed(false);
        t.getColumnModel().getColumn(0).setMaxWidth(40);
        t.getColumnModel().getColumn(0).setMinWidth(40);
        t.getColumnModel().getColumn(3).setMaxWidth(90);
        t.getColumnModel().getColumn(4).setMaxWidth(90);
        t.getColumnModel().getColumn(5).setMaxWidth(90);
        t.getColumnModel().getColumn(6).setMaxWidth(70);
        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < t.getColumnCount(); i++) t.getColumnModel().getColumn(i).setCellRenderer(center);
        // left-align name
        DefaultTableCellRenderer left = new DefaultTableCellRenderer();
        left.setHorizontalAlignment(SwingConstants.LEFT);
        t.getColumnModel().getColumn(1).setCellRenderer(left);
        t.getColumnModel().getColumn(2).setCellRenderer(left);
    }

    JScrollPane darkScroll(JComponent c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBorder(BorderFactory.createLineBorder(BORDER_CLR, 1));
        sp.getViewport().setBackground(BG_INPUT);
        sp.setBackground(BG_INPUT);
        sp.getVerticalScrollBar().setBackground(BG_INPUT);
        sp.getHorizontalScrollBar().setBackground(BG_INPUT);
        return sp;
    }

    // ── Logic ─────────────────────────────────────────────────────────────────
    void addStudent() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) { status("⚠  Enter a student name.", DANGER); return; }
        for (Student s : students)
            if (s.name.equalsIgnoreCase(name)) { status("⚠  Student '" + name + "' already exists.", DANGER); return; }
        Student s = new Student(name);
        students.add(s);
        listModel.addElement(name);
        nameField.setText("");
        studentList.setSelectedIndex(students.size() - 1);
        refreshTable();
        status("✓  Added student: " + name, SUCCESS);
    }

    void addGrade() {
        if (selectedIndex < 0) { status("⚠  Select a student first.", DANGER); return; }
        String txt = gradeField.getText().trim();
        try {
            double g = Double.parseDouble(txt);
            if (g < 0 || g > 100) throw new NumberFormatException();
            students.get(selectedIndex).grades.add(g);
            gradeField.setText("");
            refreshTable();
            refreshStats();
            status("✓  Grade " + String.format("%.1f", g) + " added to " + students.get(selectedIndex).name, SUCCESS);
        } catch (NumberFormatException ex) {
            status("⚠  Enter a valid grade between 0 and 100.", DANGER);
        }
    }

    void removeStudent() {
        if (selectedIndex < 0) { status("⚠  No student selected.", DANGER); return; }
        String name = students.get(selectedIndex).name;
        students.remove(selectedIndex);
        listModel.remove(selectedIndex);
        selectedIndex = -1;
        refreshTable();
        clearStats();
        status("🗑  Removed student: " + name, TEXT_SEC);
    }

    void selectStudent(int idx) {
        selectedIndex = idx;
        if (idx >= 0 && idx < students.size()) {
            refreshStats();
            status("Selected: " + students.get(idx).name + "  (" + students.get(idx).grades.size() + " grade(s))", TEXT_SEC);
        } else clearStats();
    }

    void clearAll() {
        if (students.isEmpty()) return;
        int r = JOptionPane.showConfirmDialog(this,
                "Remove all students and grades?", "Clear All",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (r == JOptionPane.YES_OPTION) {
            students.clear();
            listModel.clear();
            selectedIndex = -1;
            refreshTable();
            clearStats();
            status("All data cleared.", TEXT_SEC);
        }
    }

    void refreshTable() {
        tableModel.setRowCount(0);
        for (int i = 0; i < students.size(); i++) {
            Student s = students.get(i);
            String gradesStr = s.grades.isEmpty() ? "—" :
                    s.grades.stream().map(g -> String.format("%.0f", g))
                            .reduce((a, b) -> a + ", " + b).orElse("");
            tableModel.addRow(new Object[]{
                    i + 1,
                    s.name,
                    gradesStr,
                    s.grades.isEmpty() ? "—" : String.format("%.1f", s.average()),
                    s.grades.isEmpty() ? "—" : String.format("%.1f", s.highest()),
                    s.grades.isEmpty() ? "—" : String.format("%.1f", s.lowest()),
                    s.grades.isEmpty() ? "—" : s.letterGrade()
            });
        }
        countVal.setText(students.size() + " Student" + (students.size() == 1 ? "" : "s"));
        countVal.repaint();
    }

    void refreshStats() {
        if (selectedIndex < 0 || selectedIndex >= students.size()) { clearStats(); return; }
        Student s = students.get(selectedIndex);
        if (s.grades.isEmpty()) { clearStats(); return; }
        avgVal.setText(String.format("%.1f", s.average()));
        highVal.setText(String.format("%.1f", s.highest()));
        lowVal.setText(String.format("%.1f", s.lowest()));
        letterVal.setText(s.letterGrade());
        statsPanel.repaint();
    }

    void clearStats() {
        avgVal.setText("—"); highVal.setText("—");
        lowVal.setText("—"); letterVal.setText("—");
        statsPanel.repaint();
    }

    void status(String msg, Color c) {
        statusLabel.setText("  " + msg);
        statusLabel.setForeground(c);
    }

    void printReport() {
        if (students.isEmpty()) { status("⚠  No data to report.", DANGER); return; }
        StringBuilder sb = new StringBuilder();
        sb.append("╔══════════════════════════════════════════════════════╗\n");
        sb.append("║          STUDENT GRADE TRACKER — FULL REPORT         ║\n");
        sb.append("╠══════════════════════════════════════════════════════╣\n");
        sb.append(String.format("║  Total students: %-35s║\n", students.size()));
        sb.append("╠══════════════════════════════════════════════════════╣\n");
        for (Student s : students) {
            sb.append(String.format("║  %-20s  Avg: %5.1f  Hi: %5.1f  Lo: %5.1f  %s  ║\n",
                    s.name.length() > 20 ? s.name.substring(0, 20) : s.name,
                    s.grades.isEmpty() ? 0 : s.average(),
                    s.grades.isEmpty() ? 0 : s.highest(),
                    s.grades.isEmpty() ? 0 : s.lowest(),
                    s.grades.isEmpty() ? "-" : s.letterGrade()));
        }
        sb.append("╚══════════════════════════════════════════════════════╝\n");
        JTextArea ta = new JTextArea(sb.toString());
        ta.setFont(new Font("Monospaced", Font.PLAIN, 13));
        ta.setEditable(false);
        ta.setBackground(BG_CARD);
        ta.setForeground(TEXT_PRI);
        JScrollPane sp = new JScrollPane(ta);
        sp.setPreferredSize(new Dimension(560, 380));
        JOptionPane.showMessageDialog(this, sp, "Summary Report", JOptionPane.PLAIN_MESSAGE);
        status("Report generated for " + students.size() + " student(s).", SUCCESS);
    }

    // ── Entry point ───────────────────────────────────────────────────────────
    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}
        SwingUtilities.invokeLater(StudentGradeTracker::new);
    }
}