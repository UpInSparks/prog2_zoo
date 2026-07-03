// Aufgabe 2.3 Command-Manager mit Undo/Redo

package zoo.command;

import java.util.Stack;
import java.util.logging.Logger;
import zoo.Result;
import zoo.ZooError;
import zoo.Zoo;

/*
 * Der CommandManager steuert Ausführung von Commands
 * und verwaltet die History für die Undo und Redo Funktionen
 * * @param <T> = Typ des Ziels z.B. Enclosure
 */
public class CommandManager<T> {
    // Zentraler Logger der das Logging aus den einzelnen Commands übernimmt
    private static final Logger LOGGER = Logger.getLogger(Zoo.class.getName());

    // Die beiden Stacks zur Verwaltung der History
    private final Stack<Command<? super T>> undoStack = new Stack<>();
    private final Stack<Command<? super T>> redoStack = new Stack<>();


    public void executeCommand(Command<? super T> command, T target) {
        LOGGER.info("Starte Ausführung: " + command.description());

        // Command ausführen und das Ergebnis abfangen
        Result<ZooError, Void> result = command.execute(target);

        // Auswertung des Ergebnisses via Pattern Matching 
        switch (result) {
            case Result.Success<ZooError, Void> s -> {
                // Success: Command auf den UndoStack legen und den RedoStack leeren
                undoStack.push(command);
                redoStack.clear();
                LOGGER.fine("Ausführung erfolgreich.");
            }
            // Bei einem Fehler wird die Ausführung abgebrochen und geloggt
            case Result.Failure<ZooError, Void> f -> logError("Ausführung fehlgeschlagen", f.error());
        }
    }

    /*
     * Macht die letzte erfolgreiche Aktion rückgängig
     */
    public void undo(T target) {
        LOGGER.info("Undo angefordert.");

        // Error: Es gibt keine Aktion die man rückgängig machen könnte
        if (undoStack.isEmpty()) {
            LOGGER.warning("Undo fehlgeschlagen: Kein Command auf dem Undo-Stack.");
            return;
        }

        // Den obersten Command anschauen ohne es direkt vom Stack zu entfernen
        Command<? super T> command = undoStack.peek();
        Result<ZooError, Void> result = command.undo(target);

        switch (result) {
            case Result.Success<ZooError, Void> s -> {
                // Bei erfolgreichem Undo: Vom UndoStack entfernen und für ein mögliches Redo merken
                undoStack.pop();
                redoStack.push(command);
                LOGGER.fine("Undo erfolgreich.");
            }
            case Result.Failure<ZooError, Void> f -> logError("Undo fehlgeschlagen", f.error());
        }
    }

    /*
     * Wiederholt die Aktion die zuletzt mit Undo reversed wurde.
     */
    public void redo(T target) {
        LOGGER.info("Redo angefordert.");

        // Error: Es gibt keine rückgängig gemachte Aktion in der History
        if (redoStack.isEmpty()) {
            LOGGER.warning("Redo fehlgeschlagen: Kein Command auf dem Redo-Stack.");
            return;
        }

        // Der oberste Command vom RedoStack holen und erneut ausführen
        Command<? super T> command = redoStack.peek();
        Result<ZooError, Void> result = command.execute(target);

        switch (result) {
            case Result.Success<ZooError, Void> s -> {
                // Bei erfolgreichem Redo: Aus dem RedoStack entfernen und wieder dem UndoStack hinzufügen
                redoStack.pop();
                undoStack.push(command);
                LOGGER.fine("Redo erfolgreich.");
            }
            case Result.Failure<ZooError, Void> f -> logError("Redo fehlgeschlagen", f.error());
        }
    }

    /*
     * Hilfsmethode zur Fehlerprotokollierung mit den passenden Log Leveln
     * Mapped die ZooErrors auf entsprechende Meldungen
     */
    private void logError(String context, ZooError error) {
        switch (error) {
            // SEVERE: Tier nicht da oder Undo ohne vorheriges Execute
            case ANIMAL_NOT_FOUND -> LOGGER.severe(context + ": Tier existiert nicht im Gehege.");
            case COMMAND_NOT_YET_EXECUTED -> LOGGER.severe(context + ": Aktion war nie aktiv.");

            // WARNING: das Tier ist einfach nur schon im Gehege
            case ALREADY_IN_ENCLOSURE -> LOGGER.warning(context + ": Tier befindet sich bereits im Gehege.");
        }
    }
}