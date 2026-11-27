package wildliferescue.exception;

//Defined a invalid team information exception and made it s sub class of rescue system exception
//Defined the constructor so that the error message is passed on to the super class
public class InvalidTeamInformationException extends RescueSystemException {

    public InvalidTeamInformationException (String message) {
        super (message);
    }

}
