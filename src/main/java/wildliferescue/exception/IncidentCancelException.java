package wildliferescue.exception;

//Defined a incident cancel exception and made it s sub class of rescue system exception
//Defined the constructor so that the error message is passed on to the super class
public class IncidentCancelException extends RescueSystemException{

    public IncidentCancelException (String message) {
        super(message);
    }

}
