package wildliferescue.ui;

//Importing the relevant java libraries
import java.util.ArrayList;
import java.util.List;

import wildliferescue.exception.RescueSystemException;
import wildliferescue.exception.TeamNotFoundException;
import wildliferescue.model.RescueIncident;
import wildliferescue.model.RescueTeam;
import wildliferescue.service.IncidentManager;
import wildliferescue.service.TeamManager;

//This class holds all the functions a rescue team is able to do
//If the user enters 0 the current task is cancelled and the user is sent back to the menu
public class RescueTeamMenu {

    //Initializing the variables
    private final TeamManager teamManager;
    private final IncidentManager incidentManager;

    //Stores the team that is currently logged in
    private RescueTeam loggedInTeam;

    //Constructor for the rescue team menu
    public RescueTeamMenu(TeamManager teamManager, IncidentManager incidentManager) {
        this.teamManager = teamManager;
        this.incidentManager = incidentManager;
    }

    //This method will allow a team to log in using the team ID
    public void start() {
        System.out.println("\n----- Rescue team login -----");

        while (true) {
            String id = ConsoleUI.readLine("Enter your team ID (Eg - TEAM-0001) or 0 to go back: ");
            if (id.equals("0")) { return; }
            try {
                loggedInTeam = teamManager.searchTeam(id);
                break;
            } catch (TeamNotFoundException e) {
                System.out.println(e.getMessage() + "\n");
            }
        }

        System.out.println("Welcome, team " + loggedInTeam.getTeamID() + "!");
        teamMenu();
    }

    //This method will display the rescue team menu
    private void teamMenu() {
        while (true) {
            System.out.println("\n------------------ RESCUE TEAM (" + loggedInTeam.getTeamID() + ") ------------------");
            System.out.println("1. View my team profile");
            System.out.println("2. View assigned incidents");
            System.out.println("3. Mark an incident as completed");
            System.out.println("0. Logout");
            int choice = ConsoleUI.readNumber("\nSelect an option: ", 1, 3);

            try {
                switch (choice) {
                    case 1 -> ConsoleUI.printTeamProfile(loggedInTeam);
                    case 2 -> viewAssignedIncidents();
                    case 3 -> markIncidentsComplete();
                    case 0 -> {
                        System.out.println("Logged out.");
                        return;
                    }
                }
            } catch (RescueSystemException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    //This method will allow the team to view the incidents assigned to them
    private void viewAssignedIncidents() throws RescueSystemException {
        List<RescueIncident> assigned = getAssignedIncidents();
        if (assigned.isEmpty()) {
            System.out.println("\nNo incidents were assigned.");
            return;
        }

        System.out.println("\nAssigned incidents:");
        ConsoleUI.printIncidentTable(assigned);

        while (true) {
            //Obtain an incident that is assigned to the team
            String id = ConsoleUI.readLine("\nEnter an incident ID to view (or 0 to go back): ").toUpperCase();
            if (id.equals("0")) { return; }
            if (!loggedInTeam.getActiveIncidents().contains(id)) {
                System.out.println("Incident is not in your assigned list. Re-enter an incident ID or enter 0 to go back.");
                continue;
            }

            ConsoleUI.printIncidentDetails(incidentManager.searchIncident(id));

            String another = ConsoleUI.readYesNo("\nView another incident? (Y/N): ");
            if (!another.equals("Y")) { return; }
        }
    }

    //This method will allow the team to mark their incidents as completed
    private void markIncidentsComplete() throws RescueSystemException {
        while (true) {
            List<RescueIncident> assigned = getAssignedIncidents();
            if (assigned.isEmpty()) {
                System.out.println("\nThere are no incidents assigned to your team.");
                return;
            }

            System.out.println("\nAssigned incidents:");
            ConsoleUI.printIncidentTable(assigned);

            //Obtain an incident that is assigned to the team
            String id = ConsoleUI.readLine("\nEnter the incident ID to mark as completed (or 0 to go back): ").toUpperCase();
            if (id.equals("0")) { return; }
            if (!loggedInTeam.getActiveIncidents().contains(id)) {
                System.out.println("Incident is not in your assigned list. Re-enter an incident ID or enter 0 to go back.");
                continue;
            }

            //Mark the incident as completed
            try {
                teamManager.markIncidentComplete(id, incidentManager, loggedInTeam.getTeamID());
                System.out.println("Incident " + id + " is marked as completed.");
            } catch (RescueSystemException e) {
                System.out.println("Error: " + e.getMessage());
            }

            String another = ConsoleUI.readYesNo("Mark another incident as completed? (Y/N): ");
            if (!another.equals("Y")) { return; }
        }
    }

    //This method will return all the active incidents of the logged in team
    private List<RescueIncident> getAssignedIncidents() throws RescueSystemException {
        List<RescueIncident> assigned = new ArrayList<>();
        for (String id : loggedInTeam.getActiveIncidents()) {
            assigned.add(incidentManager.searchIncident(id));
        }
        ConsoleUI.sortByPriority(assigned);
        return assigned;
    }
}