package wildliferescue.exception;

//Created an unable to calculate priority exception and made it a subclass of rescue system exception
//Defined the constructor so that the error message is passed on to the super class
public class UnableToCalculatePriorityException extends RescueSystemException {

    public UnableToCalculatePriorityException (String messgae) {
        super (messgae);
    }

}
