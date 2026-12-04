package wildliferescue.exception;

//Defined a save incident exception and made it s sub class of rescue system exception
//Defined the constructor so that the error message is passed on to the super class
public class SaveIncidentException extends RescueSystemException{

    public SaveIncidentException (String message) {
        super(message);
    }

}
