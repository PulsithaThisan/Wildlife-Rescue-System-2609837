package wildliferescue.ui;

//Importing the relevant java libraries
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import wildliferescue.concurrency.ConcurrentProcessor;
import wildliferescue.concurrency.PriorityResult;
import wildliferescue.exception.CoordinatorNotFoundException;
import wildliferescue.exception.EquipmentNotFoundException;
import wildliferescue.exception.MemberNotFoundException;
import wildliferescue.exception.RescueSystemException;
import wildliferescue.exception.TeamNotFoundException;
import wildliferescue.model.Equipment;
import wildliferescue.model.RescueCoordinator;
import wildliferescue.model.RescueIncident;
import wildliferescue.model.RescueTeam;
import wildliferescue.model.TeamMember;
import wildliferescue.model.enums.AnimalType;
import wildliferescue.model.enums.EquipmentType;
import wildliferescue.model.enums.IncidentStatus;
import wildliferescue.service.CoordinatorManager;
import wildliferescue.service.EquipmentManager;
import wildliferescue.service.GenerateIncidentReport;
import wildliferescue.service.IncidentManager;
import wildliferescue.service.MemberManager;
import wildliferescue.service.TeamManager;
import wildliferescue.service.TeamMatcher;

//This class holds all the functions a rescue coordinator is able to do
//If the user enters 0 the current task is cancelled and the user is sent back to the menu
public class RescueCoordinatorMenu {

    //Formats used to validate names, phone numbers and emails (same as the managers)
    private static final String NAME_FORMAT = "[a-zA-Z\\s]+";
    private static final String PHONE_FORMAT = "^07[01245678]\\d{7}$";
    private static final String EMAIL_FORMAT = "^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$";

    //Initializing the variables
    private final CoordinatorManager coordinatorManager;
    private final MemberManager memberManager;
    private final EquipmentManager equipmentManager;
    private final TeamManager teamManager;
    private final IncidentManager incidentManager;
    private final TeamMatcher teamMatcher;
    private final ConcurrentProcessor concurrentProcessor;

    //Stores the coordinator that is currently logged in
    private RescueCoordinator loggedInCoordinator;

    //Constructor for the rescue coordinator menu
    public RescueCoordinatorMenu(CoordinatorManager coordinatorManager, MemberManager memberManager,
            EquipmentManager equipmentManager, TeamManager teamManager, IncidentManager incidentManager,
            TeamMatcher teamMatcher, ConcurrentProcessor concurrentProcessor) {
        this.coordinatorManager = coordinatorManager;
        this.memberManager = memberManager;
        this.equipmentManager = equipmentManager;
        this.teamManager = teamManager;
        this.incidentManager = incidentManager;
        this.teamMatcher = teamMatcher;
        this.concurrentProcessor = concurrentProcessor;
    }

    //This method will allow a coordinator to log in using the staff ID
    public void start() {
        System.out.println("\n----- Coordinator login -----");
        loggedInCoordinator = readCoordinator("Enter your coordinator ID (Eg - SC-0001) or 0 to go back: ");
        if (loggedInCoordinator == null) { return; }

        System.out.println("Welcome, " + loggedInCoordinator.getName() + "!");

        while (true) {
            System.out.println("\n------------------ RESCUE COORDINATOR (" + loggedInCoordinator.getStaffID() + ") ------------------");
            System.out.println("1. Manage coordinators");
            System.out.println("2. Manage equipment");
            System.out.println("3. Manage members");
            System.out.println("4. Manage teams");
            System.out.println("5. Manage incidents");
            System.out.println("6. Generate incident report");
            System.out.println("7. Concurrent processing");
            System.out.println("0. Logout");
            int choice = ConsoleUI.readNumber("\nSelect an option: ", 1, 7);

            switch (choice) {
                case 1 -> coordinatorMenu();
                case 2 -> equipmentMenu();
                case 3 -> memberMenu();
                case 4 -> teamMenu();
                case 5 -> incidentMenu();
                case 6 -> {
                    generateReport();
                    ConsoleUI.pause();
                }
                case 7 -> concurrencyMenu();
                case 0 -> {
                    System.out.println("Logged out.");
                    return;
                }
            }
        }
    }

    // ---------------------------------------------------------------------------------
    // Manage coordinators
    // ---------------------------------------------------------------------------------

