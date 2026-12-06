package wildliferescue.concurrency;

//Importing the relavent codes and libraries
import java.util.List;
import java.util.concurrent.Callable;

import wildliferescue.model.RescueIncident;
import wildliferescue.model.RescueTeam;
import wildliferescue.service.TeamMatcher;

//A task that searches for one available teams
//Callable is used instead of Runnable because it returns the new incident and can throw exceptions
public class MatchTask implements Callable<List<RescueTeam>>{

    //Defining the variables
    private final TeamMatcher teamMatcher;
    private final RescueIncident match;

    //Constructor for the task
    public MatchTask(TeamMatcher teamMatcher, RescueIncident match) {
        this.teamMatcher = teamMatcher;
        this.match = match;
    }

    //This method runs on a pool thread when the task is submitted
    @Override
    public List<RescueTeam> call() throws Exception {
        //Print the thread name to show that several threads are being used
        System.out.println("Suitable teams for incident - " + match.getIncidentID() + " is being found at - [" + Thread.currentThread().getName() + "]");

        //Return the list of suitable teams
        return teamMatcher.matchTeams(match.getIncidentID());
    }

}
