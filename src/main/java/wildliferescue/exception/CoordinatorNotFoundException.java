package wildliferescue.exception;

//Defined a coordinator not found exception class and made it s sub class of rescue system exception
//Defined the constructor so that the error message is passed on to the super class
public class CoordinatorNotFoundException extends RescueSystemException {

    public CoordinatorNotFoundException (String message) {
        super (message);
    }

}
