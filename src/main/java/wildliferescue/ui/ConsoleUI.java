package wildliferescue.ui;

//Importing the relavent codes and libraries
import java.io.FileDescriptor;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

import wildliferescue.concurrency.ConcurrentProcessor;
import wildliferescue.exception.RescueSystemException;
import wildliferescue.io.LoadCoordinatorData;
import wildliferescue.io.LoadEquipmentData;
import wildliferescue.io.LoadIncidentData;
import wildliferescue.io.LoadMemberData;
import wildliferescue.io.LoadTeamData;
import wildliferescue.model.Equipment;
import wildliferescue.model.Reporter;
import wildliferescue.model.RescueIncident;
import wildliferescue.model.RescueTeam;
import wildliferescue.model.TeamMember;
import wildliferescue.model.enums.AnimalType;
import wildliferescue.model.enums.IncidentStatus;
import wildliferescue.model.enums.PriorityLevel;
import wildliferescue.model.enums.TeamStatus;
import wildliferescue.service.CoordinatorManager;
import wildliferescue.service.EquipmentManager;
import wildliferescue.service.IncidentManager;
import wildliferescue.service.MemberManager;
import wildliferescue.service.TeamManager;
import wildliferescue.service.TeamMatcher;

//This class starts the console user interface: it loads the data, shows the role menu
//and holds the input and display helpers shared by the three role menus
//(RescueCoordinatorMenu, RescueTeamMenu and ReporterMenu)
public class ConsoleUI {

    //Defining the variables

    //Set this to false if the terminal does not support colours
    private static final boolean USE_COLOUR = true;

    //ANSI colour codes used to style the console
    static final String RESET  = "\u001B[0m";
    static final String BOLD   = "\u001B[1m";
    static final String DIM    = "\u001B[2m";
    static final String RED    = "\u001B[31m";
    static final String GREEN  = "\u001B[32m";
    static final String YELLOW = "\u001B[33m";
    static final String BLUE   = "\u001B[34m";
    static final String CYAN   = "\u001B[36m";

    //The width of the menu boxes
    private static final int BOX_WIDTH = 60;

    //One scanner for the whole program
    private final Scanner scanner = new Scanner(System.in);

    //One object of each manager, shared by every menu
    private CoordinatorManager coordinatorManager;
    private MemberManager memberManager;
    private EquipmentManager equipmentManager;
    private TeamManager teamManager;
    private IncidentManager incidentManager;
    private TeamMatcher teamMatcher;
    private ConcurrentProcessor concurrentProcessor;

    //Startup methods (load every CSV file before the menu is shown)

    //This method will start the whole system
    public void start() {
        //Print in UTF-8 so the box characters show correctly on every terminal
        System.setOut(new PrintStream(new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8));

        //Print the banner of the system
        printBanner();

        //Stop the program if the data could not be loaded safely
        if (!loadAllData()) {
            printError("The system could not start because the data files could not be loaded.");
            printInfo("Fix the file shown above and run the program again.");
            return;
        }

        //Open the role menu and print the goodbye message once the user exits
        roleMenu();
        printGoodbye();
    }

