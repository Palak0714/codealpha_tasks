import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * ChatBotGUI
 * ----------
 * Real-time chat interface for ChatBotEngine, built with Java Swing.
 * Features:
 *   - Chat-bubble style messages (user bubbles on the right, bot on the left)
 *   - Quick-reply buttons for common FAQs
 *   - Simulated "typing..." indicator for a more natural feel
 *   - Enter-to-send and a styled Send button
 *   - Live stats footer (matched vs. unknown questions handled)
 */
public class ChatBotGUI extends JFrame {

    private static final Color BG_COLOR        = new Color(0xF1, 0xF4, 0xF9);
    private static final Color HEADER_COLOR    = new Color(0x2E, 0x3A, 0x59);
    private static final Color USER_BUBBLE     = new Color(0x4C, 0x8B, 0xF5);
    private static final Color BOT_BUBBLE      = new Color(0xFF, 0xFF, 0xFF);
    private static final Color USER_TEXT       = Color.WHITE;
    private static final Color BOT_TEXT        = new Color(0x20, 0x20, 0x20);
    private static final Color ACCENT          = new Color(0x4C, 0x8B, 0xF5);

    private final ChatBotEngine engine;
    private final JPanel chatContainer;
    private final JScrollPane scrollPane;
    private final JTextField inputField;
    private final JLabel statusLabel;
    private final SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a");

    public ChatBotGUI() {
        super("JavaBot — AI Chat Assistant");
        engine = new ChatBotEngine("knowledge_base.txt");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(480, 680);
        setMinimumSize(new Dimension(380, 500));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_COLOR);
        setLayout(new BorderLayout());

        add(buildHeader(), BorderLayout.NORTH);