    //This method will display the menu to manage coordinators
    private void coordinatorMenu() {
        while (true) {
            System.out.println("\n----- MANAGE COORDINATORS -----");
            System.out.println("1. Add a coordinator");
            System.out.println("2. View all coordinators");
            System.out.println("3. Search a coordinator");
            System.out.println("4. Edit a coordinator");
            System.out.println("5. Remove a coordinator");
            System.out.println("0. Back");
            int choice = ConsoleUI.readNumber("\nSelect an option: ", 1, 5);
            if (choice == 0) { return; }

            try {
                switch (choice) {
                    case 1 -> addCoordinator();
                    case 2 -> viewAllCoordinators();
                    case 3 -> searchCoordinator();
                    case 4 -> editCoordinator();
                    case 5 -> removeCoordinator();
                }
            } catch (RescueSystemException e) {
                System.out.println("Error: " + e.getMessage());
            }
            ConsoleUI.pause();
        }
    }

    //This method will allow the coordinator to add a new coordinator
    private void addCoordinator() throws RescueSystemException {
        System.out.println("\n----- Add a coordinator (enter 0 at any time to exit) -----");

        String name = ConsoleUI.readText("Name: ", NAME_FORMAT, "Name must contain only letters.");
        if (name == null) { return; }
        String phone = ConsoleUI.readText("Phone (07XXXXXXXX): ", PHONE_FORMAT, "Enter a valid phone number (Eg - 0771234567).");
        if (phone == null) { return; }
        String email = ConsoleUI.readText("Email: ", EMAIL_FORMAT, "Enter a valid email (Eg - name@example.com).");
        if (email == null) { return; }

        RescueCoordinator coordinator = coordinatorManager.addCoordinator(name, phone, email);
        System.out.println("Coordinator added with the ID " + coordinator.getStaffID());
    }

    //This method will display all the coordinators sorted by ID
    private void viewAllCoordinators() {
        System.out.println();
        if (coordinatorManager.getAllCoordinators().isEmpty()) {
            System.out.println("No coordinators have been registered.");
            return;
        }

        System.out.printf("%-9s %-22s %-11s %-25s%n", "Staff ID", "Name", "Phone", "Email");
        System.out.println("-".repeat(70));
        Map<String, RescueCoordinator> sorted = new TreeMap<>(coordinatorManager.getAllCoordinators());
        for (RescueCoordinator c : sorted.values()) {
            System.out.printf("%-9s %-22s %-11s %-25s%n", c.getStaffID(), c.getName(), c.getPhone(), c.getEmail());
        }
    }

    //This method will allow the coordinator to search for a coordinator
    private void searchCoordinator() {
        RescueCoordinator c = readCoordinator("\nEnter the coordinator ID (or 0 to go back): ");
        if (c == null) { return; }
        System.out.println("\nStaff ID : " + c.getStaffID());
        System.out.println("Name     : " + c.getName());
        System.out.println("Phone    : " + c.getPhone());
        System.out.println("Email    : " + c.getEmail());
    }

    //This method will allow the coordinator to edit a coordinator
    private void editCoordinator() throws RescueSystemException {
        viewAllCoordinators();
        RescueCoordinator c = readCoordinator("\nWhich coordinator do you want to edit? Enter the ID (or 0 to go back): ");
        if (c == null) { return; }

        System.out.println("What do you want to edit?");
        System.out.println("1 - Name");
        System.out.println("2 - Phone");
        System.out.println("3 - Email");
        int attribute = ConsoleUI.readNumber("Choice: ", 1, 3);
        if (attribute == 0) { return; }

        String value = readNewValue(attribute);
        if (value == null) { return; }

        coordinatorManager.editCoordinator(c.getStaffID(), value, attribute);
        System.out.println("Coordinator " + c.getStaffID() + " updated.");
    }

    //This method will allow the coordinator to remove a coordinator
    private void removeCoordinator() throws RescueSystemException {
        viewAllCoordinators();
        RescueCoordinator c = readCoordinator("\nWhich coordinator do you want to remove? Enter the ID (or 0 to go back): ");
        if (c == null) { return; }

        //Skip the confirmation for the logged in coordinator since the manager will not allow it
        if (!c.getStaffID().equals(loggedInCoordinator.getStaffID()) && !confirmDelete()) { return; }

        coordinatorManager.removeCoordinator(c.getStaffID(), loggedInCoordinator.getStaffID());
        System.out.println("Coordinator " + c.getStaffID() + " removed.");
    }

    // ---------------------------------------------------------------------------------
    // Manage equipment
    // ---------------------------------------------------------------------------------

