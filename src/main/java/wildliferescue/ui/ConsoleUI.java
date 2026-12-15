package wildliferescue.ui;

//Importing the relevant java libraries
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

//Importing the relevant codes and packages
import wildliferescue.concurrency.ConcurrentProcessor;
import wildliferescue.exception.RescueSystemException;
import wildliferescue.io.LoadCoordinatorData;
import wildliferescue.io.LoadEquipmentData;
import wildliferescue.io.LoadIncidentData;
import wildliferescue.io.LoadMemberData;
import wildliferescue.io.LoadTeamData;
import wildliferescue.model.Equipment;
import wildliferescue.model.RescueIncident;
import wildliferescue.model.RescueTeam;
import wildliferescue.model.TeamMember;
import wildliferescue.service.CoordinatorManager;
import wildliferescue.service.EquipmentManager;
import wildliferescue.service.IncidentManager;
import wildliferescue.service.MemberManager;
import wildliferescue.service.TeamManager;
import wildliferescue.service.TeamMatcher;

//This class will load the data and display the starting menu of the system
//It also holds the input and display methods that are shared by the three menus
public class ConsoleUI {

    //Scanner used to take inputs for the whole system
    private static final Scanner scanner = new Scanner(System.in);

    //Initializing the variables
    private CoordinatorManager coordinatorManager;
    private MemberManager memberManager;
    private EquipmentManager equipmentManager;
    private TeamManager teamManager;
    private IncidentManager incidentManager;
    private TeamMatcher teamMatcher;
    private ConcurrentProcessor concurrentProcessor;

    //This method will start the whole system
    public void start() {
        System.out.println("==========================================================");
        System.out.println("                  URBAN WILDLIFE RESCUE");
        System.out.println("               Rescue Coordination System");
        System.out.println("==========================================================");

        //Stop the system if the data was not loaded correctly
        if (!loadAllData()) {
            System.out.println("The system could not start because a data file could not be loaded.");
            return;
        }

        roleMenu();
        System.out.println("\nThank you for using Urban Wildlife Rescue. Goodbye!");
    }

    //This method will load all the CSV files in the correct order
    //Members and equipment are loaded before teams and teams are loaded before incidents
    private boolean loadAllData() {
        System.out.println("\nLoading system data...");

        try {
            //Load the coordinators from the CSV file
            try {
                coordinatorManager = new LoadCoordinatorData().loadCoordinatorCSV();
            } catch (FileNotFoundException e) {
                coordinatorManager = new CoordinatorManager();
                System.out.println("coordinators.csv was not found, starting with no coordinators");
            }

            //Load the members from the CSV file
            try {
                memberManager = new LoadMemberData().loadMemberCSV();
            } catch (FileNotFoundException e) {
                memberManager = new MemberManager();
                System.out.println("members.csv was not found, starting with no members");
            }

            //Load the equipment from the CSV file
            try {
                equipmentManager = new LoadEquipmentData().loadEquipmentCSV();
            } catch (FileNotFoundException e) {
                equipmentManager = new EquipmentManager();
                System.out.println("equipment.csv was not found, starting with no equipment");
            }

            //Load the teams from the CSV file using the loaded members and equipment
            try {
                teamManager = new LoadTeamData().loadTeamCSV(memberManager, equipmentManager);
            } catch (FileNotFoundException e) {
                teamManager = new TeamManager();
                System.out.println("teams.csv was not found, starting with no teams");
            }

            //Load the incidents from the CSV file using the loaded teams
            try {
                incidentManager = new LoadIncidentData().loadIncidentCSV(teamManager);
            } catch (FileNotFoundException e) {
                incidentManager = new IncidentManager(teamManager);
                System.out.println("incidents.csv was not found, starting with no incidents");
            }

        } catch (RescueSystemException e) {
            //If a CSV file has invalid data stop the system so the file is not overwritten
            System.out.println("Error: " + e.getMessage());
            return false;
        } catch (IOException e) {
            System.out.println("Error: A data file could not be read - " + e.getMessage());
            return false;
        }

        System.out.println("Coordinators loaded : " + coordinatorManager.getAllCoordinators().size());
        System.out.println("Members loaded      : " + memberManager.getAllMembers().size());
        System.out.println("Equipment loaded    : " + equipmentManager.getAllEquipment().size());
        System.out.println("Teams loaded        : " + teamManager.getAllTeams().size());
        System.out.println("Incidents loaded    : " + incidentManager.getAllIncidents().size());

        //Create the team matcher and concurrent processor using the loaded managers
        teamMatcher = new TeamMatcher(incidentManager, teamManager);
        concurrentProcessor = new ConcurrentProcessor(incidentManager, teamManager);
        return true;
    }

