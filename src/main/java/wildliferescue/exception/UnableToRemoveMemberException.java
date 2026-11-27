package wildliferescue.exception;

//Created an unavailable to remove member exception and made it a subclass of rescue system exception
//Defined the constructor so that the error message is passed on to the super class
public class UnableToRemoveMemberException extends RescueSystemException {

    public UnableToRemoveMemberException (String message) {
        super(message);
    }

}
