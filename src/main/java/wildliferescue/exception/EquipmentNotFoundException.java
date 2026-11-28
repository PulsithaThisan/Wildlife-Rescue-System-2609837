package wildliferescue.exception;

//Defined a equipment not found exception class and made it s sub class of rescue system exception
//Defined the constructor so that the error message is passed on to the super class
public class EquipmentNotFoundException extends RescueSystemException {

    public EquipmentNotFoundException (String message) {
        super (message);
    }

}
