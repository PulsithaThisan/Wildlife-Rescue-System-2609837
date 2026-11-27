package wildliferescue.exception;

//Created an team not found exception and made it a subclass of rescue system exception
//Defined the constructor so that the error message is passed on to the super class
public class TeamNotFoundException extends RescueSystemException{

    public TeamNotFoundException (String message) {
        super(message);
    }

}