    //This method will display the menu to manage equipment
    private void equipmentMenu() {
        while (true) {
            System.out.println("\n----- MANAGE EQUIPMENT -----");
            System.out.println("1. Add equipment");
            System.out.println("2. View all equipment");
            System.out.println("3. Search equipment");
            System.out.println("4. Remove equipment");
            System.out.println("0. Back");
            int choice = ConsoleUI.readNumber("\nSelect an option: ", 1, 4);
            if (choice == 0) { return; }

            try {
                switch (choice) {
                    case 1 -> addEquipment();
                    case 2 -> viewAllEquipment();
                    case 3 -> searchEquipment();
                    case 4 -> removeEquipment();
                }
            } catch (RescueSystemException e) {
                System.out.println("Error: " + e.getMessage());
            }
            ConsoleUI.pause();
        }
    }

    //This method will allow the coordinator to add new equipment
    private void addEquipment() throws RescueSystemException {
        System.out.println("\n----- Add equipment (enter 0 at any time to exit) -----");

        String name = ConsoleUI.readText("Equipment name: ", null, "Name is required.");
        if (name == null) { return; }
        String model = ConsoleUI.readText("Model: ", null, "Model is required.");
        if (model == null) { return; }

        EquipmentType[] types = EquipmentType.values();
        System.out.println("Equipment type:");
        for (int i = 0; i < types.length; i++) {
            System.out.println("  " + (i + 1) + ". " + types[i]);
        }
        int type = ConsoleUI.readNumber("Choice: ", 1, types.length);
        if (type == 0) { return; }

        Equipment equipment = equipmentManager.addEquipment(name, model, types[type - 1]);
        System.out.println("Equipment added with the ID " + equipment.getEquipmentId());
    }

    //This method will display all the equipment sorted by ID
    private void viewAllEquipment() {
        System.out.println();
        if (equipmentManager.getAllEquipment().isEmpty()) {
            System.out.println("No equipment has been registered.");
            return;
        }
        Map<String, Equipment> sorted = new TreeMap<>(equipmentManager.getAllEquipment());
        ConsoleUI.printEquipmentTable(new ArrayList<>(sorted.values()));
    }

    //This method will allow the coordinator to search for an equipment
    private void searchEquipment() {
        Equipment e = readEquipment("\nEnter the equipment ID (or 0 to go back): ");
        if (e == null) { return; }
        System.out.println("\nEquipment ID : " + e.getEquipmentId());
        System.out.println("Name         : " + e.getName());
        System.out.println("Model        : " + e.getModel());
        System.out.println("Type         : " + e.getType());
    }

    //This method will allow the coordinator to remove an equipment
    private void removeEquipment() throws RescueSystemException {
        viewAllEquipment();
        Equipment e = readEquipment("\nWhich equipment do you want to remove? Enter the ID (or 0 to go back): ");
        if (e == null || !confirmDelete()) { return; }

        //Remove the equipment from the system and from its team
        equipmentManager.removeEquipment(e.getEquipmentId(), teamManager);
        System.out.println("Equipment " + e.getEquipmentId() + " removed.");
    }

    // ---------------------------------------------------------------------------------
    // Manage members
    // ---------------------------------------------------------------------------------

    //This method will display the menu to manage members
    private void memberMenu() {
        while (true) {
            System.out.println("\n----- MANAGE MEMBERS -----");
            System.out.println("1. Add a member");
            System.out.println("2. View all members");
            System.out.println("3. Search a member");
            System.out.println("4. Edit a member");
            System.out.println("5. Remove a member");
            System.out.println("0. Back");
            int choice = ConsoleUI.readNumber("\nSelect an option: ", 1, 5);
            if (choice == 0) { return; }

            try {
                switch (choice) {
                    case 1 -> addMember();
                    case 2 -> viewAllMembers();
                    case 3 -> searchMember();
                    case 4 -> editMember();
                    case 5 -> removeMember();
                }
            } catch (RescueSystemException e) {
                System.out.println("Error: " + e.getMessage());
            }
            ConsoleUI.pause();
        }
    }

    //This method will allow the coordinator to add a new member
    private void addMember() throws RescueSystemException {
        System.out.println("\n----- Add a member (enter 0 at any time to exit) -----");

        String name = ConsoleUI.readText("Name: ", NAME_FORMAT, "Name must contain only letters.");
        if (name == null) { return; }
        String phone = ConsoleUI.readText("Phone (07XXXXXXXX): ", PHONE_FORMAT, "Enter a valid phone number (Eg - 0771234567).");
        if (phone == null) { return; }
        String email = ConsoleUI.readText("Email: ", EMAIL_FORMAT, "Enter a valid email (Eg - name@example.com).");
        if (email == null) { return; }
        String role = ConsoleUI.readText("Role (Eg - Climber): ", NAME_FORMAT, "Role must contain only letters.");
        if (role == null) { return; }

        TeamMember member = memberManager.addMember(name, phone, email, role);
        System.out.println("Member added with the ID " + member.getStaffID());
    }

