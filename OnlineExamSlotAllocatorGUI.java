import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListCellRenderer;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;

/**
 * A small Swing GUI for the Online Exam Slot Allocator.
 * Slots are stored in a hash table using double hashing; students are served
 * from an arrival-order queue.
 */
public class OnlineExamSlotAllocatorGUI extends JFrame {
    private static final int SIZE = 10;

    // 0 = never used, -1 = deleted, positive values = student IDs.
    private final int[] table = new int[SIZE];
    private final Deque<Integer> waitingQueue = new ArrayDeque<Integer>();

    private final JTextField studentIdField = new JTextField();
    private final JPanel slotGrid = new JPanel(new GridLayout(2, 5, 12, 12));
    private final List<JPanel> slotCards = new ArrayList<JPanel>();
    private final DefaultListModel<String> queueModel = new DefaultListModel<String>();
    private final JList<String> queueList = new JList<String>(queueModel);

    private final JLabel allocatedValue = new JLabel("00");
    private final JLabel openValue = new JLabel("10");
    private final JLabel waitingValue = new JLabel("00");
    private final JLabel feedbackLabel = new JLabel("Ready. Enter a student ID to manage an exam slot.");
    private int highlightedSlot = -1;

    private static final Color INK = new Color(24, 38, 61);
    private static final Color MUTED = new Color(104, 119, 140);
    private static final Color BLUE = new Color(49, 102, 210);
    private static final Color GREEN = new Color(27, 135, 101);
    private static final Color RED = new Color(190, 68, 72);
    private static final Color PALE = new Color(244, 247, 251);
    private static final Color BORDER = new Color(225, 231, 239);

    public OnlineExamSlotAllocatorGUI() {
        super("Online Exam Slot Allocator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1020, 700));
        setSize(1180, 780);
        setLocationRelativeTo(null);
        getContentPane().setBackground(PALE);
        setLayout(new BorderLayout());
        add(buildHeader(), BorderLayout.NORTH);
        add(buildMainContent(), BorderLayout.CENTER);
        add(buildFeedbackBar(), BorderLayout.SOUTH);
        refreshView();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(INK);
        header.setBorder(new EmptyBorder(22, 30, 22, 30));

        JPanel titles = new JPanel(new GridLayout(2, 1, 0, 4));
        titles.setOpaque(false);
        JLabel title = new JLabel("Online Exam Slot Allocator");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 23));
        JLabel subtitle = new JLabel("Manage student slots and exam check-in order");
        subtitle.setForeground(new Color(190, 203, 222));
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        titles.add(title);
        titles.add(subtitle);
        header.add(titles, BorderLayout.WEST);

