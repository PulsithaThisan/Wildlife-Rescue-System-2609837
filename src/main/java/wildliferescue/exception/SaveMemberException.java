package wildliferescue.exception;

//Defined a save member exception and made it s sub class of rescue system exception
//Defined the constructor so that the error message is passed on to the super class
public class SaveMemberException extends RescueSystemException{

    public SaveMemberException (String message) {
        super(message);
    }

}

