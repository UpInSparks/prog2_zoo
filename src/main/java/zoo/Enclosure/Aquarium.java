package zoo.enclosure;

import zoo.Enclosure.Enclosure;
import zoo.animal.Fish;

public class Aquarium extends Enclosure<Fish> {
    public Aquarium(String name) {
        super(name);
    }
}