    //This method will load the CSV files in the correct order
    //Members and equipment must be loaded before teams, and teams before incidents
    private boolean loadAllData() {
        printSectionTitle("Loading system data");

        try {
            //Load the coordinators
            try {
                coordinatorManager = new LoadCoordinatorData().loadCoordinatorCSV();
                printSuccess("Coordinators loaded  : " + coordinatorManager.getAllCoordinators().size());
            } catch (FileNotFoundException e) {
                coordinatorManager = new CoordinatorManager();
                printWarning("coordinators.csv not found - starting with no coordinators");
            }

            //Load the members
            try {
                memberManager = new LoadMemberData().loadMemberCSV();
                printSuccess("Members loaded       : " + memberManager.getAllMembers().size());
            } catch (FileNotFoundException e) {
                memberManager = new MemberManager();
                printWarning("members.csv not found - starting with no members");
            }

            //Load the equipment
            try {
                equipmentManager = new LoadEquipmentData().loadEquipmentCSV();
                printSuccess("Equipment loaded     : " + equipmentManager.getAllEquipment().size());
            } catch (FileNotFoundException e) {
                equipmentManager = new EquipmentManager();
                printWarning("equipment.csv not found - starting with no equipment");
            }

            //Load the teams (needs the members and equipment)
            try {
                teamManager = new LoadTeamData().loadTeamCSV(memberManager, equipmentManager);
                printSuccess("Teams loaded         : " + teamManager.getAllTeams().size());
            } catch (FileNotFoundException e) {
                teamManager = new TeamManager();
                printWarning("teams.csv not found - starting with no teams");
            }

            //Load the incidents (needs the teams)
            try {
                incidentManager = new LoadIncidentData().loadIncidentCSV(teamManager);
                printSuccess("Incidents loaded     : " + incidentManager.getAllIncidents().size());
            } catch (FileNotFoundException e) {
                incidentManager = new IncidentManager(teamManager);
                printWarning("incidents.csv not found - starting with no incidents");
            }

        } catch (RescueSystemException e) {
            //A loading exception means a CSV file has invalid data
            //The system stops so the bad file is not overwritten on the next save
            printError(e.getMessage());
            return false;
        } catch (IOException e) {
            printError("A data file could not be read: " + e.getMessage());
            return false;
        }

        //Create the objects that depend on the managers
        teamMatcher = new TeamMatcher(incidentManager, teamManager);
        concurrentProcessor = new ConcurrentProcessor(incidentManager, teamManager);
        return true;
    }

    //Role menu methods

    //This method will allow the user to pick their role
    private void roleMenu() {
        while (true) {
            printMenu("MAIN MENU - Who are you?",
                    "Rescue Coordinator",
                    "Rescue Team",
                    "Reporter");
            int choice = readMenuChoice(3, "Exit");

            switch (choice) {
                case 1 -> new RescueCoordinatorMenu(this, coordinatorManager, memberManager, equipmentManager,
                        teamManager, incidentManager, teamMatcher, concurrentProcessor).start();
                case 2 -> new RescueTeamMenu(this, teamManager, incidentManager).start();
                case 3 -> new ReporterMenu(this, incidentManager, concurrentProcessor).start();
                case 0 -> { return; }
            }
        }
    }

    //Input helper methods (every input is re-asked until it is valid)
    //The "OrExit" helpers return null when the user enters 0, so the task can be cancelled

    //The value the user enters to exit a task
    static final String EXIT = "0";

    //The formats used to check names, phone numbers and emails (the same as the managers and loaders)
    static final String NAME_FORMAT = "[a-zA-Z\\s]+";
    static final String PHONE_FORMAT = "^07[01245678]\\d{7}$";
    static final String EMAIL_FORMAT = "^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$";

    //Functional interface so menu actions can throw the system exceptions
    @FunctionalInterface
    interface Action {
        void run() throws RescueSystemException;
    }

    //Functional interface for a search method (e.g. searchMember) that throws a system exception
    @FunctionalInterface
    interface Finder<T> {
        T find(String id) throws RescueSystemException;
    }

    //This method will run one menu action and show any system exception as a friendly message
    void runAction(Action action) {
        try {
            action.run();
        } catch (RescueSystemException e) {
            printError(e.getMessage());
        }
        pause();
    }

    //This method will print the prompt and read one line of input from the user
    String readLine(String prompt) {
        System.out.print(colour(CYAN, "  » ") + prompt);
        if (!scanner.hasNextLine()) {
            //Input stream closed (e.g. Ctrl+D), exit safely
            printGoodbye();
            System.exit(0);
        }
        return scanner.nextLine().trim();
    }

    //This method will read a whole number within the given range
    int readInt(String prompt, int min, int max) {
        while (true) {
            String value = readLine(prompt);
            try {
                int number = Integer.parseInt(value);
                if (number >= min && number <= max) { return number; }
            } catch (NumberFormatException e) {
                //Falls through to the error message below
            }
            printError("Please enter a number from " + min + " to " + max + ".");
        }
    }