    //This method will display all the members sorted by ID
    private void viewAllMembers() {
        System.out.println();
        if (memberManager.getAllMembers().isEmpty()) {
            System.out.println("No members have been registered.");
            return;
        }
        Map<String, TeamMember> sorted = new TreeMap<>(memberManager.getAllMembers());
        ConsoleUI.printMemberTable(new ArrayList<>(sorted.values()));
    }

    //This method will allow the coordinator to search for a member
    private void searchMember() {
        TeamMember m = readMember("\nEnter the member ID (or 0 to go back): ");
        if (m == null) { return; }
        System.out.println("\nStaff ID : " + m.getStaffID());
        System.out.println("Name     : " + m.getName());
        System.out.println("Phone    : " + m.getPhone());
        System.out.println("Email    : " + m.getEmail());
        System.out.println("Role     : " + m.getRole());
    }

    //This method will allow the coordinator to edit a member
    private void editMember() throws RescueSystemException {
        viewAllMembers();
        TeamMember m = readMember("\nWhich member do you want to edit? Enter the ID (or 0 to go back): ");
        if (m == null) { return; }

        System.out.println("What do you want to edit?");
        System.out.println("1 - Name");
        System.out.println("2 - Phone");
        System.out.println("3 - Email");
        System.out.println("4 - Role");
        int attribute = ConsoleUI.readNumber("Choice: ", 1, 4);
        if (attribute == 0) { return; }

        String value = readNewValue(attribute);
        if (value == null) { return; }

        memberManager.editMember(m.getStaffID(), value, attribute);
        System.out.println("Member " + m.getStaffID() + " updated.");
    }

    //This method will allow the coordinator to remove a member
    private void removeMember() throws RescueSystemException {
        viewAllMembers();
        TeamMember m = readMember("\nWhich member do you want to remove? Enter the ID (or 0 to go back): ");
        if (m == null || !confirmDelete()) { return; }

        //Remove the member from the system and from their team
        memberManager.removeMember(m.getStaffID(), teamManager);
        System.out.println("Member " + m.getStaffID() + " removed.");
    }

    // ---------------------------------------------------------------------------------
    // Manage teams
    // ---------------------------------------------------------------------------------

    //This method will display the menu to manage teams
    private void teamMenu() {
        while (true) {
            System.out.println("\n----- MANAGE TEAMS -----");
            System.out.println("1. Register a team");
            System.out.println("2. View all teams");
            System.out.println("3. View available teams");
            System.out.println("4. Search a team");
            System.out.println("5. Edit a team");
            System.out.println("6. Remove a team");
            System.out.println("0. Back");
            int choice = ConsoleUI.readNumber("\nSelect an option: ", 1, 6);
            if (choice == 0) { return; }

            try {
                switch (choice) {
                    case 1 -> registerTeam();
                    case 2 -> viewAllTeams();
                    case 3 -> viewAvailableTeams();
                    case 4 -> searchTeam();
                    case 5 -> editTeam();
                    case 6 -> removeTeam();
                }
            } catch (RescueSystemException e) {
                System.out.println("Error: " + e.getMessage());
            }
            ConsoleUI.pause();
        }
    }

    //This method will allow the coordinator to register a new team
    private void registerTeam() throws RescueSystemException {
        System.out.println("\n----- Register a team (enter 0 at any time to exit) -----");

        //Obtain the members of the team
        viewAllMembers();
        List<TeamMember> members = new ArrayList<>();
        while (members.isEmpty()) {
            String input = ConsoleUI.readLine("\nEnter the member IDs separated by commas (Eg - SM-0001, SM-0002): ");
            if (input.equals("0")) { return; }
            try {
                for (String id : input.split(",")) {
                    members.add(memberManager.searchMember(id));
                }
            } catch (MemberNotFoundException e) {
                System.out.println(e.getMessage());
                members.clear();
            }
        }

        //Obtain the animal types the team can handle
        AnimalType[] animalTypes = AnimalType.values();
        System.out.println("Animal types:");
        for (int i = 0; i < animalTypes.length; i++) {
            System.out.println("  " + (i + 1) + ". " + animalTypes[i]);
        }
        List<Integer> pickedTypes = ConsoleUI.readNumberList("Enter numbers separated by commas: ", animalTypes.length, false);
        if (pickedTypes == null) { return; }
        Set<AnimalType> categories = new HashSet<>();
        for (int number : pickedTypes) {
            categories.add(animalTypes[number - 1]);
        }

        //Obtain the skills of the team using the skills in the equipment type enum
        List<String> allSkills = EquipmentType.getAllSkills();
        System.out.println("Rescue skills:");
        for (int i = 0; i < allSkills.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + allSkills.get(i));
        }
        List<Integer> pickedSkills = ConsoleUI.readNumberList("Enter numbers separated by commas: ", allSkills.size(), false);
        if (pickedSkills == null) { return; }
        Set<String> skills = new HashSet<>();
        for (int number : pickedSkills) {
            skills.add(allSkills.get(number - 1));
        }

