package wildliferescue.exception;

//Defined a incident not found exception class and made it s sub class of rescue system exception
//Defined the constructor so that the error message is passed on to the super class
public class IncidentNotFoundException extends RescueSystemException {

    public IncidentNotFoundException (String message) {
        super (message);
    }

}