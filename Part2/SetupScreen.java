import javax.swing.*;
import java.awt.*;

/**
 * Setup screen for the Typing Race Simulator.
 * Demonstrates: JFrame, JPanel, JLabel, JTextField, JCheckBox,
 * BorderLayout, GridLayout, and ActionListener event handling.
 *
 * @author Rao Khan
 * @version 25/04/2026
 */
public class SetupScreen extends JFrame {

    // Input components (read by RaceScreen when the race starts)
    private JTextField name1Field;
    private JTextField name2Field;
    private JTextField name3Field;
    private JCheckBox  autocorrectBox;

    /**
     * Builds and displays the setup window.
     */
    public SetupScreen() {
        setTitle("Typing Race - Setup");
        setSize(400, 320);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // ── Title label at the top (BorderLayout.NORTH) ───────────────────
        JLabel title = new JLabel("Typing Race Simulator", SwingConstants.CENTER);
        title.setFont(new Font("Monospaced", Font.BOLD, 18));

        // ── Centre panel: typist name fields using GridLayout ─────────────
        JPanel centrePanel = new JPanel(new GridLayout(5, 2, 8, 8));
        centrePanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        centrePanel.add(new JLabel("Typist 1 name:"));
        name1Field = new JTextField("TURBOFINGERS");
        centrePanel.add(name1Field);

        centrePanel.add(new JLabel("Typist 2 name:"));
        name2Field = new JTextField("QWERTY_QUEEN");
        centrePanel.add(name2Field);

        centrePanel.add(new JLabel("Typist 3 name:"));
        name3Field = new JTextField("HUNT_N_PECK");
        centrePanel.add(name3Field);

        centrePanel.add(new JLabel("Modifier:"));
        autocorrectBox = new JCheckBox("Autocorrect (slideBack halved)");
        centrePanel.add(autocorrectBox);

        // ── Start button at the bottom (BorderLayout.SOUTH) ───────────────
        JButton startButton = new JButton("Start Race");
        startButton.setFont(new Font("Monospaced", Font.BOLD, 14));
        startButton.setBackground(new Color(70, 130, 220));
        startButton.setForeground(Color.WHITE);

        // ActionListener using a lambda expression (as shown in lectures)
        startButton.addActionListener(e -> startRace());

        // ── Add everything to the frame using BorderLayout ─────────────────
        add(title,       BorderLayout.NORTH);
        add(centrePanel, BorderLayout.CENTER);
        add(startButton, BorderLayout.SOUTH);

        setVisible(true);
    }

    /**
     * Reads the typist names from the text fields, creates a RaceScreen,
     * and closes this setup window.
     */
    private void startRace() {
        String n1 = name1Field.getText().trim().toUpperCase();
        String n2 = name2Field.getText().trim().toUpperCase();
        String n3 = name3Field.getText().trim().toUpperCase();

        // Guard against empty names
        if (n1.isEmpty()) n1 = "TYPIST_1";
        if (n2.isEmpty()) n2 = "TYPIST_2";
        if (n3.isEmpty()) n3 = "TYPIST_3";

        new RaceScreen(n1, n2, n3, autocorrectBox.isSelected());
        dispose(); // close setup window
    }
}
