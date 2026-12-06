package wildliferescue.concurrency;

//Importing the relavent codes and libraries

import java.util.concurrent.Callable;

import wildliferescue.model.RescueIncident;
import wildliferescue.service.PriorityClassifier;

//A task that calculates one incidents priority
//Callable is used instead of Runnable because it returns the new incident and can throw exceptions
public class PriorityTask implements Callable<PriorityResult>{

    //Defining the variables
    private final PriorityClassifier priorityClassifier;
    private final RescueIncident pending;

    //Constructor for the task
    public PriorityTask(PriorityClassifier priorityClassifier, RescueIncident pending) {
        this.priorityClassifier = priorityClassifier;
        this.pending = pending;
    }

    //This method runs on a pool thread when the task is submitted
    @Override
    public PriorityResult call() throws Exception {
        //Print the thread name to show that several threads are being used
        System.out.println("Incident - " + pending.getIncidentID() + " is being processed at - [" + Thread.currentThread().getName() + "]");

        //Classify the incident that is being processed in the priority score calculator
        int score = priorityClassifier.priorityScore(pending.getCondition(), pending.getImmediateDanger(), pending.getNoOfAnimals(), pending.getRisk());
        return new PriorityResult(pending.getIncidentID(), score, priorityClassifier.categorizeScore(score));
    }

}
