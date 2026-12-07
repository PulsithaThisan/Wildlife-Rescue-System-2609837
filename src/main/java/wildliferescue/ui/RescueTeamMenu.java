package wildliferescue.ui;

//Importing the relavent codes and libraries
import java.util.ArrayList;
import java.util.List;

import wildliferescue.exception.RescueSystemException;
import wildliferescue.model.RescueIncident;
import wildliferescue.model.RescueTeam;
import wildliferescue.service.IncidentManager;
import wildliferescue.service.TeamManager;

//This class holds every function of a rescue team
//Entering 0 at a prompt returns the team to the rescue team menu
public class RescueTeamMenu {

    //Defining the variables (the shared console helpers and the managers used by the team)
    private final ConsoleUI ui;
    private final TeamManager teamManager;
    private final IncidentManager incidentManager;

    //The team that is currently logged in
    private RescueTeam loggedInTeam;

    //Constructor for the rescue team menu
    public RescueTeamMenu(ConsoleUI ui, TeamManager teamManager, IncidentManager incidentManager) {
        this.ui = ui;
        this.teamManager = teamManager;
        this.incidentManager = incidentManager;
    }

    //This method will allow a team to log in with their team ID and then open the team menu
    public void start() {
        ui.printSectionTitle("Rescue team login");

        while (true) {
            String id = ui.readLine("Enter your team ID (e.g. TEAM-0001) or 0 to go back: ");
            //Go back to the main menu if 0 is entered
            if (id.equals(ConsoleUI.EXIT)) { return; }

            try {
                //Search for the team and open the team menu if it is found
                loggedInTeam = teamManager.searchTeam(id);
                ui.printSuccess("Welcome, team " + loggedInTeam.getTeamID() + "!");
                teamMenu();
                return;
            } catch (RescueSystemException e) {
                ui.printError(e.getMessage());
            }
        }
    }

    //This method will show the team menu and run the option selected by the team
    private void teamMenu() {
        while (true) {
            ui.printMenu("RESCUE TEAM  [" + loggedInTeam.getTeamID() + "]",
                    "View my team profile",
                    "View assigned incidents",
                    "Mark an incident as completed");
            int choice = ui.readMenuChoice(3, "Logout");

            switch (choice) {
                case 1 -> ui.printTeamProfile(loggedInTeam);
                case 2 -> ui.runAction(this::viewAssignedIncidents);
                case 3 -> ui.runAction(this::markIncidentsComplete);
                case 0 -> {
                    ui.printSuccess("Logged out.");
                    return;
                }
            }
        }
    }

    //This method will show the team's incidents and allow the team to view them one at a time
    private void viewAssignedIncidents() throws RescueSystemException {
        //Get the incidents assigned to the logged in team
        List<RescueIncident> assigned = getAssignedIncidents();
        if (assigned.isEmpty()) {
            ui.printInfo("No incidents were assigned.");
            return;
        }
        ui.printIncidentTable("Assigned incidents", assigned);

        while (true) {
            RescueIncident incident = readAssignedIncident("Enter an incident ID to view (or 0 to go back): ");
            if (incident == null) { return; }

            //Show the details of the selected incident
            ui.printIncidentDetails(incident);

            //Ask if the team wants to view another incident
            Boolean another = ui.readYesNoOrExit("View another incident? (Y/N): ");
            if (another == null || !another) { return; }
        }
    }

    //This method will allow the team to mark its incidents as completed, one after another
    private void markIncidentsComplete() throws RescueSystemException {
        while (true) {
            List<RescueIncident> assigned = getAssignedIncidents();
            if (assigned.isEmpty()) {
                ui.printInfo("There are no incidents assigned to your team.");
                return;
            }
            ui.printIncidentTable("Assigned incidents", assigned);

            //Select the incident that should be marked as completed
            RescueIncident incident = readAssignedIncident("Enter the incident ID to mark as completed (or 0 to go back): ");
            if (incident == null) { return; }

            try {
                //Mark the incident as completed using the team manager
                teamManager.markIncidentComplete(incident.getIncidentID(), incidentManager, loggedInTeam.getTeamID());
                ui.printSuccess("Incident " + incident.getIncidentID() + " is marked as completed.");
            } catch (RescueSystemException e) {
                ui.printError(e.getMessage());
            }

            //Ask if the team wants to mark another incident as completed
            Boolean another = ui.readYesNoOrExit("Mark another incident as completed? (Y/N): ");
            if (another == null || !another) { return; }
        }
    }

    //Helper methods

    //This method will return the incidents the logged in team is working on, highest priority first
    private List<RescueIncident> getAssignedIncidents() throws RescueSystemException {
        List<RescueIncident> list = new ArrayList<>();
        for (String id : loggedInTeam.getActiveIncidents()) {
            list.add(incidentManager.searchIncident(id));
        }
        return ui.sortByPriority(list);
    }

    //This method will ask for an incident ID until it is one of the team's incidents (null if the user entered 0)
    private RescueIncident readAssignedIncident(String prompt) throws RescueSystemException {
        while (true) {
            String id = ui.readLine(prompt).toUpperCase();
            if (id.equals(ConsoleUI.EXIT)) { return null; }

            if (loggedInTeam.getActiveIncidents().contains(id)) {
                return incidentManager.searchIncident(id);
            }
            ui.printError("Incident is not in your assigned list. Re-enter an incident ID or enter 0 to go back.");
        }
    }
}