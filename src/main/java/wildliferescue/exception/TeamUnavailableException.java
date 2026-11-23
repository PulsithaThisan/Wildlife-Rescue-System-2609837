package wildliferescue.exception;

//Created and team unavailable exception and made it a subclass of rescue system exception
//Defined the constructor so that the error message is passed on to the super class

public class TeamUnavailableException extends RescueSystemException {

    public TeamUnavailableException (String message) {
        super(message);
    }

}