    //This method will print the 0 option inside the menu box, close the box and read the choice
    int readMenuChoice(int max, String zeroLabel) {
        String text = " " + colour(DIM, "0. " + zeroLabel);
        System.out.println(colour(BLUE, "  │") + padRight(text, BOX_WIDTH) + colour(BLUE, "│"));
        System.out.println(colour(BLUE, "  └" + "─".repeat(BOX_WIDTH) + "┘"));
        return readInt("Select an option: ", 0, max);
    }

    //This method will read any text that is not blank
    String readTextOrExit(String prompt, String errorMessage) {
        while (true) {
            String input = readLine(prompt);
            if (input.equals(EXIT)) { return null; }
            if (!input.isBlank()) { return input; }
            printError(errorMessage + " (or enter 0 to exit)");
        }
    }

    //This method will read text that must match the given format
    String readValidOrExit(String prompt, String format, String errorMessage) {
        while (true) {
            String input = readLine(prompt);
            if (input.equals(EXIT)) { return null; }
            if (input.matches(format)) { return input; }
            printError(errorMessage + " (or enter 0 to exit)");
        }
    }

    //This method will read a whole number within the given range
    Integer readIntOrExit(String prompt, int min, int max) {
        while (true) {
            String input = readLine(prompt);
            if (input.equals(EXIT)) { return null; }
            try {
                int number = Integer.parseInt(input);
                if (number >= min && number <= max) { return number; }
            } catch (NumberFormatException e) {
                //Falls through to the error message below
            }
            printError("Please enter a number from " + min + " to " + max + " (or 0 to exit).");
        }
    }

    //This method will only accept Y or N as the answer
    Boolean readYesNoOrExit(String prompt) {
        while (true) {
            String input = readLine(prompt).toUpperCase();
            if (input.equals(EXIT)) { return null; }
            if (input.equals("Y")) { return true; }
            if (input.equals("N")) { return false; }
            printError("Please enter Y or N (or 0 to exit).");
        }
    }

    //This method will show a numbered list and return the index of the selected option (starting from 0)
    Integer readOptionOrExit(String title, List<String> options) {
        printNumberedList(title, options);
        Integer number = readIntOrExit("Choice: ", 1, options.size());
        return number == null ? null : number - 1;
    }

    //This method will show the enum values as a numbered list and return the selected one
    <E extends Enum<E>> E readChoiceOrExit(String title, E[] values) {
        Integer index = readOptionOrExit(title, enumNames(values));
        return index == null ? null : values[index];
    }

    //This method will show a numbered list and allow the user to pick several options (e.g. 1,3)
    //Returns the selected indexes starting from 0
    List<Integer> readOptionsOrExit(String title, List<String> options, boolean allowNone) {
        printNumberedList(title, options);
        String hint = allowNone ? "Enter numbers separated by commas (press Enter for none): "
                                : "Enter numbers separated by commas (e.g. 1,3): ";

        while (true) {
            String input = readLine(hint);
            if (input.equals(EXIT)) { return null; }

            if (input.isBlank()) {
                if (allowNone) { return new ArrayList<>(); }
                printError("Select at least one option (or enter 0 to exit).");
                continue;
            }

            //Check each number that was entered and store the selected indexes
            Set<Integer> picked = new LinkedHashSet<>();
            boolean valid = true;
            for (String part : input.split(",")) {
                try {
                    int number = Integer.parseInt(part.trim());
                    if (number < 1 || number > options.size()) { valid = false; break; }
                    picked.add(number - 1);
                } catch (NumberFormatException e) {
                    valid = false;
                    break;
                }
            }

            if (valid) { return new ArrayList<>(picked); }
            printError("Please enter numbers from 1 to " + options.size() + ", separated by commas (or 0 to exit).");
        }
    }