    //This method will allow the user to select their role
    private void roleMenu() {
        while (true) {
            System.out.println("\n------------------ MAIN MENU ------------------");
            System.out.println("1. Rescue Coordinator");
            System.out.println("2. Rescue Team");
            System.out.println("3. Reporter");
            System.out.println("0. Exit");
            int choice = readNumber("\nSelect an option: ", 1, 3);

            switch (choice) {
                case 1 -> new RescueCoordinatorMenu(coordinatorManager, memberManager, equipmentManager,
                        teamManager, incidentManager, teamMatcher, concurrentProcessor).start();
                case 2 -> new RescueTeamMenu(teamManager, incidentManager).start();
                case 3 -> new ReporterMenu(incidentManager, concurrentProcessor).start();
                case 0 -> { return; }
            }
        }
    }

    //This method will display a prompt and return the value entered by the user
    public static String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    //This method will read a number between min and max (0 is always accepted to go back)
    public static int readNumber(String prompt, int min, int max) {
        while (true) {
            String input = readLine(prompt);
            try {
                int number = Integer.parseInt(input);
                if (number == 0 || (number >= min && number <= max)) {
                    return number;
                }
            } catch (NumberFormatException e) {
                //The error message is displayed below
            }
            System.out.println("Please enter a number from " + min + " to " + max + " (or 0 to go back).\n");
            //The error above already leaves a blank line, so remove the one at the start of the prompt
            prompt = prompt.stripLeading();
        }
    }

    //This method will read a value and check it against the given format (null format means it only can't be blank)
    //Returns null if the user entered 0
    public static String readText(String prompt, String format, String errorMessage) {
        while (true) {
            String input = readLine(prompt);
            if (input.equals("0")) { return null; }
            if (!input.isBlank() && (format == null || input.matches(format))) {
                return input;
            }
            System.out.println(errorMessage + " Try again or enter 0 to exit.\n");
            //The error above already leaves a blank line, so remove the one at the start of the prompt
            prompt = prompt.stripLeading();
        }
    }

    //This method will only accept Y, N or 0 as the answer
    public static String readYesNo(String prompt) {
        while (true) {
            String input = readLine(prompt).toUpperCase();
            if (input.equals("Y") || input.equals("N") || input.equals("0")) {
                return input;
            }
            System.out.println("Please enter Y or N (or 0 to exit).\n");
            //The error above already leaves a blank line, so remove the one at the start of the prompt
            prompt = prompt.stripLeading();
        }
    }

    //This method will read numbers separated by commas (Eg - 1,3) and return them as a list
    //Returns null if the user entered 0
    public static List<Integer> readNumberList(String prompt, int max, boolean allowNone) {
        while (true) {
            String input = readLine(prompt);
            if (input.equals("0")) { return null; }

            List<Integer> numbers = new ArrayList<>();
            if (input.isBlank()) {
                if (allowNone) {
                    return numbers;
                }
                System.out.println("Select at least one option or enter 0 to exit.\n");
                prompt = prompt.stripLeading();
                continue;
            }

            //Check each number that was entered
            boolean valid = true;
            for (String part : input.split(",")) {
                try {
                    int number = Integer.parseInt(part.trim());
                    if (number < 1 || number > max) {
                        valid = false;
                    } else if (!numbers.contains(number)) {
                        numbers.add(number);
                    }
                } catch (NumberFormatException e) {
                    valid = false;
                }
            }

            if (valid) {
                return numbers;
            }
            System.out.println("Enter numbers from 1 to " + max + " separated by commas, or 0 to exit.\n");
            //The error above already leaves a blank line, so remove the one at the start of the prompt
            prompt = prompt.stripLeading();
        }
    }

    //This method will wait until the user presses enter
    public static void pause() {
        System.out.print("\nPress Enter to continue...");
        scanner.nextLine();
    }

    //This method will sort the incidents from the highest priority score to the lowest (bubble sort)
    public static void sortByPriority(List<RescueIncident> incidents) {
        for (int i = 0; i < incidents.size() - 1; i++) {
            for (int j = 0; j < incidents.size() - 1 - i; j++) {
                if (incidents.get(j).getPriorityScore() < incidents.get(j + 1).getPriorityScore()) {
                    RescueIncident temp = incidents.get(j);
                    incidents.set(j, incidents.get(j + 1));
                    incidents.set(j + 1, temp);
                }
            }
        }
    }

