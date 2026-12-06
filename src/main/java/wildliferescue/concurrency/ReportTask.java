package wildliferescue.concurrency;

//Importing the relavent codes and libraries
import java.util.concurrent.Callable;

import wildliferescue.model.RescueIncident;
import wildliferescue.service.IncidentManager;

//A task that reports one incident
//Callable is used instead of Runnable because it returns the new incident and can throw exceptions
public class ReportTask implements Callable<RescueIncident> {

    //Defining the variables
    private final IncidentManager incidentManager;
    private final ReportDetails details;

    //Constructor for the task
    public ReportTask(IncidentManager incidentManager, ReportDetails details) {
        this.incidentManager = incidentManager;
        this.details = details;
    }

    //This method runs on a pool thread when the task is submitted
    @Override
    public RescueIncident call() throws Exception {
        //Print the thread name to show that several threads are being used
        System.out.println("[" + Thread.currentThread().getName() + "] processing report at " + details.location());

        //Report the incident (this validates, generates the ID, calculates the priority and saves)
        return incidentManager.reportIncident(details.animal(), details.condition(), details.location(),
                details.risk(), details.noOfAnimals(), details.immediateDanger(),
                details.equipment(), details.reporter());
    }
}