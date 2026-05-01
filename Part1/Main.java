/**
 * Main entry point for the Typing Race Simulator (Part I).
 *
 * @author Rao Khan
 * @version 25/04/2026
 */
public class Main
{
    public static void main(String[] args)
    {
        // Create three typists with symbol, name, and accuracy
        Typist t1 = new Typist('①', "TURBOFINGERS", 0.85);
        Typist t2 = new Typist('②', "QWERTY_QUEEN",  0.60);
        Typist t3 = new Typist('③', "HUNT_N_PECK",   0.30);

        // Set up a race with a passage of 40 characters
        TypingRace race = new TypingRace(40);

        // Seat the typists
        race.addTypist(t1, 1);
        race.addTypist(t2, 2);
        race.addTypist(t3, 3);

        // Begin the race
        race.startRace();
    }
}