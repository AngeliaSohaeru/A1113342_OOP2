import javax.swing.*;
import java.awt.*;
import java.util.Random;

public class Exercise4 extends JFrame {

    // Animation settings
    private static final int ANIMATION_TICKS = 10;
    private static final int TICK_DELAY_MS = 50;

    // Shared with DicePanel (package-private, not private)
    static final Color DARK_GREEN = new Color(0, 150, 0);

    // Initial statistics text (used in constructor and reset)
    private static final String INITIAL_STATS = "已擲 0 次，總和 0，平均 0.00";

    // GUI components
    private final JLabel topLabel;
    private final JLabel centerLabel;
    private final JButton rollButton;
    private final JButton resetButton;
    private final DicePanel dicePanel;

    // Statistics
    private int rollCount = 0;
    private int totalSum = 0;

    // Random number generator
    private final Random random = new Random();


    // ========================================
    // Constructor
    // ========================================

    public Exercise4() {

        // Window settings
        setTitle("骰子模擬器");
        setSize(400, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());


        // Top: Statistics
        topLabel = new JLabel(INITIAL_STATS, SwingConstants.CENTER);
        topLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        add(topLabel, BorderLayout.NORTH);


        // Center: Number and graphical dice
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));

        centerLabel = new JLabel("0", SwingConstants.CENTER);
        centerLabel.setFont(new Font("SansSerif", Font.BOLD, 60));
        centerLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        dicePanel = new DicePanel();
        dicePanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        centerPanel.add(Box.createVerticalGlue());
        centerPanel.add(centerLabel);
        centerPanel.add(dicePanel);
        centerPanel.add(Box.createVerticalGlue());

        add(centerPanel, BorderLayout.CENTER);


        // Bottom: Buttons
        rollButton = new JButton("擲骰子");
        resetButton = new JButton("重置");

        rollButton.setFont(new Font("SansSerif", Font.PLAIN, 18));
        resetButton.setFont(new Font("SansSerif", Font.PLAIN, 18));

        JPanel southPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        southPanel.add(rollButton);
        southPanel.add(resetButton);

        add(southPanel, BorderLayout.SOUTH);


        // Button events
        rollButton.addActionListener(e -> startRoll());
        resetButton.addActionListener(e -> resetStats());
    }


    // ========================================
    // Start dice animation
    // ========================================

    private void startRoll() {

        // Disable buttons during animation
        rollButton.setEnabled(false);
        resetButton.setEnabled(false);

        // Gray color during animation (number and dice dots)
        centerLabel.setForeground(Color.GRAY);
        dicePanel.setRolling(true);

        final int[] ticks = {0};

        Timer timer = new Timer(TICK_DELAY_MS, e -> {

            ticks[0]++;

            if (ticks[0] < ANIMATION_TICKS) {

                // Generate temporary random number
                int number = random.nextInt(6) + 1;

                centerLabel.setText(String.valueOf(number));
                dicePanel.setNumber(number);

            } else {

                // Stop animation
                ((Timer) e.getSource()).stop();

                // Generate final dice result
                int finalValue = random.nextInt(6) + 1;

                finishRoll(finalValue);
            }
        });

        timer.start();
    }


    // ========================================
    // Finish rolling and update statistics
    // ========================================

    private void finishRoll(int diceValue) {

        rollCount++;
        totalSum += diceValue;

        double average = (double) totalSum / rollCount;

        topLabel.setText(
            String.format(
                "已擲 %d 次，總和 %d，平均 %.2f",
                rollCount,
                totalSum,
                average
            )
        );

        centerLabel.setText(String.valueOf(diceValue));

        // Change number color
        if (diceValue == 6) {
            centerLabel.setForeground(DARK_GREEN);
        } else if (diceValue == 1) {
            centerLabel.setForeground(Color.RED);
        } else {
            centerLabel.setForeground(Color.BLACK);
        }

        // Animation is over: restore normal dot colors
        dicePanel.setRolling(false);
        dicePanel.setNumber(diceValue);

        // Enable buttons again
        rollButton.setEnabled(true);
        resetButton.setEnabled(true);
    }


    // ========================================
    // Reset statistics and dice
    // ========================================

    private void resetStats() {

        rollCount = 0;
        totalSum = 0;

        topLabel.setText(INITIAL_STATS);

        centerLabel.setText("0");
        centerLabel.setForeground(Color.BLACK);

        dicePanel.setRolling(false);
        dicePanel.setNumber(0);
    }


    // ========================================
    // Main method
    // ========================================

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            Exercise4 frame = new Exercise4();
            frame.setVisible(true);
        });
    }
}


// ========================================
// Graphical Dice Panel
// ========================================

class DicePanel extends JPanel {

    // Current dice value
    private int number = 0;

    // True while the roll animation is running
    private boolean rolling = false;


    public DicePanel() {

        Dimension size = new Dimension(120, 120);

        setPreferredSize(size);
        setMinimumSize(size);
        setMaximumSize(size);   // Fix: stops BoxLayout from stretching the panel

        setOpaque(false);       // Fix: no white square behind the dice
    }


    // Set dice value and redraw
    public void setNumber(int number) {
        if (number < 0 || number > 6) {
            return;
        }
        
        this.number = number;
        repaint();
    }


    // Switch gray "rolling" mode on or off
    public void setRolling(boolean rolling) {

        this.rolling = rolling;
        repaint();
    }


    // ========================================
    // Draw graphical dice
    // ========================================

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;

        g2.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        // Dice border
        g2.setColor(Color.BLACK);
        g2.fillRoundRect(10, 10, 100, 100, 15, 15);

        // White dice surface
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(15, 15, 90, 90, 12, 12);

        // Do not draw dots when number is 0
        if (number == 0) {
            return;
        }

        // Dot color
        if (rolling) {
            g2.setColor(Color.GRAY);
        } else if (number == 6) {
            g2.setColor(Exercise4.DARK_GREEN);   // Fix: was an unresolved symbol
        } else if (number == 1) {
            g2.setColor(Color.RED);
        } else {
            g2.setColor(Color.BLACK);
        }

        int size = 14;

        int left = 35;
        int center = 60;
        int right = 85;

        int top = 35;
        int middle = 60;
        int bottom = 85;

        if (number == 1) {

            drawDot(g2, center, middle, size);

        } else if (number == 2) {

            drawDot(g2, left, top, size);
            drawDot(g2, right, bottom, size);

        } else if (number == 3) {

            drawDot(g2, left, top, size);
            drawDot(g2, center, middle, size);
            drawDot(g2, right, bottom, size);

        } else if (number == 4) {

            drawDot(g2, left, top, size);
            drawDot(g2, right, top, size);
            drawDot(g2, left, bottom, size);
            drawDot(g2, right, bottom, size);

        } else if (number == 5) {

            drawDot(g2, left, top, size);
            drawDot(g2, right, top, size);
            drawDot(g2, center, middle, size);
            drawDot(g2, left, bottom, size);
            drawDot(g2, right, bottom, size);

        } else if (number == 6) {

            drawDot(g2, left, top, size);
            drawDot(g2, right, top, size);
            drawDot(g2, left, middle, size);
            drawDot(g2, right, middle, size);
            drawDot(g2, left, bottom, size);
            drawDot(g2, right, bottom, size);
        }
    }


    // Draw one dot centered at (x, y)
    private void drawDot(Graphics2D g2, int x, int y, int size) {

        g2.fillOval(x - size / 2, y - size / 2, size, size);
    }
}
