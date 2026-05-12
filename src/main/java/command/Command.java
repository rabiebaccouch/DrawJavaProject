package command;

/**
 * Command Pattern – base interface for all undoable actions.
 */
public interface Command {
    /** Execute (or re-execute) the action. */
    void execute();

    /** Reverse the action. */
    void undo();

    /** Human-readable description for logging. */
    default String describe() { return getClass().getSimpleName(); }
}
