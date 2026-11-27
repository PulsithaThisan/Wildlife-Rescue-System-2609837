package wildliferescue.exception;

//Defined a member not found exception class and made it s sub class of rescue system exception
//Defined the constructor so that the error message is passed on to the super class
public class MemberNotFoundException extends RescueSystemException {

    public MemberNotFoundException (String message) {
        super (message);
    }

}
