package wildliferescue.exception;

//Defined a invalid equipment information class and made it s sub class of rescue system exception
//Defined the constructor so that the error message is passed on to the super class
public class InvalidEquipmentInformationException extends RescueSystemException {

    public InvalidEquipmentInformationException (String message) {
        super (message);
    }

}
