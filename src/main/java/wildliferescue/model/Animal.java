package wildliferescue.model;

//Importing relavent codes
import wildliferescue.model.enums.AnimalType;

public class Animal {

    //Defining the variables
    private final AnimalType type;
    private final String species;

    //Defining the constructor
    public Animal (AnimalType type, String species) {
        this.type = type;
        this.species = species;
    }

    //Adding the getters
    public AnimalType getAnimalType () { return this.type; }
    public String getSpecies () { return this.species; }
}