    //This method will allow the user to pick several enum values by number
    <E extends Enum<E>> Set<E> readChoicesOrExit(String title, E[] values, boolean allowNone) {
        List<Integer> indexes = readOptionsOrExit(title, enumNames(values), allowNone);
        if (indexes == null) { return null; }

        Set<E> selected = EnumSet.noneOf(values[0].getDeclaringClass());
        for (int index : indexes) {
            selected.add(values[index]);
        }
        return selected;
    }

    //This method will ask for an ID until the search method finds it (null if the user entered 0)
    //The search method's own exception message is shown when the ID is not found
    <T> T readExistingOrExit(String prompt, Finder<T> finder) {
        while (true) {
            String id = readLine(prompt);
            if (id.equals(EXIT)) { return null; }
            try {
                return finder.find(id);
            } catch (RescueSystemException e) {
                printError(e.getMessage() + " (or enter 0 to exit)");
            }
        }
    }

    //This method will ask for a comma separated list of IDs until every one is found (null if the user entered 0)
    <T> List<T> readExistingListOrExit(String prompt, Finder<T> finder, boolean allowNone) {
        while (true) {
            String input = readLine(prompt);
            if (input.equals(EXIT)) { return null; }

            List<T> found = new ArrayList<>();
            if (input.isBlank()) {
                if (allowNone) { return found; }
                printError("Enter at least one ID (or enter 0 to exit).");
                continue;
            }

            boolean valid = true;
            for (String part : input.split(",")) {
                if (part.isBlank()) { continue; }
                try {
                    //Search for each ID that was entered
                    found.add(finder.find(part.trim()));
                } catch (RescueSystemException e) {
                    printError(e.getMessage() + " (or enter 0 to exit)");
                    valid = false;
                    break;
                }
            }
            if (valid) { return found; }
        }
    }

    //This method will pause the screen until the user presses Enter
    void pause() {
        System.out.println();
        System.out.print(colour(DIM, "  Press Enter to continue..."));
        if (scanner.hasNextLine()) { scanner.nextLine(); }
    }

    //This method will print the options as a numbered list
    private void printNumberedList(String title, List<String> options) {
        System.out.println();
        System.out.println("  " + colour(BOLD, title));
        for (int i = 0; i < options.size(); i++) {
            System.out.println("    " + colour(CYAN, (i + 1) + ".") + " " + options.get(i));
        }
    }

    //This method will convert the enum values into a list of names
    private <E extends Enum<E>> List<String> enumNames(E[] values) {
        List<String> names = new ArrayList<>();
        for (E value : values) {
            names.add(value.name());
        }
        return names;
    }

    //Display helper methods (banner, menus, boxed tables and messages)

    //This method will print the welcome banner of the system
    private void printBanner() {
        String line = "═".repeat(BOX_WIDTH);
        System.out.println();
        System.out.println(colour(GREEN, "  ╔" + line + "╗"));
        System.out.println(colour(GREEN, "  ║") + centre("", BOX_WIDTH) + colour(GREEN, "║"));
        System.out.println(colour(GREEN, "  ║") + colour(BOLD, centre("🐾   U R B A N   W I L D L I F E   R E S C U E   🐾", BOX_WIDTH)) + colour(GREEN, "║"));
        System.out.println(colour(GREEN, "  ║") + colour(DIM, centre("Rescue Coordination System", BOX_WIDTH)) + colour(GREEN, "║"));
        System.out.println(colour(GREEN, "  ║") + centre("", BOX_WIDTH) + colour(GREEN, "║"));
        System.out.println(colour(GREEN, "  ╚" + line + "╝"));
        System.out.println();
    }

    //This method will print the goodbye message when the system closes
    private void printGoodbye() {
        System.out.println();
        System.out.println(colour(GREEN, "  Thank you for using Urban Wildlife Rescue. Goodbye! 🐾"));
        System.out.println();
    }

