// Aufgabe 2.2 Konkrete Commands auf den Gehegen

package zoo.command;

import zoo.Result;
import zoo.ZooError;
import zoo.animal.Animal;
import zoo.enclosure.Enclosure; // Fix: Paketname meist kleingeschrieben

/*
 * Entfernen eines Tieres aus einem Gehege.
 * Unterstützt das Rückgängigmachen (Undo) der Aktion.
 * @param <A> Typ des Tieres
 */
public class RemoveAnimalCommand<A extends Animal> implements Command<Enclosure<? super A>> {
    // Das Tier, das aus dem Gehege entfernt werden soll
    private final A animal;
    // Status, ob das Command aktuell ausgeführt wurde (wichtig für das Undo)
    private boolean executed = false;


    public RemoveAnimalCommand(A animal) {
        this.animal = animal;
    }

    /*
     * Entfernt das Tier aus dem Ziel-Gehege.
     * * @param target = Das Gehege
     * @return = Result.java
     */
    @Override
    public Result<ZooError, Void> execute(Enclosure<? super A> target) {
        // Error: Das Tier ist nicht in diesem Gehege
        if (!target.getInhabitants().contains(animal)) {
            return new Result.Failure<>(ZooError.ANIMAL_NOT_FOUND);
        }

        // Tier erfolgreich entfernen und Zustand merken
        target.remove(animal);
        this.executed = true;
        return new Result.Success<>(null);
    }

    /*
     * Setzt das entfernte Tier wieder in das Gehege ein.
     * * @param target = Das Gehege
     * @return = Result.java
     */
    @Override
    public Result<ZooError, Void> undo(Enclosure<? super A> target) {
        // Error: Das Undo wird aufgerufen, obwohl es nicht genutzt wurde
        if (!executed) {
            return new Result.Failure<>(ZooError.COMMAND_NOT_YET_EXECUTED);
        }

        // Tier wieder hinzufügen und Zustand zurücksetzen
        target.add(animal);
        this.executed = false;
        return new Result.Success<>(null);
    }

    /*
     * Beschreibung des Commands
     */
    @Override
    public String description() {
        return "Entferne Tier: " + animal;
    }
}