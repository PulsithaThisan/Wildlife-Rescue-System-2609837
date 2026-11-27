package wildliferescue.exception;

//Created an unavailable to edit member exception and made it a subclass of rescue system exception
//Defined the constructor so that the error message is passed on to the super class
public class UnableToEditMemberException extends RescueSystemException {

    public UnableToEditMemberException (String message) {
        super (message);
    }

}
