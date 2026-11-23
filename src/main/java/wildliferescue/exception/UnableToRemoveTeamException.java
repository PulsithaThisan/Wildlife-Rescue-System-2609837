package wildliferescue.exception;

//Created an unavailable to remove team exception and made it a subclass of rescue system exception
//Defined the constructor so that the error message is passed on to the super class
public class UnableToRemoveTeamException extends RescueSystemException {

    public UnableToRemoveTeamException (String message) {
        super(message);
    }

}
