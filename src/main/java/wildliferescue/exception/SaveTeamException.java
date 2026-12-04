package wildliferescue.exception;

//Defined a save team exception and made it s sub class of rescue system exception
//Defined the constructor so that the error message is passed on to the super class
public class SaveTeamException extends RescueSystemException{

    public SaveTeamException (String message) {
        super(message);
    }

}


