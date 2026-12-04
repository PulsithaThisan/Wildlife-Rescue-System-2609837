package wildliferescue.exception;

//Defined a coordinator loading exception and made it s sub class of rescue system exception
//Defined the constructor so that the error message is passed on to the super class
public class CoordinatorLoadingException extends RescueSystemException {

    public CoordinatorLoadingException (String message) {
        super (message);
    }

}
