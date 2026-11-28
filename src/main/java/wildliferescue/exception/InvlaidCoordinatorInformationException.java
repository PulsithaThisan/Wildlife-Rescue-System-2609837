package wildliferescue.exception;

//Defined a invalid coordinator information exception and made it s sub class of rescue system exception
//Defined the constructor so that the error message is passed on to the super class
public class InvlaidCoordinatorInformationException extends RescueSystemException {

    public InvlaidCoordinatorInformationException (String message) {
        super (message);
    }

}
