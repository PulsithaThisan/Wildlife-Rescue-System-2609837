package wildliferescue.concurrency;

//Importing the relavent codes and libraries
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import wildliferescue.exception.SaveIncidentException;
import wildliferescue.model.RescueIncident;
import wildliferescue.model.RescueTeam;
import wildliferescue.service.IncidentManager;
import wildliferescue.service.PriorityClassifier;
import wildliferescue.service.TeamManager;
import wildliferescue.service.TeamMatcher;

public class ConcurrentProcessor {

    //Number of threads in each pool
    private static final int THREADS = 4;

    //Defining the variables
    private final IncidentManager incidentManager;
    private final PriorityClassifier priorityClassifier;
    private final TeamMatcher teamMatcher;
    @SuppressWarnings("unused")
    private final TeamManager teamManager;

    //Constructor for the processor
    public ConcurrentProcessor(IncidentManager incidentManager, TeamManager teamManager) {
        this.incidentManager = incidentManager;
        this.priorityClassifier = new PriorityClassifier();
        this.teamManager = teamManager;
        this.teamMatcher = new TeamMatcher(incidentManager,teamManager);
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

    //This method processes a batch of incoming priority classify requests at the same time
    public List<PriorityResult> classifyPriorities () throws InterruptedException, SaveIncidentException {
        //Create a pool of fixed number of threads
        ExecutorService pool = Executors.newFixedThreadPool(THREADS);
        List<Future<PriorityResult>> futures = new ArrayList<>();
        List<RescueIncident> pending = incidentManager.getAllPendingIncidents();
        List<PriorityResult> results = new ArrayList<>();

        try {
            //Submit all the classify request and add it to the futures list
            for (RescueIncident incident : pending) {
                futures.add(pool.submit(new PriorityTask(priorityClassifier, incident)));
            }

            //Collect the results in the order they were submitted
            for (int i = 0; i < futures.size(); i++) {
                try {
                    //get() waits until this task has finished
                    PriorityResult current = futures.get(i).get();
                    pending.get(i).setPriority(current.level(), current.score());
                    results.add(futures.get(i).get());
                } catch (ExecutionException e) {
                    //The task threw an exception, unwrap it to show the real message
                    //One bad report does not stop the other reports
                    System.out.println("Priority classify failed for %s: %s".formatted(pending.get(i).getIncidentID(), e.getCause().getMessage()));
                }
            }

            incidentManager.saveAll();
        } finally {
            pool.shutdown();
        }

        return results;
    }

    //This method processes a batch of team searches at the same time
    public Map<String, List<RescueTeam>> findTeams () throws InterruptedException {
        //Create a pool of fixed number of threads
        ExecutorService pool = Executors.newFixedThreadPool(THREADS);
        List<Future<List<RescueTeam>>> futures = new ArrayList<>();
        List<RescueIncident> pending = incidentManager.getAllPendingIncidents();
        Map<String, List<RescueTeam>> searchResults = new LinkedHashMap<>();

        try {
            //Submit all the search request and all it to the futures list
            for (RescueIncident incident : pending) {
                futures.add(pool.submit(new MatchTask(teamMatcher, incident)));
            }

            //Collect the results in the order they were submitted
            for (int i = 0; i < futures.size(); i++) {
                try {
                    //get() waits until this task has finished
                    searchResults.put(pending.get(i).getIncidentID(), futures.get(i).get());
                } catch (ExecutionException e) {
                    //The task threw an exception, unwrap it to show the real message
                    //One bad report does not stop the other reports
                    System.out.println("Team searching failed for %s: %s".formatted(pending.get(i).getIncidentID(), e.getCause().getMessage()));
                }
            }
        } finally {
            pool.shutdown();
        }

        return searchResults;
    }
}