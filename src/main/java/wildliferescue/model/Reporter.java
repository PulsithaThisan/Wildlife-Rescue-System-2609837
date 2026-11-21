package wildliferescue.model;

public class Reporter extends Person {

    private final boolean isStaff;

    public Reporter (String name, String phone, String email, String role, boolean isStaff) {
        super(name, phone, email);
        this.isStaff = isStaff;
    }

    @Override 
    public String getRoleDescription () {return isStaff ? "Staff Reporter" : "Public Reporter" ;}

}
