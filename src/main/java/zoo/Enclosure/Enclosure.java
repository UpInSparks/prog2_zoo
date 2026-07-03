package zoo.Enclosure;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import zoo.animal.Animal;

public class Enclosure<T extends Animal> {
    private final String name;
    private final Set<T> inhabitants;

    public Enclosure(String name) {
        this.name = name;
        this.inhabitants = new HashSet<>();
    }

    public String getName() {
        return this.name;
    }

    public boolean add(T animal) {
        return inhabitants.add(animal);
    }

    public boolean remove(T animal) {
        return inhabitants.remove(animal);
    }

    public List<T> getInhabitants() {
        return List.copyOf(inhabitants);
    }

    // Für Aufgabe 1 angepasste Suche mit .name() (da Records verwendet werden)
    public Optional<T> findAnimalByName(String animalName) {
        return inhabitants.stream()
                .filter(animal -> {
                    // Pattern Matching für Records, um an den Namen zu kommen
                    String name = switch (animal) {
                        case zoo.animal.Eagle e -> e.name();
                        case zoo.animal.Finch f -> f.name();
                        case zoo.animal.Lion l -> l.name();
                        case zoo.animal.Tiger t -> t.name();
                        case zoo.animal.Monkey m -> m.name();
                        case zoo.animal.Komododragon k -> k.name();
                        // ... alle anderen Records aus deiner Hierarchie abdecken:
                        case zoo.animal.Trout tr -> tr.name();
                        case zoo.animal.Salmon s -> s.name();
                        default -> "";
                    };
                    return name.equalsIgnoreCase(animalName);
                })
                .findFirst();
    }
}