package wildliferescue.exception;

//Defined a invalid coordinator information exception and made it s sub class of rescue system exception
//Defined the constructor so that the error message is passed on to the super class
public class InvalidCoordinatorInformationException extends RescueSystemException {

    public InvalidCoordinatorInformationException (String message) {
        super (message);
    }

}
