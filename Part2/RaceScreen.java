import javax.swing.*;
import java.awt.*;

/**
 * Live race screen for the Typing Race Simulator.
 * Demonstrates: JProgressBar, JLabel, Swing Timer, ActionListener,
 * BorderLayout, GridLayout, and updating components dynamically.
 *
 * @author Rao Khan
 * @version 25/04/2026
 */
public class RaceScreen extends JFrame {

    // Race constants
    private static final int PASSAGE_LENGTH    = 40;
    private static final int BURNOUT_DURATION  = 3;
    private static final int SLIDE_BACK_AMOUNT = 2;

    // Typist state
    private String[] names        = new String[3];
    private int[]    progress     = new int[3];
    private boolean[] burntOut    = new boolean[3];
    private int[]    burnoutLeft  = new int[3];

    // Race options
    private boolean autocorrect;

    // UI components
    private JProgressBar[] bars        = new JProgressBar[3];
    private JLabel[]       statusLabels = new JLabel[3];
    private JLabel         turnLabel;
    private JButton        pauseButton;
    private Timer          raceTimer;
    private int            turn = 0;
    private boolean        paused = false;

    /**
     * Creates and displays the race window.
     *
     * @param n1          name of typist 1
     * @param n2          name of typist 2
     * @param n3          name of typist 3
     * @param autocorrect whether slideBack is halved
     */
    public RaceScreen(String n1, String n2, String n3, boolean autocorrect) {
        names[0] = n1;  names[1] = n2;  names[2] = n3;
        this.autocorrect = autocorrect;

        setTitle("Typing Race - Race!");
        setSize(500, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // ── Title ─────────────────────────────────────────────────────────
        JLabel title = new JLabel("RACE IN PROGRESS", SwingConstants.CENTER);
        title.setFont(new Font("Monospaced", Font.BOLD, 16));
        add(title, BorderLayout.NORTH);

        // ── Three typist lanes using GridLayout ───────────────────────────
        JPanel lanesPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        lanesPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        Color[] colours = {
            new Color(70, 130, 220),
            new Color(60, 180, 80),
            new Color(220, 80, 80)
        };

        for (int i = 0; i < 3; i++) {
            JPanel lane = new JPanel(new BorderLayout(8, 0));
            lane.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

            JLabel nameLabel = new JLabel("  " + names[i]);
            nameLabel.setFont(new Font("Monospaced", Font.BOLD, 12));
            nameLabel.setForeground(colours[i]);
            nameLabel.setPreferredSize(new Dimension(150, 20));

            bars[i] = new JProgressBar(0, PASSAGE_LENGTH);
            bars[i].setStringPainted(true);
            bars[i].setString("0 / " + PASSAGE_LENGTH);
            bars[i].setForeground(colours[i]);

            statusLabels[i] = new JLabel("  Ready");
            statusLabels[i].setFont(new Font("Monospaced", Font.PLAIN, 11));
            statusLabels[i].setPreferredSize(new Dimension(120, 20));

            lane.add(nameLabel,     BorderLayout.WEST);
            lane.add(bars[i],       BorderLayout.CENTER);
            lane.add(statusLabels[i], BorderLayout.EAST);
            lanesPanel.add(lane);
        }
        add(lanesPanel, BorderLayout.CENTER);

        // ── Bottom bar: turn counter + pause button ────────────────────────
        turnLabel = new JLabel("Turn 0" + (autocorrect ? "  [Autocorrect ON]" : ""),
                               SwingConstants.CENTER);
        turnLabel.setFont(new Font("Monospaced", Font.PLAIN, 12));

        pauseButton = new JButton("Pause");
        pauseButton.setFont(new Font("Monospaced", Font.PLAIN, 12));

        // ActionListener using anonymous inner class (as shown in lectures)
        pauseButton.addActionListener(e -> {
            paused = !paused;
            if (paused) { raceTimer.stop();  pauseButton.setText("Resume"); }
            else        { raceTimer.start(); pauseButton.setText("Pause");  }
        });

        JPanel south = new JPanel(new BorderLayout());
        south.add(turnLabel,   BorderLayout.CENTER);
        south.add(pauseButton, BorderLayout.EAST);
        add(south, BorderLayout.SOUTH);

        setVisible(true);

        // Start the race timer — fires every 300ms
        raceTimer = new Timer(300, e -> tick());
        raceTimer.start();
    }

    /**
     * Advances the race by one turn.
     * Called automatically by the Swing Timer every 300ms.
     */
    private void tick() {
        turn++;

        for (int i = 0; i < 3; i++) {
            advanceTypist(i);
        }

        updateDisplay();

        // Check for a winner
        for (int i = 0; i < 3; i++) {
            if (progress[i] >= PASSAGE_LENGTH) {
                raceTimer.stop();
                // Show results in a JOptionPane dialog
                JOptionPane.showMessageDialog(this,
                    "Winner: " + names[i] + "!\n\n" + buildSummary(),
                    "Race Over",
                    JOptionPane.INFORMATION_MESSAGE);
                dispose();
                new SetupScreen(); // return to setup
                return;
            }
        }
    }

    /**
     * Simulates one turn for the typist at the given index.
     * Uses Math.random() for typing, mistype, and burnout checks.
     */
    private void advanceTypist(int i) {
        if (burntOut[i]) {
            burnoutLeft[i]--;
            if (burnoutLeft[i] == 0) burntOut[i] = false;
            return;
        }

        double accuracy = getAccuracy(i);

        // Type a character if random roll is within accuracy
        if (Math.random() < accuracy) {
            progress[i]++;
        }

        // Mistype — more likely for lower accuracy
        if (Math.random() < (1.0 - accuracy) * 0.3) {
            int slide = autocorrect ? 1 : SLIDE_BACK_AMOUNT;
            progress[i] = Math.max(0, progress[i] - slide);
        }

        // Burnout — risk scales with accuracy squared
        if (Math.random() < 0.05 * accuracy * accuracy) {
            burntOut[i]   = true;
            burnoutLeft[i] = BURNOUT_DURATION;
        }
    }

    /** Returns a base accuracy for each typist seat. */
    private double getAccuracy(int i) {
        double[] accuracies = {0.85, 0.60, 0.30};
        return accuracies[i];
    }

    /** Updates all progress bars and status labels each turn. */
    private void updateDisplay() {
        turnLabel.setText("Turn " + turn + (autocorrect ? "  [Autocorrect ON]" : ""));
        for (int i = 0; i < 3; i++) {
            bars[i].setValue(progress[i]);
            bars[i].setString(progress[i] + " / " + PASSAGE_LENGTH);
            if (burntOut[i]) {
                statusLabels[i].setText("BURNT OUT(" + burnoutLeft[i] + ")");
                statusLabels[i].setForeground(Color.RED);
            } else {
                statusLabels[i].setText("  typing...");
                statusLabels[i].setForeground(Color.DARK_GRAY);
            }
        }
    }

    /** Builds a short summary string for the results dialog. */
    private String buildSummary() {
        StringBuilder sb = new StringBuilder("Final positions:\n");
        for (int i = 0; i < 3; i++) {
            sb.append(names[i])
              .append("  —  ")
              .append(progress[i])
              .append(" / ")
              .append(PASSAGE_LENGTH)
              .append(" chars\n");
        }
        return sb.toString();
    }
}
