package wildliferescue.model;

//Set class to a subclass of Person
public class RescueCoordinator extends Person {

    //Define the variables
    private final String staffID ;

    //Define the constructor and call the super class
    public RescueCoordinator (String name, String phone, String email, String staffID) {
        super(name, phone, email);
        this.staffID = staffID;
    }

    //Getter for staff ID
    public String getStaffID () { return this.staffID; }

    //Implement the overriding methods
    @Override 
    public String getRoleDescription () { return "Rescue Cordinator"; }

}