    //This method will print a boxed menu with numbered options
    void printMenu(String title, String... options) {
        String line = "─".repeat(BOX_WIDTH);
        System.out.println();
        System.out.println(colour(BLUE, "  ┌" + line + "┐"));
        System.out.println(colour(BLUE, "  │") + colour(BOLD, padRight(" " + title, BOX_WIDTH)) + colour(BLUE, "│"));
        System.out.println(colour(BLUE, "  ├" + line + "┤"));
        for (int i = 0; i < options.length; i++) {
            String text = " " + colour(CYAN, (i + 1) + ".") + " " + options[i];
            System.out.println(colour(BLUE, "  │") + padRight(text, BOX_WIDTH) + colour(BLUE, "│"));
        }
        //The 0 option and the bottom border are printed by readMenuChoice
    }

    //This method will print the title of a section
    void printSectionTitle(String title) {
        System.out.println();
        System.out.println("  " + colour(BOLD, colour(BLUE, "■ " + title)));
        System.out.println("  " + colour(BLUE, "─".repeat(title.length() + 2)));
    }

    //This method will print a boxed table and show the number of rows
    void printTable(String title, String[] headers, List<String[]> rows) {
        printTable(title, headers, rows, true);
    }

    //This method will print a boxed table that sizes each column to its longest value
    void printTable(String title, String[] headers, List<String[]> rows, boolean showCount) {
        //Find the width of each column using its longest value
        int[] widths = new int[headers.length];
        for (int c = 0; c < headers.length; c++) {
            widths[c] = visibleLength(headers[c]);
            for (String[] row : rows) {
                widths[c] = Math.max(widths[c], visibleLength(row[c]));
            }
        }

        System.out.println();
        System.out.println("  " + colour(BOLD, title) + (showCount ? colour(DIM, "  (" + rows.size() + ")") : ""));
        System.out.println(colour(BLUE, "  " + tableLine("┌", "┬", "┐", widths)));

        //Print the header row
        StringBuilder head = new StringBuilder(colour(BLUE, "  │"));
        for (int c = 0; c < headers.length; c++) {
            head.append(" ").append(colour(BOLD, padRight(headers[c], widths[c]))).append(" ").append(colour(BLUE, "│"));
        }
        System.out.println(head);
        System.out.println(colour(BLUE, "  " + tableLine("├", "┼", "┤", widths)));

        //Print each row of the table
        for (String[] row : rows) {
            StringBuilder sb = new StringBuilder(colour(BLUE, "  │"));
            for (int c = 0; c < headers.length; c++) {
                sb.append(" ").append(padRight(row[c], widths[c])).append(" ").append(colour(BLUE, "│"));
            }
            System.out.println(sb);
        }
        System.out.println(colour(BLUE, "  " + tableLine("└", "┴", "┘", widths)));
    }

    //This method will print a boxed two column view for the details of one object
    void printDetails(String title, String[][] fields) {
        List<String[]> rows = new ArrayList<>();
        for (String[] field : fields) {
            rows.add(new String[] { colour(BOLD, field[0]), field[1] });
        }
        printTable(title, new String[] { "Field", "Value" }, rows, false);
    }

    //This method will print the given incidents as a table
    void printIncidentTable(String title, List<RescueIncident> list) {
        List<String[]> rows = new ArrayList<>();
        for (RescueIncident i : list) {
            rows.add(new String[] {
                    i.getIncidentID(),
                    i.getAnimal().name(),
                    i.getCondition().name(),
                    i.getLocation(),
                    String.valueOf(i.getNoOfAnimals()),
                    i.getImmediateDanger() ? colour(RED, "YES") : "NO",
                    colourPriority(i.getPriorityLevel()) + " (" + i.getPriorityScore() + ")",
                    colourStatus(i.getStatus()),
                    i.getRescueTeam() == null ? "-" : i.getRescueTeam() });
        }
        printTable(title, new String[] { "ID", "Animal", "Condition", "Location", "No.", "Danger", "Priority", "Status", "Team" }, rows);
    }

