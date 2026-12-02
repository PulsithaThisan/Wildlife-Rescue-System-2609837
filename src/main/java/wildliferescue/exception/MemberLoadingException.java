package wildliferescue.exception;

//Defined a member loading exception and made it s sub class of rescue system exception
//Defined the constructor so that the error message is passed on to the super class
public class MemberLoadingException extends RescueSystemException {

    public MemberLoadingException (String message) {
        super (message);
    }

}
