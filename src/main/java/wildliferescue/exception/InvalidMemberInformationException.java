package wildliferescue.exception;

//Defined a invalid member information class and made it s sub class of rescue system exception
//Defined the constructor so that the error message is passed on to the super class
public class InvalidMemberInformationException extends RescueSystemException {

    public InvalidMemberInformationException (String message) {
        super (message);
    }

}
