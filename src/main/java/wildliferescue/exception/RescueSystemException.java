package wildliferescue.exception;

//This creates our own sub class under the Exception class within java
//Through this we are able to create our own exceptions and pass to the parent class exceptions
public class RescueSystemException extends Exception{

    //Creating a construtor for the system exception and passing the message into its parent class
    public RescueSystemException (String message) {
        super(message);
    }

}
