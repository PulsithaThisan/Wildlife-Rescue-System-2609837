package wildliferescue.exception;

//Created an report generation exception and made it a subclass of rescue system exception
//Defined the constructor so that the error message is passed on to the super class
public class ReportGenerationException extends RescueSystemException{

    public ReportGenerationException (String message) {
        super(message);
    }

}
