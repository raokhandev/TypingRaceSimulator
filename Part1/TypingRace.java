import java.util.concurrent.TimeUnit;
import java.lang.Math;

/**
 * A typing race simulation. Three typists race to complete a passage of text,
 * advancing character by character — or sliding backwards when they mistype.
 *
 * Originally written by Ty Posaurus, who left this project to "focus on his
 * two-finger technique". He assured us the code was "basically done".
 * We have found evidence to the contrary.
 *
 * @author Rao Khan
 * @version 25/04/2026
 */
public class TypingRace
{
    private int passageLength;
    private Typist seat1Typist;
    private Typist seat2Typist;
    private Typist seat3Typist;
    private boolean seat1Mistyped;
    private boolean seat2Mistyped;
    private boolean seat3Mistyped;

    private static final double MISTYPE_BASE_CHANCE = 0.3;
    private static final int    SLIDE_BACK_AMOUNT   = 2;
    private static final int    BURNOUT_DURATION    = 3;

    /**
     * Constructor for objects of class TypingRace.
     * Sets up the race with a passage of the given length.
     * Initially there are no typists seated.
     *
     * @param passageLength the number of characters in the passage to type
     */
    public TypingRace(int passageLength)
    {
        this.passageLength = passageLength;
        seat1Typist   = null;
        seat2Typist   = null;
        seat3Typist   = null;
        seat1Mistyped = false;
        seat2Mistyped = false;
        seat3Mistyped = false;
    }

    /**
     * Seats a typist at the given seat number (1, 2, or 3).
     *
     * @param theTypist  the typist to seat
     * @param seatNumber the seat to place them in (1–3)
     */
    public void addTypist(Typist theTypist, int seatNumber)
    {
        if (seatNumber == 1)
        {
            seat1Typist = theTypist;
        }
        else if (seatNumber == 2)
        {
            seat2Typist = theTypist;
        }
        else if (seatNumber == 3)
        {
            seat3Typist = theTypist;
        }
        else
        {
            System.out.println("Cannot seat typist at seat " + seatNumber + " — there is no such seat.");
        }
    }

    /**
     * Starts the typing race.
     * All seated typists are reset to the beginning, then the simulation runs
     * turn by turn until one typist completes the full passage.
     * The winner's name and updated accuracy are announced at the end.
     */
    public void startRace()
    {
        Typist winner  = null;
        boolean finished = false;

        // Bug 1 fix: original code only reset seat1 and seat2, skipping seat3.
        // Now all three seats are guarded with null checks before resetting.
        if (seat1Typist != null) seat1Typist.resetToStart();
        if (seat2Typist != null) seat2Typist.resetToStart();
        if (seat3Typist != null) seat3Typist.resetToStart();

        while (!finished)
        {
            // Bug 5 fix: original code called advanceTypist() on all three seats
            // unconditionally, causing a NullPointerException if a seat was empty.
            // Null guards added so empty seats are safely skipped.
            if (seat1Typist != null) advanceTypist(seat1Typist);
            if (seat2Typist != null) advanceTypist(seat2Typist);
            if (seat3Typist != null) advanceTypist(seat3Typist);

            printRace();

            // Bug 5 fix (continued): same null guards applied to the finish check.
            // Winner is captured inside the loop so the correct finisher is recorded
            // even if multiple typists cross the line on the same turn.
            if (seat1Typist != null && raceFinishedBy(seat1Typist))
            {
                winner   = seat1Typist;
                finished = true;
            }
            else if (seat2Typist != null && raceFinishedBy(seat2Typist))
            {
                winner   = seat2Typist;
                finished = true;
            }
            else if (seat3Typist != null && raceFinishedBy(seat3Typist))
            {
                winner   = seat3Typist;
                finished = true;
            }

            try {
                TimeUnit.MILLISECONDS.sleep(200);
            } catch (Exception e) {}
        }

        // Bug 2 fix (Task 2a): original code had a TODO with no implementation.
        // Winner is now announced. Accuracy is boosted by 0.01 as a reward for winning,
        // and both old and new values are displayed so the change is visible.
        if (winner != null)
        {
            double oldAccuracy = winner.getAccuracy();
            winner.setAccuracy(oldAccuracy + 0.01);
            System.out.println("\n  And the winner is... " + winner.getName() + "!");
            System.out.printf("  Final accuracy: %.2f (improved from %.2f)%n",
                winner.getAccuracy(), oldAccuracy);
        }
    }

