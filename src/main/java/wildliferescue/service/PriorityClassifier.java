package wildliferescue.service;

//Importing the relavent packages and codes into the system
import java.util.ArrayList;

import wildliferescue.exception.UnableToCalculatePriorityException;
import wildliferescue.exception.UnableToCategorizePriorityException;
import wildliferescue.model.enums.AnimalCondition;
import wildliferescue.model.enums.PriorityLevel;
import wildliferescue.model.enums.RiskLevel;

public class PriorityClassifier {

    //This method will calculate the priority score
    public int priorityScore (AnimalCondition condition, boolean isImmediate, int noOfAnimals, RiskLevel risk) throws UnableToCalculatePriorityException{

        ArrayList <String> errors = new ArrayList <>();
        //Check if the values are valid
        if (condition == null) {
            errors.add("Animal condition is required");
        }
        if (noOfAnimals <= 0) {
            errors.add("Number of animals affected must be greater than zero");
        }
        if (risk == null) {
            errors.add("Risk level of the area must be provided");
        }

        if (!errors.isEmpty()) {
            throw new UnableToCalculatePriorityException (String.join("\n", errors));
        }

        //Calculate a score for animal conditon
        int conditionScore = switch (condition) {
            case INJURED -> 25;
            case TRAPPED -> 22;
            case DISPLACED -> 15;
            case ABANDONED -> 12;
        };

        //Calculate a score for immediate danger
        int dangerScore = isImmediate ? 35 : 0;

        //Calculate score for number of animals
        @SuppressWarnings("UnnecessaryBoxing")
        int numberScore = switch (Integer.valueOf(noOfAnimals)) {
            case Integer n when n >= 7 -> 15;
            case Integer n when n >= 4 && n <= 6 -> 11;
            case Integer n when n >= 2 && n <= 3 -> 8;
            default -> 5;
        };

        //Calculate a score for the risk level
        int riskScore = switch (risk) {
            case HIGH -> 25;
            case MEDIUM -> 15;
            case LOW -> 5;
        };

        //Sums the final score
        int priorityScore = conditionScore + dangerScore + numberScore + riskScore;

        //If it is an immediate danger animal this condition will default such animals to the score 60 if the score is less than that value
        if (isImmediate) {
            priorityScore = Math.max(priorityScore, 60);
        }

        return priorityScore;
    }

    //This method will categorize the priority score into its own category 
    public PriorityLevel categorizeScore (int score) throws UnableToCategorizePriorityException {

        @SuppressWarnings("UnnecessaryBoxing")
        PriorityLevel priority = switch (Integer.valueOf(score)) {
            case Integer n when n >= 80 && n <= 100 -> PriorityLevel.CRITICAL;
            case Integer n when n >= 60 && n <= 79 -> PriorityLevel.HIGH;
            case Integer n when n >= 35 && n <= 59 -> PriorityLevel.MEDIUM;
            case Integer n when n >= 0 && n <= 34 -> PriorityLevel.LOW;
            default -> throw new UnableToCategorizePriorityException ("Priority score must be between 0 and 100");
        };

        return priority;
    } 

}
