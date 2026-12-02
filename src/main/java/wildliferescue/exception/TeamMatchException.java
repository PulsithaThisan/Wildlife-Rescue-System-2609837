package wildliferescue.exception;

//Created a team match exception and made it a subclass of rescue system exception
//Defined the constructor so that the error message is passed on to the super class
public class TeamMatchException extends RescueSystemException{

    public TeamMatchException (String message) {
        super (message);
    }

}
