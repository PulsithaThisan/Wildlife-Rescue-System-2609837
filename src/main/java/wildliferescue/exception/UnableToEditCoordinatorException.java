package wildliferescue.exception;

//Created an unable to edit coordinator exception and made it a subclass of rescue system exception
//Defined the constructor so that the error message is passed on to the super class
public class UnableToEditCoordinatorException extends RescueSystemException {

    public UnableToEditCoordinatorException (String message) {
        super (message);
    }

}
