package wildliferescue.service;

//Importing atomic integer package
//Allows to handel counter variables properly when multi threadding
import java.util.concurrent.atomic.AtomicInteger;

public class IdGenerator {

    //Defining the variables
    private final String prefix;
    private final AtomicInteger counter;

    //Defining the constructor
    public IdGenerator (String prefix, int startVal) {
        this.prefix = prefix;
        this.counter = new AtomicInteger(startVal);
    }

    //This method provides the next ID number according to the current number
    public String nextId () {
        int number = counter.incrementAndGet();
        return "%s-%04d".formatted(prefix, number);
    }

    //This method is used to update the current counter to the last incident number saved to continue from the stopping point
    public void updateIfHigher (int existingNum) {
        counter.accumulateAndGet(existingNum, Math::max);
    }


}
