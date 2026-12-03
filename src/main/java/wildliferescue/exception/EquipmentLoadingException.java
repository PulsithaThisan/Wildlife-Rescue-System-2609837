package wildliferescue.exception;

//Defined a equipment loading exception and made it s sub class of rescue system exception
//Defined the constructor so that the error message is passed on to the super class
public class EquipmentLoadingException extends RescueSystemException {

    public EquipmentLoadingException (String message) {
        super (message);
    }

}
