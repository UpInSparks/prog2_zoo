package zoo;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.logging.Logger;
import java.util.stream.Collectors;

import zoo.animal.Animal;
import zoo.animal.Mammal;
import zoo.animal.Bird;
import zoo.animal.Fish;
import zoo.animal.Reptile;
import zoo.Enclosure.Enclosure;

public class Zoo {
    // Aufgabe 2 Logging
    private static final Logger LOGGER = Logger.getLogger(Zoo.class.getName());

    private final List<Enclosure<?>> enclosures;

    public Zoo() {
        this.enclosures = new ArrayList<>();
    }

    public void addEnclosure(Enclosure<?> enclosure) {
        // INFO: Start mit Parametern
        LOGGER.info("addEnclosure aufgerufen für Gehege: " + (enclosure != null ? enclosure.getName() : "null"));

        if (enclosure == null) {
            LOGGER.severe("Versuch, ein null-Gehege hinzuzufügen! Aktion abgebrochen.");
            return;
        }

        enclosures.add(enclosure);

        // FINE: Zustand nach erfolgreicher Ausführung
        LOGGER.fine("Gehege erfolgreich hinzugefügt. Aktuelle Gehegeanzahl: " + enclosures.size());
    }

    public List<Enclosure<?>> getEnclosures() {
        LOGGER.info("getEnclosures aufgerufen.");
        List<Enclosure<?>> copy = List.copyOf(enclosures);

        LOGGER.fine("Gehegeliste zurückgegeben. Anzahl: " + copy.size());
        return copy;
    }

    public Enclosure<?> findEnclosureByName(String name) {
        LOGGER.info("findEnclosureByName aufgerufen für Name: " + name);

        Enclosure<?> found = enclosures.stream()
                .filter(e -> e.getName().equals(name))
                .findFirst()
                .orElse(null);

        if (found == null) {
            // WARNING: Wenn ein Gehege nicht gefunden wird
            LOGGER.warning("Gehege mit dem Namen '" + name + "' wurde nicht gefunden!");
        } else {
            LOGGER.fine("Gehege '" + name + "' erfolgreich gefunden.");
        }

        return found;
    }

    public List<Animal> getAllAnimals() {
        LOGGER.info("getAllAnimals aufgerufen.");
        List<Animal> animals = enclosures.stream()
                .flatMap(e -> e.getInhabitants().stream())
                .map(Animal.class::cast)
                .toList();

        LOGGER.fine("Alle Tiere ermittelt. Gesamtanzahl im Zoo: " + animals.size());
        return animals;
    }

    public List<Mammal> getAllMammals() {
        LOGGER.info("getAllMammals aufgerufen.");
        List<Mammal> mammals = enclosures.stream()
                .flatMap(e -> e.getInhabitants().stream())
                .filter(Mammal.class::isInstance)
                .map(Mammal.class::cast)
                .toList();

        LOGGER.fine("Säugetiere gefiltert. Anzahl: " + mammals.size());
        return mammals;
    }

    public List<Animal> getAnimalsByPredicate(Predicate<Animal> predicate) {
        LOGGER.info("getAnimalsByPredicate aufgerufen.");
        List<Animal> filtered = enclosures.stream()
                .flatMap(e -> e.getInhabitants().stream())
                .map(Animal.class::cast) // <-- Auch hier wichtig!
                .filter(predicate)
                .toList();

        LOGGER.fine("Filter-Prädikat angewendet. Trefferanzahl: " + filtered.size());
        return filtered;
    }

    public Map<Class<? extends Animal>, Long> countAnimalsByType() {
        LOGGER.info("countAnimalsByType aufgerufen.");
        Map<Class<? extends Animal>, Long> counts = enclosures.stream()
                .flatMap(e -> e.getInhabitants().stream())
                .collect(Collectors.groupingBy(Animal::getClass, Collectors.counting()));

        LOGGER.fine("Tierarten-Zählung abgeschlossen. Unterschiedliche Typen: " + counts.size());
        return counts;
    }

    public List<Enclosure<?>> getOvercrowdedEnclosures(int threshold) {
        LOGGER.info("getOvercrowdedEnclosures aufgerufen mit Schwellenwert: " + threshold);

        // SEVERE: Logische Inkonsistenz / Fehlerhafter Parameter
        if (threshold < 0) {
            LOGGER.severe("Inkonsistenz: Ein negativer Schwellenwert (" + threshold + ") ist biologisch unmöglich!");
        }

        List<Enclosure<?>> overcrowded = enclosures.stream()
                .filter(e -> e.getInhabitants().size() > threshold)
                .toList();

        LOGGER.fine("Überfüllte Gehege ermittelt. Anzahl: " + overcrowded.size());
        return overcrowded;
    }

    public String summary() {
        LOGGER.info("summary aufgerufen.");
        List<Animal> allAnimals = getAllAnimals();

        Map<String, Long> countsByFamily = allAnimals.stream()
                .collect(Collectors.groupingBy(this::topLevelFamilyName, Collectors.counting()));

        String breakdown = countsByFamily.entrySet().stream()
                .map(entry -> entry.getValue() + " " + entry.getKey())
                .collect(Collectors.joining(", "));

        String textSummary = "Zoo mit %d Gehegen und %d Tieren: %s"
                .formatted(enclosures.size(), allAnimals.size(), breakdown);

        LOGGER.fine("Zusammenfassung erfolgreich generiert.");
        return textSummary;
    }

    private String topLevelFamilyName(Animal animal) {
        return switch (animal) {
            case Mammal m -> "Mammals";
            case Bird b -> "Birds";
            case Fish f -> "Fish";
            case Reptile r -> "Reptiles";
            default -> "Unknown";
        };
    }
    public java.util.Optional<Animal> findAnimalByName(String animalName) {
        LOGGER.info("findAnimalByName aufgerufen für Tier-Name: " + animalName);

        java.util.Optional<Animal> foundAnimal = enclosures.stream()
                // Nutzen der Methode aus Enclosure<T>
                .map(enclosure -> enclosure.findAnimalByName(animalName)) // Stream<Optional<?>>
                .flatMap(java.util.Optional::stream)                      // Filtert leere heraus und entpackt
                .map(Animal.class::cast)                                  // Sicherer Upcast auf die Basisklasse Animal
                .findFirst();

        if (foundAnimal.isEmpty()) {
            LOGGER.warning("Kein Tier mit dem Namen '" + animalName + "' im gesamten Zoo gefunden!");
        } else {
            LOGGER.fine("Tier '" + animalName + "' erfolgreich im Zoo lokalisiert.");
        }

        return foundAnimal;
    }

}