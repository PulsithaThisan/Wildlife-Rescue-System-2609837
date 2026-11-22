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
    public static String validateType (String type) throws InvalidAnimalTypeException {
        //Checks if the entered value is null
        if (type == null) {
            throw new InvalidAnimalTypeException ("Animal type is required");
        }
        //Checks if the entered value is a blank
        else if (type.isBlank()) {
            throw new InvalidAnimalTypeException("Animal type is required");
        }
        //Clean the value by removing excess spaces and making the word all capitals
        type = type.trim().toUpperCase();
        
        //Check if the value is contained is within the defined valid values
        if (!containsType(type)) {
            throw new InvalidAnimalTypeException
            ("Invalid animal type - '%s'. Valid animal - %s".formatted(type, Arrays.toString(AnimalType.values())));
        } else {
            return type;
        }
        
    }

    //Checks if the given value is within the defined set of values in the ENUM
    public static boolean containsType (String checkType) {
        return Arrays.stream(AnimalType.values()).anyMatch(type -> type.name().equalsIgnoreCase(checkType));
    }
    
}