        JLabel capacity = new JLabel("10 SLOTS  /  FIFO QUEUE");
        capacity.setForeground(new Color(216, 226, 241));
        capacity.setFont(new Font("Segoe UI", Font.BOLD, 11));
        header.add(capacity, BorderLayout.EAST);
        return header;
    }

    private JPanel buildMainContent() {
        JPanel content = new JPanel(new BorderLayout(16, 16));
        content.setBackground(PALE);
        content.setBorder(new EmptyBorder(18, 22, 16, 22));
        content.add(buildStats(), BorderLayout.NORTH);

        JPanel columns = new JPanel(new GridLayout(1, 2, 16, 0));
        columns.setBackground(PALE);
        columns.add(buildSlotsPanel());
        columns.add(buildManagementPanel());
        content.add(columns, BorderLayout.CENTER);
        return content;
    }

    private JPanel buildStats() {
        JPanel stats = new JPanel(new GridLayout(1, 3, 12, 0));
        stats.setBackground(PALE);
        stats.setPreferredSize(new Dimension(100, 84));
        stats.add(statCard("ALLOCATED", allocatedValue, BLUE));
        stats.add(statCard("OPEN SLOTS", openValue, GREEN));
        stats.add(statCard("WAITING IN QUEUE", waitingValue, INK));
        return stats;
    }

    private JPanel statCard(String caption, JLabel value, Color accent) {
        JPanel card = new JPanel(new BorderLayout(4, 2));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER), new EmptyBorder(10, 15, 10, 15)));
        JLabel label = new JLabel(caption);
        label.setForeground(MUTED);
        label.setFont(new Font("Segoe UI", Font.BOLD, 10));
        value.setForeground(accent);
        value.setFont(new Font("Segoe UI", Font.BOLD, 23));
        card.add(label, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildSlotsPanel() {
        JPanel panel = cardPanel();
        panel.setLayout(new BorderLayout(0, 14));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER), new EmptyBorder(18, 18, 18, 18)));
        panel.add(sectionHeading("Exam slots", "Select a student to see their assigned slot."), BorderLayout.NORTH);

        slotGrid.setOpaque(false);
        slotGrid.setBorder(new EmptyBorder(3, 0, 3, 0));
        for (int i = 0; i < SIZE; i++) {
            JPanel slotCard = new JPanel(new BorderLayout(4, 7));
            slotCard.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER), new EmptyBorder(12, 12, 12, 10)));
            JLabel slotNo = new JLabel("Slot " + englishDigits(i + 1));
            slotNo.setForeground(MUTED);
            slotNo.setFont(new Font("Segoe UI", Font.BOLD, 10));
            JLabel status = new JLabel("OPEN");
            status.setFont(new Font("Segoe UI", Font.BOLD, 10));
            JLabel student = new JLabel("Available");
            student.setFont(new Font("Segoe UI", Font.BOLD, 14));
            slotCard.add(slotNo, BorderLayout.NORTH);
            slotCard.add(student, BorderLayout.CENTER);
            slotCard.add(status, BorderLayout.SOUTH);
            slotCards.add(slotCard);
            slotGrid.add(slotCard);
        }
        panel.add(slotGrid, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildManagementPanel() {
        JPanel stack = new JPanel(new GridLayout(2, 1, 0, 14));
        stack.setOpaque(false);
        stack.add(buildActionsPanel());
        stack.add(buildQueuePanel());
        return stack;
    }

    private JPanel buildActionsPanel() {
        JPanel panel = cardPanel();
        panel.setLayout(new BorderLayout(0, 12));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER), new EmptyBorder(16, 18, 16, 18)));
        panel.add(sectionHeading("Manage a student", "Use a positive numeric student ID."), BorderLayout.NORTH);

        JPanel controls = new JPanel(new BorderLayout(0, 10));
        controls.setOpaque(false);
        studentIdField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        studentIdField.setForeground(INK);
        studentIdField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER), new EmptyBorder(9, 10, 9, 10)));
        studentIdField.addActionListener(this::allocateSlot);
        controls.add(studentIdField, BorderLayout.NORTH);

        JPanel buttons = new JPanel(new GridLayout(1, 3, 8, 0));
        buttons.setOpaque(false);
        JButton allocate = actionButton("Allocate", BLUE, Color.WHITE);
        allocate.addActionListener(this::allocateSlot);
        JButton search = actionButton("Search", new Color(232, 239, 251), BLUE);
        search.addActionListener(this::searchStudent);
        JButton cancel = actionButton("Cancel", new Color(252, 236, 237), RED);
        cancel.addActionListener(this::cancelSlot);
        buttons.add(allocate);
        buttons.add(search);
        buttons.add(cancel);
        controls.add(buttons, BorderLayout.CENTER);
        panel.add(controls, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildQueuePanel() {
        JPanel panel = cardPanel();
        panel.setLayout(new BorderLayout(0, 10));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER), new EmptyBorder(16, 18, 16, 18)));
        panel.add(sectionHeading("Exam queue", "Students are served in allocation order."), BorderLayout.NORTH);

        queueList.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        queueList.setForeground(INK);
        queueList.setBackground(new Color(249, 251, 254));
        queueList.setFixedCellHeight(31);
        queueList.setCellRenderer(new QueueCellRenderer());
        JScrollPane scroll = new JScrollPane(queueList);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER));
        scroll.getViewport().setBackground(Color.WHITE);
        panel.add(scroll, BorderLayout.CENTER);

        JButton serve = actionButton("Serve next student", INK, Color.WHITE);
        serve.addActionListener(this::serveNextStudent);
        panel.add(serve, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildFeedbackBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Color.WHITE);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER), new EmptyBorder(11, 24, 11, 24)));
        feedbackLabel.setForeground(MUTED);
        feedbackLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        bar.add(feedbackLabel, BorderLayout.CENTER);
        return bar;
    }

    private JPanel sectionHeading(String heading, String description) {
        JPanel block = new JPanel(new GridLayout(2, 1, 0, 4));
        block.setOpaque(false);
        JLabel title = new JLabel(heading);
        title.setForeground(INK);
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        JLabel note = new JLabel(description);
        note.setForeground(MUTED);
        note.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        block.add(title);
        block.add(note);
        return block;
    }

    private JPanel cardPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        return panel;
    }

    private JButton actionButton(String text, Color background, Color foreground) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setForeground(foreground);
        button.setBackground(background);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(background), new EmptyBorder(9, 8, 9, 8)));
        button.setMargin(new Insets(4, 5, 4, 5));
        button.setOpaque(true);
        return button;
    }

    private void allocateSlot(ActionEvent event) {
        Integer studentId = readStudentId();
        if (studentId == null) return;

        int existing = findSlot(studentId);
        if (existing >= 0) {
            highlightedSlot = existing;
            showFeedback("Student " + englishDigits(studentId) + " already has slot " + englishDigits(existing + 1) + ".", false);
            refreshView();
            return;
        }

        int start = hash1(studentId);
        int step = hash2(studentId);
        for (int i = 0; i < SIZE; i++) {
            int slot = (start + i * step) % SIZE;
            if (table[slot] == 0 || table[slot] == -1) {
                table[slot] = studentId;
                waitingQueue.addLast(studentId);
                highlightedSlot = slot;
                showFeedback("Allocated slot " + englishDigits(slot + 1) + " to student " + englishDigits(studentId) + ".", true);
                refreshView();
                return;
            }
        }
        showFeedback("All exam slots are full. Cancel a slot before allocating another student.", false);
    }

    private void searchStudent(ActionEvent event) {
        Integer studentId = readStudentId();
        if (studentId == null) return;
        int slot = findSlot(studentId);
        if (slot < 0) {
            highlightedSlot = -1;
            showFeedback("Student " + englishDigits(studentId) + " was not found.", false);
        } else {
            highlightedSlot = slot;
            showFeedback("Student " + englishDigits(studentId) + " is assigned to slot " + englishDigits(slot + 1) + ".", true);
        }
        refreshView();
    }

    private void cancelSlot(ActionEvent event) {
        Integer studentId = readStudentId();
        if (studentId == null) return;
        int slot = findSlot(studentId);
        if (slot < 0) {
            showFeedback("Student " + englishDigits(studentId) + " was not found; no slot was cancelled.", false);
            return;
        }
        table[slot] = -1;
        waitingQueue.remove(studentId);
        highlightedSlot = -1;
        showFeedback("Cancelled slot " + englishDigits(slot + 1) + " for student " + englishDigits(studentId) + ".", true);
        refreshView();
    }

    private void serveNextStudent(ActionEvent event) {
        while (!waitingQueue.isEmpty()) {
            int studentId = waitingQueue.removeFirst();
            int slot = findSlot(studentId);
            if (slot >= 0) {
                highlightedSlot = slot;
                showFeedback("Student " + englishDigits(studentId) + " is next and ready for the exam.", true);
                refreshView();
                return;
            }
        }
        highlightedSlot = -1;
        showFeedback("There are no students waiting in the exam queue.", false);
        refreshView();
    }

    private Integer readStudentId() {
        String raw = studentIdField.getText().trim();
        if (raw.isEmpty()) {
            showFeedback("Enter a student ID first.", false);
            studentIdField.requestFocusInWindow();
            return null;
        }
        try {
            int id = Integer.parseInt(raw);
            if (id <= 0) {
                showFeedback("Student ID must be a positive integer.", false);
                studentIdField.requestFocusInWindow();
                return null;
            }
            return id;
        } catch (NumberFormatException ex) {
            showFeedback("Student ID must be a whole number within the integer range.", false);
            studentIdField.requestFocusInWindow();
            return null;
        }
    }

    private int findSlot(int studentId) {
        int start = hash1(studentId);
        int step = hash2(studentId);
        for (int i = 0; i < SIZE; i++) {
            int slot = (start + i * step) % SIZE;
            if (table[slot] == studentId) return slot;
        }
        return -1;
    }

    private int hash1(int key) {
        return Math.floorMod(key, SIZE);
    }

    // Ensure the probe step is coprime with SIZE, so every slot can be visited.
    private int hash2(int key) {
        int step = 1 + Math.floorMod(key, SIZE - 1);
        while (greatestCommonDivisor(step, SIZE) != 1) {
            step++;
            if (step >= SIZE) step = 1;
        }
        return step;
    }

    private int greatestCommonDivisor(int a, int b) {
        while (b != 0) {
            int remainder = a % b;
            a = b;
            b = remainder;
        }
        return a;
    }

    private void refreshView() {
        int allocated = 0;
        for (int i = 0; i < SIZE; i++) {
            JPanel card = slotCards.get(i);
            JLabel student = (JLabel) card.getComponent(1);
            JLabel status = (JLabel) card.getComponent(2);
            boolean occupied = table[i] > 0;
            if (occupied) {
                allocated++;
                student.setText("ID " + englishDigits(table[i]));
                student.setForeground(INK);
                status.setText("ALLOCATED");
                status.setForeground(BLUE);
                card.setBackground(new Color(242, 247, 255));
            } else {
                student.setText("Available");
                student.setForeground(MUTED);
                status.setText("OPEN");
                status.setForeground(GREEN);
                card.setBackground(Color.WHITE);
            }
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(i == highlightedSlot ? BLUE : BORDER,
                            i == highlightedSlot ? 2 : 1), new EmptyBorder(12, 12, 12, 10)));
        }
        allocatedValue.setText(String.format(Locale.ROOT, "%02d", allocated));
        openValue.setText(String.format(Locale.ROOT, "%02d", SIZE - allocated));
        waitingValue.setText(String.format(Locale.ROOT, "%02d", waitingQueue.size()));

        queueModel.clear();
        if (waitingQueue.isEmpty()) {
            queueModel.addElement("No students are waiting.");
        } else {
            int position = 1;
            for (Integer studentId : waitingQueue) {
                queueModel.addElement(String.format(Locale.ROOT, "%02d     Student ID  %d", position++, studentId));
            }
        }
        repaint();
    }

    private static String englishDigits(int value) {
        return Integer.toString(value);
    }

    private void showFeedback(String message, boolean success) {
        feedbackLabel.setText(message);
        feedbackLabel.setForeground(success ? GREEN : RED);
    }

    private static class QueueCellRenderer extends JLabel implements ListCellRenderer<String> {
        QueueCellRenderer() {
            setOpaque(true);
            setBorder(new EmptyBorder(4, 10, 4, 10));
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends String> list, String value,
                                                       int index, boolean isSelected, boolean cellHasFocus) {
            setText(value);
            setFont(new Font("Segoe UI", Font.PLAIN, 12));
            setForeground(value.startsWith("No students") ? MUTED : INK);
            setBackground(isSelected ? new Color(232, 239, 251) : Color.WHITE);
            return this;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Use Swing's default look and feel if the system style is unavailable.
            }
            new OnlineExamSlotAllocatorGUI().setVisible(true);
        });
    }
}
