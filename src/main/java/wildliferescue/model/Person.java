package wildliferescue.model;

//Setting person to an abstract class
public abstract class Person {

    //Defining the fields of a person
    protected String name;
    protected String phone;
    protected String email;

    public Person (String name, String phone, String email) {
        this.name = name;
        this.phone = phone;
        this.email = email;
    }

    //Getters and setters
    public String getName () { return this.name; }
    public String getPhone () { return this.phone; }
    public String getEmail () { return this.email; }

    public void setName (String name) {this.name = name; }
    public void setPhone (String phone) {this.phone = phone; }
    public void setEmail (String email) {this.email = email; }

    //Defining abstract method to get the role of the person
    public abstract String getRoleDescription () ;

}
