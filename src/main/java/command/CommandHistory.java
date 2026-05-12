package command;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Manages an undo stack of {@link Command} objects.
 *
 * <p>Design note: This is intentionally not a Singleton so that different
 * controllers or windows can have independent histories if needed.
 */
public class CommandHistory {

    private final Deque<Command> history = new ArrayDeque<>();

    /**
     * Execute the command and push it onto the undo stack.
     *
     * @param cmd the command to run
     */
    public void execute(Command cmd) {
        cmd.execute();
        history.push(cmd);
    }

    /**
     * Undo the most recent command.
     *
     * @return the description of the undone command, or {@code null} if empty
     */
    public String undo() {
        if (history.isEmpty()) return null;
        Command cmd = history.pop();
        cmd.undo();
        return cmd.describe();
    }

    /** @return {@code true} if there is at least one command to undo */
    public boolean canUndo() {
        return !history.isEmpty();
    }

    /** Discard the entire undo history (e.g. after loading a new drawing). */
    public void clear() {
        history.clear();
    }

    /** Number of actions currently in the undo stack. */
    public int size() {
        return history.size();
    }
}