    /**
     * Simulates one turn for a typist.
     *
     * If burnt out, the typist recovers one turn and skips typing.
     * Otherwise they may advance, mistype (slide back), or burn out.
     *
     * @param theTypist the typist to advance
     */
    private void advanceTypist(Typist theTypist)
    {
        // Clear the mistype flag for this typist at the start of each turn
        if      (theTypist == seat1Typist) seat1Mistyped = false;
        else if (theTypist == seat2Typist) seat2Mistyped = false;
        else if (theTypist == seat3Typist) seat3Mistyped = false;

        if (theTypist.isBurntOut())
        {
            theTypist.recoverFromBurnout();
            return;
        }

        // Advance if the random roll falls within the typist's accuracy
        if (Math.random() < theTypist.getAccuracy())
        {
            theTypist.typeCharacter();
        }

        // Bug 4 fix: original code used getAccuracy() * MISTYPE_BASE_CHANCE,
        // meaning more accurate typists mistyped MORE often — the opposite of
        // intended behaviour. Corrected to (1.0 - accuracy) so lower accuracy
        // produces a higher mistype chance.
        if (Math.random() < (1.0 - theTypist.getAccuracy()) * MISTYPE_BASE_CHANCE)
        {
            theTypist.slideBack(SLIDE_BACK_AMOUNT);

            // Record which seat mistyped so printSeat() can show the [<] marker
            if      (theTypist == seat1Typist) seat1Mistyped = true;
            else if (theTypist == seat2Typist) seat2Mistyped = true;
            else if (theTypist == seat3Typist) seat3Mistyped = true;
        }

        // Burnout check — risk scales with accuracy squared (high performers push hardest)
        if (Math.random() < 0.05 * theTypist.getAccuracy() * theTypist.getAccuracy())
        {
            theTypist.burnOut(BURNOUT_DURATION);
        }
    }

    /**
     * Returns true if the given typist has completed the full passage.
     *
     * @param theTypist the typist to check
     * @return true if their progress has reached or passed the passage length
     */
    private boolean raceFinishedBy(Typist theTypist)
    {
        // Bug 3 fix: original used == which would never trigger if progress
        // overshot passageLength (e.g. typist was at 39/40 and typed two characters).
        // Changed to >= so any overshoot still counts as a valid finish.
        return theTypist.getProgress() >= passageLength;
    }

    /**
     * Prints the current state of the race to the terminal.
     */
    private void printRace()
    {
        System.out.print('\u000C');

        System.out.println("  TYPING RACE — passage length: " + passageLength + " chars");
        multiplePrint('=', passageLength + 3);
        System.out.println();

        // Bug 5 fix: null guards prevent NullPointerException on empty seats
        if (seat1Typist != null) { printSeat(seat1Typist); System.out.println(); }
        if (seat2Typist != null) { printSeat(seat2Typist); System.out.println(); }
        if (seat3Typist != null) { printSeat(seat3Typist); System.out.println(); }

        multiplePrint('=', passageLength + 3);
        System.out.println();
        System.out.println("  [~] = burnt out    [<] = just mistyped");
    }

    /**
     * Prints a single typist's lane, including burnout and mistype indicators.
     *
     * @param theTypist the typist whose lane to print
     */
    private void printSeat(Typist theTypist)
    {
        int spacesBefore = theTypist.getProgress();
        int spacesAfter  = passageLength - theTypist.getProgress();

        System.out.print('|');
        multiplePrint(' ', spacesBefore);

        System.out.print(theTypist.getSymbol());

        if (theTypist.isBurntOut())
        {
            System.out.print('~');
            spacesAfter--;
        }

        // Bug 6 fix: Ty's original printSeat() had no mistype indicator at all.
        // The [<] marker is now shown immediately after the typist's symbol
        // when they mistyped this turn, matching the spec's sample output.
        boolean mistyped = (theTypist == seat1Typist && seat1Mistyped)
                        || (theTypist == seat2Typist && seat2Mistyped)
                        || (theTypist == seat3Typist && seat3Mistyped);
        if (mistyped)
        {
            System.out.print("[<]");
            spacesAfter -= 3;
        }

        // Clamp spacesAfter so it never goes negative (e.g. typist near the end)
        if (spacesAfter < 0) spacesAfter = 0;

        multiplePrint(' ', spacesAfter);
        System.out.print("| ");

        if (theTypist.isBurntOut())
        {
            System.out.print(theTypist.getName()
                + " (Accuracy: " + theTypist.getAccuracy() + ")"
                + " BURNT OUT (" + theTypist.getBurnoutTurnsRemaining() + " turns)");
        }
        else
        {
            System.out.print(theTypist.getName()
                + " (Accuracy: " + theTypist.getAccuracy() + ")");
        }
    }

    /**
     * Prints a character a given number of times.
     *
     * @param aChar the character to print
     * @param times how many times to print it
     */
    private void multiplePrint(char aChar, int times)
    {
        int i = 0;
        while (i < times)
        {
            System.out.print(aChar);
            i = i + 1;
        }
    }
}