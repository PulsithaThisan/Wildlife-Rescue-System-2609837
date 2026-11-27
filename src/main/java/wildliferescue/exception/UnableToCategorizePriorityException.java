package wildliferescue.exception;

//Created an unavailable to categorize priority exception and made it a subclass of rescue system exception
//Defined the constructor so that the error message is passed on to the super class
public class UnableToCategorizePriorityException extends RescueSystemException {

    public UnableToCategorizePriorityException (String message) {
        super (message);
    }

}
