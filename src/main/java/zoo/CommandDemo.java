package zoo;

import java.util.logging.ConsoleHandler;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.Logger;

import zoo.animal.Mammal;
import zoo.animal.Lion;
import zoo.animal.Monkey;
import zoo.Enclosure.Enclosure;
import zoo.command.CommandManager;
import zoo.command.AddAnimalCommand;

public class CommandDemo {
    public static void main(String[] args) {
        // Logger konfigurieren
        Logger zooLogger = Logger.getLogger(Zoo.class.getName());
        zooLogger.setLevel(Level.FINE);
        Logger rootLogger = Logger.getLogger("");
        for (Handler handler : rootLogger.getHandlers()) {
            if (handler instanceof ConsoleHandler) {
                handler.setLevel(Level.FINE);
            }
        }

        System.out.println("=== START COMMAND DEMO (Exklusive Nutzung existierender Records) ===\n");

        // Gehege für Säugetiere
        Enclosure<Mammal> mammalHouse = new Enclosure<>("Säugetier=Haus");
        CommandManager<Enclosure<Mammal>> mammalManager = new CommandManager<>();

        Lion schrödinger = new Lion("Schrödinger");
        Monkey mrPresident = new Monkey("mrPresident");

        AddAnimalCommand<Lion> cmdAddschrödinger = new AddAnimalCommand<>(schrödinger);
        AddAnimalCommand<Monkey> cmdAddmrPresident = new AddAnimalCommand<>(mrPresident);

        System.out.println("=== 1. Tiere hinzufügen ===");
        mammalManager.executeCommand(cmdAddschrödinger, mammalHouse);
        mammalManager.executeCommand(cmdAddmrPresident, mammalHouse);

        System.out.println("\n=== 2. Undo ausführen (mrPresident verlässt das Gehege) ===");
        mammalManager.undo(mammalHouse);

        System.out.println("\n=== 3. Redo ausführen (mrPresident betritt das Gehege wieder) ===");
        mammalManager.redo(mammalHouse);

        System.out.println("\n=== 4. Fehler provozieren (schrödinger doppelt hinzufügen) ===");
        mammalManager.executeCommand(cmdAddschrödinger, mammalHouse);
    }
}