    //This method will display a table of incidents
    public static void printIncidentTable(List<RescueIncident> incidents) {
        System.out.printf("%-8s %-8s %-10s %-22s %-7s %-14s %-19s %-10s%n",
                "ID", "Animal", "Condition", "Location", "Danger", "Priority", "Status", "Team");
        System.out.println("-".repeat(104));

        for (RescueIncident i : incidents) {
            String danger = i.getImmediateDanger() ? "YES" : "NO";
            String priority = i.getPriorityLevel() + " (" + i.getPriorityScore() + ")";
            String team = (i.getRescueTeam() == null) ? "-" : i.getRescueTeam();
            System.out.printf("%-8s %-8s %-10s %-22s %-7s %-14s %-19s %-10s%n",
                    i.getIncidentID(), i.getAnimal(), i.getCondition(), i.getLocation(),
                    danger, priority, i.getStatus(), team);
        }
    }

    //This method will display all the details of an incident
    public static void printIncidentDetails(RescueIncident i) {
        System.out.println("\n----- Incident " + i.getIncidentID() + " -----");
        System.out.println("Animal type        : " + i.getAnimal());
        System.out.println("Condition          : " + i.getCondition());
        System.out.println("Location           : " + i.getLocation());
        System.out.println("Location risk      : " + i.getRisk());
        System.out.println("Number of animals  : " + i.getNoOfAnimals());
        System.out.println("Immediate danger   : " + (i.getImmediateDanger() ? "YES" : "NO"));
        System.out.println("Required equipment : " + i.getRequiredEquipment());
        System.out.println("Required skills    : " + i.getRequiredSkills());
        System.out.println("Priority           : " + i.getPriorityLevel() + " (score " + i.getPriorityScore() + ")");
        System.out.println("Status             : " + i.getStatus());
        System.out.println("Assigned team      : " + (i.getRescueTeam() == null ? "-" : i.getRescueTeam()));

        //Display the reporter details if they are available
        if (i.getReporter() != null) {
            System.out.println("Reporter           : " + i.getReporter().getName() + " (" + i.getReporter().getRoleDescription() + ")");
            System.out.println("Reporter phone     : " + i.getReporter().getPhone());
            System.out.println("Reporter email     : " + i.getReporter().getEmail());
        }
    }

    //This method will display a table of teams
    public static void printTeamTable(List<RescueTeam> teams) {
        System.out.printf("%-10s %-8s %-22s %-30s %-9s %-12s%n",
                "Team ID", "Members", "Animal types", "Skills", "Workload", "Status");
        System.out.println("-".repeat(96));

        for (RescueTeam t : teams) {
            String workload = t.getActiveIncidentCount() + "/" + t.getMaxNoSimulIncidents();
            System.out.printf("%-10s %-8d %-22s %-30s %-9s %-12s%n",
                    t.getTeamID(), t.getMembers().size(), t.getAnimalCategories(), t.getSkills(), workload, t.getStatus());
        }
    }

    //This method will display the details, members and equipment of a team
    public static void printTeamProfile(RescueTeam t) {
        System.out.println("\n----- Team " + t.getTeamID() + " -----");
        System.out.println("Status            : " + t.getStatus());
        System.out.println("Animal types      : " + t.getAnimalCategories());
        System.out.println("Skills            : " + t.getSkills());
        System.out.println("Workload          : " + t.getActiveIncidentCount() + "/" + t.getMaxNoSimulIncidents());
        System.out.println("Active incidents  : " + t.getActiveIncidents());

        System.out.println("\nMembers:");
        printMemberTable(t.getMembers());

        System.out.println("\nEquipment:");
        if (t.getEquipment().isEmpty()) {
            System.out.println("This team has no equipment.");
        } else {
            printEquipmentTable(new ArrayList<>(t.getEquipment()));
        }
    }

    //This method will display a table of members
    public static void printMemberTable(List<TeamMember> members) {
        System.out.printf("%-9s %-22s %-22s %-11s %-25s%n", "Staff ID", "Name", "Role", "Phone", "Email");
        System.out.println("-".repeat(92));

        for (TeamMember m : members) {
            System.out.printf("%-9s %-22s %-22s %-11s %-25s%n",
                    m.getStaffID(), m.getName(), m.getRole(), m.getPhone(), m.getEmail());
        }
    }

    //This method will display a table of equipment
    public static void printEquipmentTable(List<Equipment> equipment) {
        System.out.printf("%-8s %-25s %-10s %-16s%n", "ID", "Name", "Model", "Type");
        System.out.println("-".repeat(62));

        for (Equipment e : equipment) {
            System.out.printf("%-8s %-25s %-10s %-16s%n", e.getEquipmentId(), e.getName(), e.getModel(), e.getType());
        }
    }
}