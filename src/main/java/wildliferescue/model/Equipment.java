package wildliferescue.model;

public class Equipment {

    //Define the variables
    private final String name;
    private final String model;

    //Define the constructor
    public Equipment (String name, String model) {
        this.name = name;
        this.model = model;
    }

    //Getters and setters
    public String getName () { return this.name; }
    public String getModel () { return this.model; }

}
