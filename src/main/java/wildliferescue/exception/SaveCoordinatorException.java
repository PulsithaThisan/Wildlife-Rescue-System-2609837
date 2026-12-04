package wildliferescue.exception;

//Defined a save coordinator exception and made it s sub class of rescue system exception
//Defined the constructor so that the error message is passed on to the super class
public class SaveCoordinatorException extends RescueSystemException{

    public SaveCoordinatorException (String message) {
        super(message);
    }

}
