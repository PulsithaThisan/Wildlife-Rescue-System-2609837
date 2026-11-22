package wildliferescue.exception;

//Created and invalid animal type exception and made it a subclass of rescue system exception
//Defined the constructor so that the error message is passed on to the super class
public class MissingLocationException extends RescueSystemException {

    public MissingLocationException (String message) {
        super (message);
    }

}
