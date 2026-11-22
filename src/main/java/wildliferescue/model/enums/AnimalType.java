package wildliferescue.model.enums;

//Importing the relvaent libraries and codes
import java.util.Arrays;

import wildliferescue.exception.InvalidAnimalTypeException;

//Defining an ENUM for animal type
public enum AnimalType {
    BIRD,
    MAMMAL,
    REPTILES;

    //Defining the method to check the ENUM and relavent error if invalid
    public static AnimalType validateType (String type) throws InvalidAnimalTypeException {
        //Checks if the entered value is null
        if (type == null) {
            throw new InvalidAnimalTypeException ("Animal type is required");
        }
        //Checks if the entered value is a blank
        else if (type.isBlank()) {
            throw new InvalidAnimalTypeException("Animal type is required");
        }
        //Clean the value by removing excess spaces and making the word all capitals
        String cleanType = type.trim().toUpperCase();

        //Loops through and checks for an equal animal type
        for (AnimalType current_type : values ()) {
            if (current_type.name().equals(cleanType)) {
                return current_type;
            }
        }
        
        //If not valid type is found
        throw new InvalidAnimalTypeException
            ("Invalid animal type - '%s'. Valid animal - %s".formatted(type, Arrays.toString(AnimalType.values())));
        
    }
}

