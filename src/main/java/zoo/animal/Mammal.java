package zoo.animal;

public sealed interface Mammal extends Animal permits Primate, Rat, Cat, Mouse {}
