package wildliferescue.model;

//Set class to a subclass of Person
public class TeamMember extends Person{

    //Define the variables
    private final String staffID;
    private String role;

    //Define the constructor and call the super class
    public TeamMember (String name, String phone, String email, String staffID, String role) {
        super(name, phone, email);
        this.staffID = staffID;
        this.role = role;
    }

    //Implement the overriding methods
    @Override 
    public String getRoleDescription () { return "Team Member - %s".formatted(role);}

    //Getters and setters
    public String getRole () { return this.role; }
    public String getStaffID () { return this.staffID; }
    public void setRole (String role) { this.role = role; }


}