    //This method will print every detail of one incident
    void printIncidentDetails(RescueIncident i) {
        Reporter r = i.getReporter();
        printDetails("Incident " + i.getIncidentID(), new String[][] {
                { "Incident ID", i.getIncidentID() },
                { "Animal type", i.getAnimal().name() },
                { "Condition", i.getCondition().name() },
                { "Location", i.getLocation() },
                { "Location risk", i.getRisk().name() },
                { "Number of animals", String.valueOf(i.getNoOfAnimals()) },
                { "Immediate danger", i.getImmediateDanger() ? colour(RED, "YES") : "NO" },
                { "Required equipment", joinSorted(i.getRequiredEquipment()) },
                { "Required skills", joinSorted(i.getRequiredSkills()) },
                { "Priority", colourPriority(i.getPriorityLevel()) + " (score " + i.getPriorityScore() + ")" },
                { "Status", colourStatus(i.getStatus()) },
                { "Assigned team", i.getRescueTeam() == null ? "-" : i.getRescueTeam() },
                { "Reporter", r == null ? "-" : r.getName() + " (" + r.getRoleDescription() + ")" },
                { "Reporter phone", r == null ? "-" : r.getPhone() },
                { "Reporter email", r == null ? "-" : r.getEmail() } });
    }

    //This method will print the given teams as a table
    void printTeamTable(String title, List<RescueTeam> list) {
        List<String[]> rows = new ArrayList<>();
        for (RescueTeam t : list) {
            rows.add(new String[] {
                    t.getTeamID(),
                    String.valueOf(t.getMembers().size()),
                    joinSorted(t.getAnimalCategories()),
                    joinSorted(t.getSkills()),
                    String.valueOf(t.getEquipment().size()),
                    t.getActiveIncidentCount() + " / " + t.getMaxNoSimulIncidents(),
                    colourStatus(t.getStatus()) });
        }
        printTable(title, new String[] { "Team ID", "Members", "Animals", "Skills", "Equipment", "Workload", "Status" }, rows);
    }

    //This method will print the profile of a team along with its members and equipment
    void printTeamProfile(RescueTeam t) {
        printDetails("Team " + t.getTeamID(), new String[][] {
                { "Team ID", t.getTeamID() },
                { "Status", colourStatus(t.getStatus()) },
                { "Animal categories", joinSorted(t.getAnimalCategories()) },
                { "Rescue skills", joinSorted(t.getSkills()) },
                { "Workload", t.getActiveIncidentCount() + " / " + t.getMaxNoSimulIncidents() },
                { "Active incidents", t.getActiveIncidents().isEmpty() ? "-" : String.join(", ", t.getActiveIncidents()) } });

        //Sort and print the members of the team
        List<TeamMember> members = new ArrayList<>(t.getMembers());
        members.sort(Comparator.comparing(TeamMember::getStaffID));
        printMemberTable("Members of " + t.getTeamID(), members);

        //Sort and print the equipment of the team if it has any
        List<Equipment> equipment = new ArrayList<>(t.getEquipment());
        equipment.sort(Comparator.comparing(Equipment::getEquipmentId));
        if (equipment.isEmpty()) {
            printInfo("This team has no equipment.");
        } else {
            printEquipmentTable("Equipment of " + t.getTeamID(), equipment);
        }
    }

    //This method will print the given members as a table
    void printMemberTable(String title, List<TeamMember> list) {
        List<String[]> rows = new ArrayList<>();
        for (TeamMember m : list) {
            rows.add(new String[] { m.getStaffID(), m.getName(), m.getRole(), m.getPhone(), m.getEmail() });
        }
        printTable(title, new String[] { "Staff ID", "Name", "Role", "Phone", "Email" }, rows);
    }

    //This method will print the given equipment as a table
    void printEquipmentTable(String title, List<Equipment> list) {
        List<String[]> rows = new ArrayList<>();
        for (Equipment e : list) {
            rows.add(new String[] { e.getEquipmentId(), e.getName(), e.getModel(), e.getType().name() });
        }
        printTable(title, new String[] { "ID", "Name", "Model", "Type" }, rows);
    }

