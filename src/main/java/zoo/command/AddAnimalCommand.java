// Aufgabe 2.2 Konkrete Commands auf den Gehegen

package zoo.command;

import zoo.Result;
import zoo.ZooError;
import zoo.animal.Animal;
import zoo.enclosure.Enclosure; 

/*
 * Command zum Hinzufügen eines Tieres in ein Gehege.
 * Unterstützt Undo
 * @param <A> = Typ des Tieres (muss von Animal erben).
 */
public class AddAnimalCommand<A extends Animal> implements Command<Enclosure<? super A>> {

    // Das Tier das in das Gehege einziehen soll
    private final A animal;

    // Status ob der Command aktuell ausgeführt wurde
    private boolean executed = false;

    /*
     * Erstellt ein neuen Command für ein bestimmtes Tier.
     */
    public AddAnimalCommand(A animal) {
        this.animal = animal;
    }

    /*
     * Fügt das Tier dem Ziel-Gehege hinzu.
     * * @param target = Das Gehege
     * @return = Result.java
     */
    @Override
    public Result<ZooError, Void> execute(Enclosure<? super A> target) {
        // Error: Das Tier ist bereits in diesem Gehege vorhanden
        if (target.getInhabitants().contains(animal)) {
            return new Result.Failure<>(ZooError.ALREADY_IN_ENCLOSURE);
        }

        // Tier erfolgreich hinzufügen und Zustand merken
        target.add(animal);
        this.executed = true;
        return new Result.Success<>(null);
    }

    /*
     * Entfernt das hinzugefügte Tier wieder aus dem Gehege.
     * * @param target = Das Gehege
     * @return = Result.java
     */
    @Override
    public Result<ZooError, Void> undo(Enclosure<? super A> target) {
        // Error: Das Undo wird aufgerufen, obwohl das Command nie aktiv war
        if (!executed) {
            return new Result.Failure<>(ZooError.COMMAND_NOT_YET_EXECUTED);
        }

        // Tier wieder entfernen und Zustand zurücksetzen
        target.remove(animal);
        this.executed = false;
        return new Result.Success<>(null);
    }

    /*
     * Beschreibung des Commands
     */
    @Override
    public String description() {
        return "Füge Tier hinzu: " + animal;
    }
}