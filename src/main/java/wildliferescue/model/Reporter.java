package wildliferescue.model;

//Set class to a subclass of Person
public class Reporter extends Person {

    //Define the variables
    private final boolean isStaff;

    //Define the constructor and call the super class
    public Reporter (String name, String phone, String email, boolean isStaff) {
        super(name, phone, email);
        this.isStaff = isStaff;
    }

    //Implement the overriding methods
    @Override 
    public String getRoleDescription () {return isStaff ? "Staff Reporter" : "Public Reporter" ;}

    //Getter for isStaff value
    public boolean getIsStaff () {return this.isStaff; }

}