    //Helper methods which are used to print success, warning and info messages
    void printSuccess(String message) { System.out.println("  " + colour(GREEN, "✔ " + message)); }
    void printWarning(String message) { System.out.println("  " + colour(YELLOW, "⚠ " + message)); }
    void printInfo(String message)    { System.out.println("  " + colour(CYAN, "ℹ ") + message); }

    //This method will print an error message
    //Some exceptions hold several errors on separate lines, so each line is shown
    void printError(String message) {
        String[] lines = (message == null ? "Something went wrong" : message).split("\n");
        System.out.println("  " + colour(RED, "✘ " + lines[0]));
        for (int i = 1; i < lines.length; i++) {
            System.out.println("    " + colour(RED, "• " + lines[i]));
        }
    }

    //Small utility methods

    //This method will sort the incidents from the highest priority score to the lowest, then by ID
    List<RescueIncident> sortByPriority(List<RescueIncident> list) {
        List<RescueIncident> sorted = new ArrayList<>(list);
        sorted.sort(Comparator.comparingInt(RescueIncident::getPriorityScore).reversed()
                .thenComparing(RescueIncident::getIncidentID));
        return sorted;
    }

    //This method will join the values into one sorted, comma separated string
    String joinSorted(Set<?> values) {
        if (values == null || values.isEmpty()) { return "-"; }
        List<String> list = new ArrayList<>();
        for (Object value : values) {
            list.add(value.toString());
        }
        list.sort(null);
        return String.join(", ", list);
    }

    //This method will return the animal types as one line to show in the prompt
    String animalTypeList(AnimalType[] values) {
        List<String> names = new ArrayList<>();
        for (AnimalType value : values) {
            names.add(value.name());
        }
        return colour(DIM, "(" + String.join(" / ", names) + ")");
    }

    //This method will colour the priority level according to how urgent it is
    String colourPriority(PriorityLevel level) {
        if (level == null) { return "-"; }
        return switch (level) {
            case CRITICAL -> colour(RED + BOLD, level.name());
            case HIGH -> colour(YELLOW, level.name());
            case MEDIUM -> colour(CYAN, level.name());
            case LOW -> colour(GREEN, level.name());
        };
    }

    //This method will colour the status of an incident
    String colourStatus(IncidentStatus status) {
        if (status == null) { return "-"; }
        return switch (status) {
            case PENDING_ASSIGNMENT -> colour(YELLOW, "PENDING");
            case ASSIGNED -> colour(CYAN, "ASSIGNED");
            case COMPLETED -> colour(GREEN, "COMPLETED");
            case CANCELED -> colour(DIM, "CANCELED");
        };
    }

    //This method will colour the status of a team
    String colourStatus(TeamStatus status) {
        if (status == null) { return "-"; }
        return switch (status) {
            case AVAILABLE -> colour(GREEN, "AVAILABLE");
            case ASSIGNED -> colour(CYAN, "ASSIGNED");
            case UNAVAILABLE -> colour(RED, "UNAVAILABLE");
        };
    }

    //This method will add the colour code to the text if colours are turned on
    String colour(String code, String text) {
        return USE_COLOUR ? code + text + RESET : text;
    }

    //This method will build one border line of a table
    private String tableLine(String left, String middle, String right, int[] widths) {
        StringBuilder sb = new StringBuilder(left);
        for (int c = 0; c < widths.length; c++) {
            sb.append("─".repeat(widths[c] + 2));
            sb.append(c == widths.length - 1 ? right : middle);
        }
        return sb.toString();
    }

    //This method will return the length of the text without the colour codes, so the tables line up
    private int visibleLength(String text) {
        return text == null ? 0 : text.replaceAll("\u001B\\[[;\\d]*m", "").length();
    }

    //This method will add spaces to the right of the text to fill the given width
    private String padRight(String text, int width) {
        if (text == null) { text = ""; }
        return text + " ".repeat(Math.max(0, width - visibleLength(text)));
    }

    //This method will centre the text within the given width
    private String centre(String text, int width) {
        int space = Math.max(0, width - visibleLength(text));
        int left = space / 2;
        return " ".repeat(left) + text + " ".repeat(space - left);
    }
}