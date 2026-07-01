package zoo;

import java.util.logging.ConsoleHandler;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ZooDemo {
    public static void main(String[] args) {
        Zoo meinZoo = new Zoo();

        // Zugriff auf den Logger der Zoo-Klasse
        Logger zooLogger = Logger.getLogger(Zoo.class.getName());

        System.out.println("=== SCHRITT 1: Standard-Verhalten (Standardmäßig ist INFO aktiv) ===");
        // standardmäßig werden INFO, WARNING und SEVERE auf der Konsole ausgegeben
        meinZoo.getEnclosures();
        meinZoo.findEnclosureByName("Löwenkäfig"); // Löst ein WARNING aus
        meinZoo.getOvercrowdedEnclosures(-5);       // Löst ein SEVERE aus


        System.out.println("\n=== SCHRITT 2: Logger auf WARNING stellen (INFO & FINE werden stumm) ===");
        zooLogger.setLevel(Level.WARNING);

        meinZoo.getEnclosures(); // INFO -> Wird JETZT ignoriert
        meinZoo.findEnclosureByName("Tropenhaus"); // WARNING -> Wird angezeigt


        System.out.println("\n=== SCHRITT 3: Logger auf FINE stellen (inkl. Handler-Anpassung) ===");
        // 1. Logger-Level auf FINE setzen
        zooLogger.setLevel(Level.FINE);

        // 2. WICHTIG: Den Standard-Konsolen-Handler finden und ebenfalls auf FINE setzen,
        // da dieser sonst die FINE-Meldungen des Loggers blockiert.
        Logger rootLogger = Logger.getLogger("");
        for (Handler handler : rootLogger.getHandlers()) {
            if (handler instanceof ConsoleHandler) {
                handler.setLevel(Level.FINE);
            }
        }

        // Jetzt wird alles von FINE bis SEVERE ausgegeben
        meinZoo.getEnclosures(); // Zeigt jetzt INFO *und* FINE an!
    }
}