        chatContainer = new JPanel();
        chatContainer.setLayout(new BoxLayout(chatContainer, BoxLayout.Y_AXIS));
        chatContainer.setBackground(BG_COLOR);
        chatContainer.setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 10));

        scrollPane = new JScrollPane(chatContainer);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setBackground(BG_COLOR);
        add(scrollPane, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(BG_COLOR);
        bottom.add(buildQuickReplies(), BorderLayout.NORTH);

        JPanel inputBar = new JPanel(new BorderLayout(8, 0));
        inputBar.setBackground(BG_COLOR);
        inputBar.setBorder(BorderFactory.createEmptyBorder(8, 12, 12, 12));

        inputField = new JTextField();
        inputField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        inputField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xD0, 0xD5, 0xDD), 1, true),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));

        RoundedButton sendButton = new RoundedButton("Send", ACCENT, Color.WHITE);
        sendButton.setPreferredSize(new Dimension(86, 40));

        inputBar.add(inputField, BorderLayout.CENTER);
        inputBar.add(sendButton, BorderLayout.EAST);
        bottom.add(inputBar, BorderLayout.SOUTH);
        add(bottom, BorderLayout.SOUTH);

        statusLabel = new JLabel("Knowledge base loaded: " + engine.getRuleCount() + " topics");
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));
        statusLabel.setForeground(new Color(0x8A, 0x8F, 0x98));
        statusLabel.setBorder(BorderFactory.createEmptyBorder(0, 14, 4, 0));
        bottom.add(statusLabel, BorderLayout.CENTER);

        ActionListener sendAction = e -> handleSend();
        sendButton.addActionListener(sendAction);
        inputField.addActionListener(sendAction);

        addBotMessage("Hi! I'm JavaBot 🤖 — your AI assistant. Ask me about our hours, "
                + "contact details, pricing, Java programming, or just say hello!");
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setBackground(HEADER_COLOR);
        header.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JPanel avatar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ACCENT);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("SansSerif", Font.BOLD, 16));
                FontMetrics fm = g2.getFontMetrics();
                String txt = "JB";
                int tx = (getWidth() - fm.stringWidth(txt)) / 2;
                int ty = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(txt, tx, ty);
                g2.dispose();
            }
        };
        avatar.setOpaque(false);
        avatar.setPreferredSize(new Dimension(42, 42));

        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("JavaBot");
        title.setFont(new Font("SansSerif", Font.BOLD, 17));
        title.setForeground(Color.WHITE);
        JLabel subtitle = new JLabel("● Online — rule-based NLP assistant");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 11));
        subtitle.setForeground(new Color(0x9F, 0xE8, 0x9F));
        titleBox.add(title);
        titleBox.add(subtitle);

        header.add(avatar, BorderLayout.WEST);
        header.add(titleBox, BorderLayout.CENTER);
        return header;
    }

    private JPanel buildQuickReplies() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        panel.setBackground(BG_COLOR);
        String[] quick = {"What can you do?", "Working hours?", "Contact info", "Tell me a joke"};
        for (String q : quick) {
            JButton b = new JButton(q);
            b.setFocusable(false);
            b.setFont(new Font("SansSerif", Font.PLAIN, 11));
            b.setBackground(Color.WHITE);
            b.setForeground(ACCENT);
            b.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(ACCENT, 1, true),
                    BorderFactory.createEmptyBorder(5, 10, 5, 10)));
            b.addActionListener(e -> {
                inputField.setText(q);
                handleSend();
            });
            panel.add(b);
        }
        return panel;
    }

    private void handleSend() {
        String text = inputField.getText().trim();
        if (text.isEmpty()) return;
        addUserMessage(text);
        inputField.setText("");
        inputField.requestFocusInWindow();
        showTypingIndicator(text);
    }

    /** Simulates the bot "typing" for realism, then shows the real reply. */
    private void showTypingIndicator(String userText) {
        JPanel typingBubble = createBubble("Typing...", false, true);
        chatContainer.add(typingBubble);
        chatContainer.add(Box.createVerticalStrut(6));
        scrollToBottom();

        Timer timer = new Timer(550, e -> {
            chatContainer.remove(typingBubble);
            String reply = engine.getResponse(userText);
            addBotMessage(reply);
            updateStatus();
        });
        timer.setRepeats(false);
        timer.start();
    }

    private void addUserMessage(String text) {
        chatContainer.add(createBubble(text, true, false));
        chatContainer.add(Box.createVerticalStrut(6));
        scrollToBottom();
    }

    private void addBotMessage(String text) {
        chatContainer.add(createBubble(text, false, false));
        chatContainer.add(Box.createVerticalStrut(6));
        scrollToBottom();
    }

    private void updateStatus() {
        statusLabel.setText("Answered: " + engine.getMatchedCount()
                + "  |  Learning log entries: " + engine.getUnknownCount());
    }

    private void scrollToBottom() {
        chatContainer.revalidate();
        chatContainer.repaint();
        SwingUtilities.invokeLater(() -> {
            JScrollBar bar = scrollPane.getVerticalScrollBar();
            bar.setValue(bar.getMaximum());
        });
    }

    /** Builds one chat bubble row (aligned left for the bot, right for the user). */
    private JPanel createBubble(String text, boolean isUser, boolean isTyping) {
        JPanel row = new JPanel();
        row.setOpaque(false);
        row.setLayout(new FlowLayout(isUser ? FlowLayout.RIGHT : FlowLayout.LEFT, 0, 0));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        Color bg = isUser ? USER_BUBBLE : BOT_BUBBLE;
        Color fg = isUser ? USER_TEXT : BOT_TEXT;

        RoundedPanel bubble = new RoundedPanel(18, bg);
        bubble.setLayout(new BoxLayout(bubble, BoxLayout.Y_AXIS));
        bubble.setBorder(BorderFactory.createEmptyBorder(10, 14, 8, 14));

        String safe = text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        JLabel msgLabel = new JLabel("<html><div style='width:230px;'>" + safe + "</div></html>");
        msgLabel.setFont(new Font("SansSerif", isTyping ? Font.ITALIC : Font.PLAIN, 14));
        msgLabel.setForeground(isTyping ? new Color(0x99, 0x9D, 0xA3) : fg);
        bubble.add(msgLabel);

        if (!isTyping) {
            JLabel timeLabel = new JLabel(timeFormat.format(new Date()));
            timeLabel.setFont(new Font("SansSerif", Font.PLAIN, 9));
            timeLabel.setForeground(isUser ? new Color(0xE3, 0xEC, 0xFB) : new Color(0xAA, 0xAA, 0xAA));
            timeLabel.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));
            bubble.add(timeLabel);
        }

        row.add(bubble);
        return row;
    }

    /** A JPanel that paints itself as a rounded rectangle (used for chat bubbles). */
    private static class RoundedPanel extends JPanel {
        private final int radius;
        private final Color bg;

        RoundedPanel(int radius, Color bg) {
            this.radius = radius;
            this.bg = bg;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2.setColor(new Color(0, 0, 0, 15));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** A JButton that paints itself as a rounded, filled button. */
    private static class RoundedButton extends JButton {
        private final Color bg;

        RoundedButton(String text, Color bg, Color fg) {
            super(text);
            this.bg = bg;
            setForeground(fg);
            setFont(new Font("SansSerif", Font.BOLD, 13));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getModel().isPressed() ? bg.darker() : bg);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) { }
            new ChatBotGUI().setVisible(true);
        });
    }
}
