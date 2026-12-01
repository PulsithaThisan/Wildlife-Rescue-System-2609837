package wildliferescue.exception;

//Defined a invalid incident information exception class and made it a sub class of rescue system exception
//Defined the constructor so that the error message is passed on to the super class
public class InvalidIncidentInformationException extends RescueSystemException {

    public InvalidIncidentInformationException (String message) {
        super (message);
    }

}
