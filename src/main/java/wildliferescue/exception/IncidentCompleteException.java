package wildliferescue.exception;

//Defined a incident complete exception and made it s sub class of rescue system exception
//Defined the constructor so that the error message is passed on to the super class
public class IncidentCompleteException extends RescueSystemException{

    public IncidentCompleteException (String message) {
        super(message);
    }

}
