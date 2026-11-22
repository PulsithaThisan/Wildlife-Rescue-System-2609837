package wildliferescue.model.enums;

import java.util.Arrays;

import wildliferescue.exception.InvalidAnimalTypeException;

//Defining an ENUM for animal type
public enum AnimalType {
    BIRD,
    MAMMAL,
    REPTILES;

    public static String validateType (String type) throws InvalidAnimalTypeException {
        if (type == null) {
            throw new InvalidAnimalTypeException ("Animal type is required");
        }
        else if (type.isBlank()) {
            throw new InvalidAnimalTypeException("Animal type is required");
        }
        
        type = type.trim().toUpperCase();
        
        if (!containsType(type)) {
            throw new InvalidAnimalTypeException
            ("Invalid animal type - '%s'. Valid animal - %s".formatted(type, Arrays.toString(AnimalType.values())));
        } else {
            return type;
        }
        
    }

    public static boolean containsType (String checkType) {
        return Arrays.stream(AnimalType.values()).anyMatch(type -> type.name().equalsIgnoreCase(checkType));
    }
    
}