        //Obtain the equipment of the team (can be left empty)
        viewAllEquipment();
        Set<Equipment> equipment = new HashSet<>();
        while (true) {
            String input = ConsoleUI.readLine("\nEnter the equipment IDs separated by commas (press Enter for none): ");
            if (input.equals("0")) { return; }
            if (input.isBlank()) { break; }
            try {
                for (String id : input.split(",")) {
                    equipment.add(equipmentManager.searchEquipment(id));
                }
                break;
            } catch (EquipmentNotFoundException e) {
                System.out.println(e.getMessage());
                equipment.clear();
            }
        }

        //Obtain the maximum number of simultaneous incidents
        int max = ConsoleUI.readNumber("Maximum number of simultaneous incidents: ", 1, 100);
        if (max == 0) { return; }

        RescueTeam team = teamManager.registerTeam(members, categories, skills, equipment, max);
        System.out.println("Registration successful. Team ID: " + team.getTeamID());
    }

    //This method will display all the teams sorted by ID
    private void viewAllTeams() {
        System.out.println();
        if (teamManager.getAllTeams().isEmpty()) {
            System.out.println("No teams have been registered.");
            return;
        }
        Map<String, RescueTeam> sorted = new TreeMap<>();
        for (RescueTeam t : teamManager.getAllTeams()) {
            sorted.put(t.getTeamID(), t);
        }
        ConsoleUI.printTeamTable(new ArrayList<>(sorted.values()));
    }

    //This method will display all the available teams
    private void viewAvailableTeams() {
        System.out.println();
        if (teamManager.getAllTeams().isEmpty()) {
            System.out.println("No teams have been registered.");
        } else if (teamManager.getAvailableTeams().isEmpty()) {
            System.out.println("No teams are available.");
        } else {
            ConsoleUI.printTeamTable(teamManager.getAvailableTeams());
        }
    }

    //This method will allow the coordinator to search for a team
    private void searchTeam() {
        RescueTeam team = readTeam("\nEnter the team ID (or 0 to go back): ");
        if (team != null) {
            ConsoleUI.printTeamProfile(team);
        }
    }

    //This method will allow the coordinator to edit a team
    private void editTeam() {
        viewAllTeams();
        RescueTeam team = readTeam("\nWhich team do you want to edit? Enter the ID (or 0 to go back): ");
        if (team == null) { return; }

        while (true) {
            ConsoleUI.printTeamProfile(team);
            System.out.println("\n----- EDIT TEAM " + team.getTeamID() + " -----");
            System.out.println("1. Add a member");
            System.out.println("2. Remove a member");
            System.out.println("3. Add a skill");
            System.out.println("4. Remove a skill");
            System.out.println("5. Add an animal type");
            System.out.println("6. Remove an animal type");
            System.out.println("7. Add equipment");
            System.out.println("8. Remove equipment");
            System.out.println("9. Change maximum simultaneous incidents");
            System.out.println("10. Set available or unavailable");
            System.out.println("0. Back");
            int choice = ConsoleUI.readNumber("\nSelect an option: ", 1, 10);
            if (choice == 0) { return; }

            try {
                switch (choice) {
                    case 1 -> {
                        viewAllMembers();
                        TeamMember member = readMember("Member ID to add (or 0 to go back): ");
                        if (member == null) { continue; }
                        team.addMember(member);
                    }
                    case 2 -> {
                        TeamMember member = readMember("Member ID to remove (or 0 to go back): ");
                        if (member == null) { continue; }
                        team.removeMember(member);
                    }
                    case 3 -> {
                        List<String> allSkills = EquipmentType.getAllSkills();
                        for (int i = 0; i < allSkills.size(); i++) {
                            System.out.println("  " + (i + 1) + ". " + allSkills.get(i));
                        }
                        int skill = ConsoleUI.readNumber("Skill to add: ", 1, allSkills.size());
                        if (skill == 0) { continue; }
                        team.addSkill(allSkills.get(skill - 1));
                    }
                    case 4 -> {
                        String skill = ConsoleUI.readLine("Skill to remove (or 0 to go back): ");
                        if (skill.equals("0")) { continue; }
                        team.removeSkill(skill);
                    }
                    case 5, 6 -> {
                        AnimalType[] animalTypes = AnimalType.values();
                        for (int i = 0; i < animalTypes.length; i++) {
                            System.out.println("  " + (i + 1) + ". " + animalTypes[i]);
                        }
                        int type = ConsoleUI.readNumber("Animal type: ", 1, animalTypes.length);
                        if (type == 0) { continue; }
                        if (choice == 5) {
                            team.addAnimalCategory(animalTypes[type - 1]);
                        } else {
                            team.removeAnimalCategory(animalTypes[type - 1]);
                        }
                    }
                    case 7 -> {
                        viewAllEquipment();
                        Equipment equipment = readEquipment("Equipment ID to add (or 0 to go back): ");
                        if (equipment == null) { continue; }
                        team.addEquipment(equipment);
                    }
                    case 8 -> {
                        Equipment equipment = readEquipment("Equipment ID to remove (or 0 to go back): ");
                        if (equipment == null) { continue; }
                        team.removeEquipment(equipment);
                    }
                    case 9 -> {
                        int max = ConsoleUI.readNumber("New maximum simultaneous incidents: ", 1, 100);
                        if (max == 0) { continue; }
                        team.setMaxSimulIncidents(max);
                    }
                    case 10 -> {
                        System.out.println("1. Available");
                        System.out.println("2. Unavailable");
                        int status = ConsoleUI.readNumber("Choice: ", 1, 2);
                        if (status == 0) { continue; }
                        if (status == 1) {
                            team.markAvailable();
                        } else {
                            List<String> active = team.markUnavailable();
                            if (!active.isEmpty()) {
                                System.out.println("Note: the team is still handling " + active + " but will not get new incidents.");
                            }
                        }
                    }
                }

                //Save the edited team to the CSV file
                teamManager.saveAll();
                System.out.println("Team " + team.getTeamID() + " updated.");
            } catch (RescueSystemException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    //This method will allow the coordinator to remove a team
    private void removeTeam() throws RescueSystemException {
        viewAllTeams();
        RescueTeam team = readTeam("\nWhich team do you want to remove? Enter the ID (or 0 to go back): ");
        if (team == null || !confirmDelete()) { return; }

        //A team with active incidents can not be removed
        teamManager.removeTeam(team.getTeamID());
        System.out.println("Team " + team.getTeamID() + " removed.");
    }

    // ---------------------------------------------------------------------------------
    // Manage incidents
    // ---------------------------------------------------------------------------------

    //This method will display the menu to manage incidents
    private void incidentMenu() {
        while (true) {
            System.out.println("\n----- MANAGE INCIDENTS -----");
            System.out.println("1. View all incidents");
            System.out.println("2. View pending incidents");
            System.out.println("3. Search an incident");
            System.out.println("4. Assign a team to an incident");
            System.out.println("5. Cancel an incident");
            System.out.println("0. Back");
            int choice = ConsoleUI.readNumber("\nSelect an option: ", 1, 5);
            if (choice == 0) { return; }

            try {
                switch (choice) {
                    case 1 -> viewAllIncidents();
                    case 2 -> viewPendingIncidents();
                    case 3 -> searchIncident();
                    case 4 -> assignTeam();
                    case 5 -> cancelIncident();
                }
            } catch (RescueSystemException e) {
                System.out.println("Error: " + e.getMessage());
            }
            ConsoleUI.pause();
        }
    }

    //This method will display all the incidents according to priority
    private void viewAllIncidents() {
        System.out.println();
        List<RescueIncident> incidents = new ArrayList<>(incidentManager.getAllIncidents());
        if (incidents.isEmpty()) {
            System.out.println("No incidents recorded.");
            return;
        }
        ConsoleUI.sortByPriority(incidents);
        ConsoleUI.printIncidentTable(incidents);
    }

    //This method will display all the pending incidents (already sorted by the incident manager)
    private void viewPendingIncidents() {
        System.out.println();
        List<RescueIncident> pending = incidentManager.getAllPendingIncidents();
        if (pending.isEmpty()) {
            System.out.println("There are no incidents pending assignment.");
            return;
        }
        ConsoleUI.printIncidentTable(pending);
    }

    //This method will allow the coordinator to search for an incident
    private void searchIncident() {
        while (true) {
            String id = ConsoleUI.readLine("\nEnter the incident ID (or 0 to go back): ");
            if (id.equals("0")) { return; }
            try {
                ConsoleUI.printIncidentDetails(incidentManager.searchIncident(id));
                return;
            } catch (RescueSystemException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    //This method will allow the coordinator to assign a suitable team to a pending incident
    private void assignTeam() throws RescueSystemException {
        System.out.println();
        List<RescueIncident> pending = incidentManager.getAllPendingIncidents();
        if (pending.isEmpty()) {
            System.out.println("There are no incidents pending assignment.");
            return;
        }
        ConsoleUI.printIncidentTable(pending);

        //Obtain the pending incident that is being assigned
        RescueIncident incident = null;
        while (incident == null) {
            String id = ConsoleUI.readLine("\nEnter the incident ID to assign (or 0 to go back): ").toUpperCase();
            if (id.equals("0")) { return; }
            for (RescueIncident i : pending) {
                if (i.getIncidentID().equals(id)) {
                    incident = i;
                }
            }
            if (incident == null) {
                System.out.println("Incident is not in the pending list. Re-enter the incident ID or enter 0 to go back.");
            }
        }

        //Find all the suitable teams sorted from the most to the least suitable
        List<RescueTeam> suitable = teamMatcher.matchTeams(incident.getIncidentID());
        if (suitable.isEmpty()) {
            System.out.println("No suitable teams are found. The incident remains in Pending Assignment.");
            return;
        }
        System.out.println("\nSuitable teams (most suitable first):");
        ConsoleUI.printTeamTable(suitable);

        //Obtain the team that is being assigned
        RescueTeam team = null;
        while (team == null) {
            String id = ConsoleUI.readLine("\nEnter the team ID to assign (or 0 to go back): ").toUpperCase();
            if (id.equals("0")) { return; }
            for (RescueTeam t : suitable) {
                if (t.getTeamID().equals(id)) {
                    team = t;
                }
            }
            if (team == null) {
                System.out.println("Team is not in the suitable teams list. Re-enter the team ID or enter 0 to go back.");
            }
        }

        incidentManager.assignIncident(suitable, team.getTeamID(), incident.getIncidentID());
        System.out.println("Team assigned successfully.");
    }

    //This method will allow the coordinator to cancel a pending or assigned incident
    private void cancelIncident() throws RescueSystemException {
        System.out.println();
        //Only pending and assigned incidents can be cancelled
        List<RescueIncident> open = new ArrayList<>();
        for (RescueIncident i : incidentManager.getAllIncidents()) {
            if (i.getStatus() == IncidentStatus.PENDING_ASSIGNMENT || i.getStatus() == IncidentStatus.ASSIGNED) {
                open.add(i);
            }
        }
        if (open.isEmpty()) {
            System.out.println("There are no incidents that can be cancelled.");
            return;
        }
        ConsoleUI.sortByPriority(open);
        ConsoleUI.printIncidentTable(open);

        //Obtain the incident that is being cancelled
        RescueIncident incident = null;
        while (incident == null) {
            String id = ConsoleUI.readLine("\nEnter the incident ID to cancel (or 0 to go back): ").toUpperCase();
            if (id.equals("0")) { return; }
            for (RescueIncident i : open) {
                if (i.getIncidentID().equals(id)) {
                    incident = i;
                }
            }
            if (incident == null) {
                System.out.println("Incident is not in the list above. Re-enter the incident ID or enter 0 to go back.");
            }
        }

        String sure = ConsoleUI.readYesNo("Are you sure you want to cancel it? (Y/N): ");
        if (!sure.equals("Y")) {
            System.out.println("Nothing was changed.");
            return;
        }

        //Cancel the incident and remove it from the team if it was assigned
        incidentManager.cancelIncident(incident.getIncidentID());
        System.out.println("Incident " + incident.getIncidentID() + " cancelled.");
    }

    // ---------------------------------------------------------------------------------
    // Report and concurrency
    // ---------------------------------------------------------------------------------

    //This method will generate a report of all the incidents and save it in the reports folder
    private void generateReport() {
        System.out.println();
        if (incidentManager.getAllIncidents().isEmpty()) {
            System.out.println("No incidents have been recorded.");
            return;
        }

        try {
            new GenerateIncidentReport(incidentManager).generateReport();
            System.out.println("Report saved in the reports folder.");
        } catch (RescueSystemException | IOException e) {
            System.out.println("Error: Report generation failed - " + e.getMessage());
        }
    }

    //This method will display the concurrent processing menu
    private void concurrencyMenu() {
        while (true) {
            System.out.println("\n----- CONCURRENT PROCESSING -----");
            System.out.println("1. Recalculate the priority of all pending incidents");
            System.out.println("2. Find suitable teams for all pending incidents");
            System.out.println("0. Back");
            int choice = ConsoleUI.readNumber("\nSelect an option: ", 1, 2);
            if (choice == 0) { return; }

            if (incidentManager.getAllPendingIncidents().isEmpty()) {
                System.out.println("\nThere are no pending incidents.");
                ConsoleUI.pause();
                continue;
            }

            try {
                if (choice == 1) {
                    //Calculate the priorities of all pending incidents at the same time
                    List<PriorityResult> results = concurrentProcessor.classifyPriorities();
                    System.out.println();
                    for (PriorityResult r : results) {
                        System.out.println(r.incidentID() + " - score " + r.score() + " - " + r.level());
                    }
                    System.out.println(results.size() + " incident(s) classified.");
                } else {
                    //Find suitable teams for all pending incidents at the same time
                    Map<String, List<RescueTeam>> results = concurrentProcessor.findTeams();
                    System.out.println();
                    for (String incidentID : results.keySet()) {
                        List<String> teamIDs = new ArrayList<>();
                        for (RescueTeam t : results.get(incidentID)) {
                            teamIDs.add(t.getTeamID());
                        }
                        System.out.println(incidentID + " - " + (teamIDs.isEmpty() ? "no suitable teams" : teamIDs));
                    }
                }
            } catch (RescueSystemException | InterruptedException e) {
                System.out.println("Error: " + e.getMessage());
            }
            ConsoleUI.pause();
        }
    }

    // ---------------------------------------------------------------------------------
    // Helper methods
    // ---------------------------------------------------------------------------------

    //This method will obtain the new value of the selected field and validate it
    //1 - name, 2 - phone, 3 - email, 4 - role (same numbers as the managers)
    private String readNewValue(int attribute) {
        return switch (attribute) {
            case 1 -> ConsoleUI.readText("New name: ", NAME_FORMAT, "Name must contain only letters.");
            case 2 -> ConsoleUI.readText("New phone (07XXXXXXXX): ", PHONE_FORMAT, "Enter a valid phone number (Eg - 0771234567).");
            case 3 -> ConsoleUI.readText("New email: ", EMAIL_FORMAT, "Enter a valid email (Eg - name@example.com).");
            default -> ConsoleUI.readText("New role: ", NAME_FORMAT, "Role must contain only letters.");
        };
    }

    //This method will ask the coordinator to confirm before removing
    private boolean confirmDelete() {
        String sure = ConsoleUI.readYesNo("Are you sure you want to delete it? (Y/N): ");
        if (!sure.equals("Y")) {
            System.out.println("Nothing was changed.");
            return false;
        }
        return true;
    }

    //This method will ask for a coordinator ID until it is found (null if the user entered 0)
    private RescueCoordinator readCoordinator(String prompt) {
        while (true) {
            String id = ConsoleUI.readLine(prompt);
            if (id.equals("0")) { return null; }
            try {
                return coordinatorManager.searchRescueCoordinator(id);
            } catch (CoordinatorNotFoundException e) {
                System.out.println(e.getMessage());
                //Leave a blank line before asking again (unless the prompt already starts with one)
                if (!prompt.startsWith("\n")) { System.out.println(); }
            }
        }
    }

    //This method will ask for a member ID until it is found (null if the user entered 0)
    private TeamMember readMember(String prompt) {
        while (true) {
            String id = ConsoleUI.readLine(prompt);
            if (id.equals("0")) { return null; }
            try {
                return memberManager.searchMember(id);
            } catch (MemberNotFoundException e) {
                System.out.println(e.getMessage());
                //Leave a blank line before asking again (unless the prompt already starts with one)
                if (!prompt.startsWith("\n")) { System.out.println(); }
            }
        }
    }

    //This method will ask for an equipment ID until it is found (null if the user entered 0)
    private Equipment readEquipment(String prompt) {
        while (true) {
            String id = ConsoleUI.readLine(prompt);
            if (id.equals("0")) { return null; }
            try {
                return equipmentManager.searchEquipment(id);
            } catch (EquipmentNotFoundException e) {
                System.out.println(e.getMessage());
                //Leave a blank line before asking again (unless the prompt already starts with one)
                if (!prompt.startsWith("\n")) { System.out.println(); }
            }
        }
    }

    //This method will ask for a team ID until it is found (null if the user entered 0)
    private RescueTeam readTeam(String prompt) {
        while (true) {
            String id = ConsoleUI.readLine(prompt);
            if (id.equals("0")) { return null; }
            try {
                return teamManager.searchTeam(id);
            } catch (TeamNotFoundException e) {
                System.out.println(e.getMessage());
                //Leave a blank line before asking again (unless the prompt already starts with one)
                if (!prompt.startsWith("\n")) { System.out.println(); }
            }
        }
    }
}