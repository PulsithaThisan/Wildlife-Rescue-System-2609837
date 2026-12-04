package wildliferescue.exception;

//Defined a save equipment exception and made it s sub class of rescue system exception
//Defined the constructor so that the error message is passed on to the super class
public class SaveEquipmentException extends RescueSystemException{

    public SaveEquipmentException (String message) {
        super(message);
    }

}

