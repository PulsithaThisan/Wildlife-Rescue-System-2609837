package wildliferescue.exception;

//Defined a team loading exception and made it s sub class of rescue system exception
//Defined the constructor so that the error message is passed on to the super class
public class TeamLoadingException extends RescueSystemException {

    public TeamLoadingException (String message) {
        super (message);
    }

}
