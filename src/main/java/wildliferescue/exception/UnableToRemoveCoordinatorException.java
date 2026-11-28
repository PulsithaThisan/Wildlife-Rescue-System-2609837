package wildliferescue.exception;

//Created an unable to remove coordinator exception and made it a subclass of rescue system exception
//Defined the constructor so that the error message is passed on to the super class
public class UnableToRemoveCoordinatorException extends RescueSystemException {

    public UnableToRemoveCoordinatorException (String message) {
        super(message);
    }

}
