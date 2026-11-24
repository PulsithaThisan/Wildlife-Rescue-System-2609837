package wildliferescue.exception;

//Created an unavailable to edit team exception and made it a subclass of rescue system exception
//Defined the constructor so that the error message is passed on to the super class
public class UnableToEditTeamException extends RescueSystemException {

    public UnableToEditTeamException (String message) {
        super (message);
    }

}
