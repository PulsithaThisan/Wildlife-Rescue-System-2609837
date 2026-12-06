package wildliferescue.concurrency;

//Importing the relavent codes and libraries
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import wildliferescue.model.RescueIncident;
import wildliferescue.service.IncidentManager;

public class ConcurrentProcessor {

    //Number of threads in each pool
    private static final int THREADS = 4;

    //Defining the variables
    private final IncidentManager incidentManager;

    //Constructor for the processor
    public ConcurrentProcessor(IncidentManager incidentManager) {
        this.incidentManager = incidentManager;
    }

    //This method processes a batch of incoming reports at the same time
    //Returns the incidents that were reported successfully
    public List<RescueIncident> processReports(List<ReportDetails> reports) throws InterruptedException {
        //Create a pool with a fixed number of threads
        ExecutorService pool = Executors.newFixedThreadPool(THREADS);
        List<Future<RescueIncident>> futures = new ArrayList<>();
        List<RescueIncident> reported = new ArrayList<>();

        try {
            //Submit one task per report, the tasks start running straight away
            for (ReportDetails details : reports) {
                futures.add(pool.submit(new ReportTask(incidentManager, details)));
            }

            //Collect the results in the order the reports were submitted
            for (int i = 0; i < futures.size(); i++) {
                try {
                    //get() waits until this task has finished
                    reported.add(futures.get(i).get());
                } catch (ExecutionException e) {
                    //The task threw an exception, unwrap it to show the real message
                    //One bad report does not stop the other reports
                    System.out.println("Report %d failed: %s".formatted(i + 1, e.getCause().getMessage()));
                }
            }
        } finally {
            //Shutting down the pool
            pool.shutdown();
        }

        return reported;
    }
}