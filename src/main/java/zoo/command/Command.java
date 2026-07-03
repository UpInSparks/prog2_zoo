// Aufgabe 2.1: Command-Interface

package zoo.command;

import zoo.ZooError;

public interface Command<T> {
    Result<ZooError, Void> execute(T target);
    Result<ZooError, Void> undo(T target);
    String description();
}