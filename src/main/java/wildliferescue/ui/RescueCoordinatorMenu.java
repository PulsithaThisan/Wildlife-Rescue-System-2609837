package wildliferescue.ui;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
//Importing the relavent codes and libraries
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import wildliferescue.concurrency.ConcurrentProcessor;
import wildliferescue.concurrency.PriorityResult;
import wildliferescue.exception.RescueSystemException;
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

//This class holds every function of the rescue coordinator
//Entering 0 at any prompt cancels the current task and returns to the menu
public class RescueCoordinatorMenu {

    //Defining the variables (the shared console helpers and the managers used by the coordinator)
    private final ConsoleUI ui;
    private final CoordinatorManager coordinatorManager;
    private final MemberManager memberManager;
    private final EquipmentManager equipmentManager;
    private final TeamManager teamManager;
    private final IncidentManager incidentManager;
    private final TeamMatcher teamMatcher;
    private final ConcurrentProcessor concurrentProcessor;

    //The coordinator that is currently logged in
    private RescueCoordinator loggedInCoordinator;

    //Constructor for the rescue coordinator menu
    public RescueCoordinatorMenu(ConsoleUI ui, CoordinatorManager coordinatorManager, MemberManager memberManager,
            EquipmentManager equipmentManager, TeamManager teamManager, IncidentManager incidentManager,
            TeamMatcher teamMatcher, ConcurrentProcessor concurrentProcessor) {
        this.ui = ui;
        this.coordinatorManager = coordinatorManager;
        this.memberManager = memberManager;
        this.equipmentManager = equipmentManager;
        this.teamManager = teamManager;
        this.incidentManager = incidentManager;
        this.teamMatcher = teamMatcher;
        this.concurrentProcessor = concurrentProcessor;
    }

    //Login and main coordinator menu methods

    //This method will allow a coordinator to log in with their staff ID and then open the coordinator menu
    public void start() {
        ui.printSectionTitle("Coordinator login");

        //Ask for the coordinator ID until it is found (null if the user entered 0)
        loggedInCoordinator = ui.readExistingOrExit("Enter your coordinator ID (e.g. SC-0001) or 0 to go back: ",
                coordinatorManager::searchRescueCoordinator);
        if (loggedInCoordinator == null) { return; }

        //Welcome the coordinator and open the coordinator menu
        ui.printSuccess("Welcome, " + loggedInCoordinator.getName() + "!");
        coordinatorMenu();
    }

    //This method will show the coordinator menu and run the option selected by the coordinator
    private void coordinatorMenu() {
        while (true) {
            ui.printMenu("RESCUE COORDINATOR  [" + loggedInCoordinator.getStaffID() + "]",
                    "Manage coordinators",
                    "Manage equipment",
                    "Manage members",
                    "Manage teams",
                    "Manage incidents",
                    "Generate incident report",
                    "Concurrent processing");
            int choice = ui.readMenuChoice(7, "Logout");

            switch (choice) {
                case 1 -> manageCoordinatorsMenu();
                case 2 -> manageEquipmentMenu();
                case 3 -> manageMembersMenu();
                case 4 -> manageTeamsMenu();
                case 5 -> manageIncidentsMenu();
                case 6 -> ui.runAction(this::generateReport);
                case 7 -> concurrencyMenu();
                case 0 -> {
                    ui.printSuccess("Logged out.");
                    return;
                }
            }
        }
    }

    //1. Manage coordinators

    //This method will show the manage coordinators menu
    private void manageCoordinatorsMenu() {
        while (true) {
            ui.printMenu("MANAGE COORDINATORS",
                    "Add a coordinator",
                    "View all coordinators",
                    "Search a coordinator",
                    "Edit a coordinator",
                    "Remove a coordinator");
            int choice = ui.readMenuChoice(5, "Back");

            switch (choice) {
                case 1 -> ui.runAction(this::addCoordinator);
                case 2 -> ui.runAction(this::viewAllCoordinators);
                case 3 -> ui.runAction(this::searchCoordinator);
                case 4 -> ui.runAction(this::editCoordinator);
                case 5 -> ui.runAction(this::removeCoordinator);
                case 0 -> { return; }
            }
        }
    }

    //This method will allow the coordinator to add a new coordinator
    private void addCoordinator() throws RescueSystemException {
        ui.printSectionTitle("Add a coordinator");
        ui.printInfo("Enter 0 at any time to exit.");

        String name = ui.readValidOrExit("Name: ", ConsoleUI.NAME_FORMAT, "Name must contain only letters.");
        if (name == null) { printCancelled(); return; }

        String phone = ui.readValidOrExit("Phone (07XXXXXXXX): ", ConsoleUI.PHONE_FORMAT, "Enter a valid phone number (e.g. 0771234567).");
        if (phone == null) { printCancelled(); return; }

        String email = ui.readValidOrExit("Email: ", ConsoleUI.EMAIL_FORMAT, "Enter a valid email (e.g. name@example.com).");
        if (email == null) { printCancelled(); return; }

        //Add the coordinator using the coordinator manager
        RescueCoordinator coordinator = coordinatorManager.addCoordinator(name, phone, email);
        ui.printSuccess("Coordinator added with the ID " + coordinator.getStaffID());
    }

    //This method will show all the coordinators in a table
    //Returns false if there are no coordinators to show
    private boolean viewAllCoordinators() {
        List<RescueCoordinator> list = new ArrayList<>(coordinatorManager.getAllCoordinators().values());
        if (list.isEmpty()) {
            ui.printInfo("No coordinators have been registered.");
            return false;
        }
        //Sort the coordinators by their staff ID
        list.sort(Comparator.comparing(RescueCoordinator::getStaffID));

        List<String[]> rows = new ArrayList<>();
        for (RescueCoordinator c : list) {
            rows.add(new String[] { c.getStaffID(), c.getName(), c.getPhone(), c.getEmail() });
        }
        ui.printTable("All coordinators", new String[] { "Staff ID", "Name", "Phone", "Email" }, rows);
        return true;
    }

    //This method will allow the coordinator to search for a coordinator by ID
    private void searchCoordinator() {
        RescueCoordinator c = ui.readExistingOrExit("Enter the coordinator ID (or 0 to go back): ",
                coordinatorManager::searchRescueCoordinator);
        if (c == null) { return; }

        //Show the details of the coordinator that was found
        ui.printDetails("Coordinator " + c.getStaffID(), new String[][] {
                { "Staff ID", c.getStaffID() },
                { "Name", c.getName() },
                { "Phone", c.getPhone() },
                { "Email", c.getEmail() },
                { "Role", c.getRoleDescription() } });
    }

    //This method will allow the coordinator to edit the details of a coordinator
    private void editCoordinator() throws RescueSystemException {
        if (!viewAllCoordinators()) { return; }

        RescueCoordinator c = ui.readExistingOrExit("Which coordinator do you want to edit? Enter the ID (or 0 to go back): ",
                coordinatorManager::searchRescueCoordinator);
        if (c == null) { return; }

        Integer attribute = readAttribute(List.of("Name", "Phone", "Email"));
        if (attribute == null) { printCancelled(); return; }

        String value = readAttributeValue(attribute);
        if (value == null) { printCancelled(); return; }

        //Edit the coordinator using the coordinator manager
        coordinatorManager.editCoordinator(c.getStaffID(), value, attribute);
        ui.printSuccess("Coordinator " + c.getStaffID() + " updated.");
    }

    //This method will allow the coordinator to remove a coordinator
    private void removeCoordinator() throws RescueSystemException {
        if (!viewAllCoordinators()) { return; }

        RescueCoordinator c = ui.readExistingOrExit("Which coordinator do you want to remove? Enter the ID (or 0 to go back): ",
                coordinatorManager::searchRescueCoordinator);
        if (c == null) { return; }

        //No need to confirm if it is the logged in coordinator, the manager will refuse it
        boolean isSelf = c.getStaffID().equals(loggedInCoordinator.getStaffID());
        if (!isSelf && !confirmDelete()) { return; }

        //The manager stops the logged in coordinator from removing themselves
        coordinatorManager.removeCoordinator(c.getStaffID(), loggedInCoordinator.getStaffID());
        ui.printSuccess("Coordinator " + c.getStaffID() + " removed.");
    }

    //2. Manage equipment

    //This method will show the manage equipment menu
    private void manageEquipmentMenu() {
        while (true) {
            ui.printMenu("MANAGE EQUIPMENT",
                    "Add equipment",
                    "View all equipment",
                    "Search equipment",
                    "Remove equipment");
            int choice = ui.readMenuChoice(4, "Back");

            switch (choice) {
                case 1 -> ui.runAction(this::addEquipment);
                case 2 -> ui.runAction(this::viewAllEquipment);
                case 3 -> ui.runAction(this::searchEquipment);
                case 4 -> ui.runAction(this::removeEquipment);
                case 0 -> { return; }
            }
        }
    }

    //This method will allow the coordinator to add new equipment
    private void addEquipment() throws RescueSystemException {
        ui.printSectionTitle("Add equipment");
        ui.printInfo("Enter 0 at any time to exit.");

        String name = ui.readTextOrExit("Equipment name: ", "Name is required.");
        if (name == null) { printCancelled(); return; }

        String model = ui.readTextOrExit("Model: ", "Model is required.");
        if (model == null) { printCancelled(); return; }

        EquipmentType type = ui.readChoiceOrExit("Select the equipment type", EquipmentType.values());
        if (type == null) { printCancelled(); return; }

        //Add the equipment using the equipment manager
        Equipment equipment = equipmentManager.addEquipment(name, model, type);
        ui.printSuccess("Equipment added with the ID " + equipment.getEquipmentId());
    }

    //This method will show all the equipment in a table
    //Returns false if there is no equipment to show
    private boolean viewAllEquipment() {
        List<Equipment> list = new ArrayList<>(equipmentManager.getAllEquipment().values());
        if (list.isEmpty()) {
            ui.printInfo("No equipment has been registered.");
            return false;
        }
        list.sort(Comparator.comparing(Equipment::getEquipmentId));
        ui.printEquipmentTable("All equipment", list);
        return true;
    }

    //This method will allow the coordinator to search for equipment by ID
    private void searchEquipment() {
        Equipment e = ui.readExistingOrExit("Enter the equipment ID (or 0 to go back): ", equipmentManager::searchEquipment);
        if (e == null) { return; }

        ui.printDetails("Equipment " + e.getEquipmentId(), new String[][] {
                { "Equipment ID", e.getEquipmentId() },
                { "Name", e.getName() },
                { "Model", e.getModel() },
                { "Type", e.getType().name() },
                { "Team", findTeamOfEquipment(e) } });
    }

    //This method will allow the coordinator to remove equipment
    private void removeEquipment() throws RescueSystemException {
        if (!viewAllEquipment()) { return; }

        Equipment e = ui.readExistingOrExit("Which equipment do you want to remove? Enter the ID (or 0 to go back): ",
                equipmentManager::searchEquipment);
        if (e == null) { return; }

        if (!confirmDelete()) { return; }

        //The manager also removes the equipment from its team
        equipmentManager.removeEquipment(e.getEquipmentId(), teamManager);
        ui.printSuccess("Equipment " + e.getEquipmentId() + " removed.");
    }

    //3. Manage members

    //This method will show the manage members menu
    private void manageMembersMenu() {
        while (true) {
            ui.printMenu("MANAGE MEMBERS",
                    "Add a member",
                    "View all members",
                    "Search a member",
                    "Edit a member",
                    "Remove a member");
            int choice = ui.readMenuChoice(5, "Back");

            switch (choice) {
                case 1 -> ui.runAction(this::addMember);
                case 2 -> ui.runAction(this::viewAllMembers);
                case 3 -> ui.runAction(this::searchMember);
                case 4 -> ui.runAction(this::editMember);
                case 5 -> ui.runAction(this::removeMember);
                case 0 -> { return; }
            }
        }
    }

    //This method will allow the coordinator to add a new member
    private void addMember() throws RescueSystemException {
        ui.printSectionTitle("Add a member");
        ui.printInfo("Enter 0 at any time to exit.");

        String name = ui.readValidOrExit("Name: ", ConsoleUI.NAME_FORMAT, "Name must contain only letters.");
        if (name == null) { printCancelled(); return; }

        String phone = ui.readValidOrExit("Phone (07XXXXXXXX): ", ConsoleUI.PHONE_FORMAT, "Enter a valid phone number (e.g. 0771234567).");
        if (phone == null) { printCancelled(); return; }

        String email = ui.readValidOrExit("Email: ", ConsoleUI.EMAIL_FORMAT, "Enter a valid email (e.g. name@example.com).");
        if (email == null) { printCancelled(); return; }

        String role = ui.readValidOrExit("Role (e.g. Climber): ", ConsoleUI.NAME_FORMAT, "Role must contain only letters.");
        if (role == null) { printCancelled(); return; }

        //Add the member using the member manager
        TeamMember member = memberManager.addMember(name, phone, email, role);
        ui.printSuccess("Member added with the ID " + member.getStaffID());
    }

    //This method will show all the members in a table
    //Returns false if there are no members to show
    private boolean viewAllMembers() {
        List<TeamMember> list = new ArrayList<>(memberManager.getAllMembers().values());
        if (list.isEmpty()) {
            ui.printInfo("No members have been registered.");
            return false;
        }
        list.sort(Comparator.comparing(TeamMember::getStaffID));
        ui.printMemberTable("All members", list);
        return true;
    }

    //This method will allow the coordinator to search for a member by ID
    private void searchMember() {
        TeamMember m = ui.readExistingOrExit("Enter the member ID (or 0 to go back): ", memberManager::searchMember);
        if (m == null) { return; }

        ui.printDetails("Member " + m.getStaffID(), new String[][] {
                { "Staff ID", m.getStaffID() },
                { "Name", m.getName() },
                { "Phone", m.getPhone() },
                { "Email", m.getEmail() },
                { "Role", m.getRole() },
                { "Team", findTeamOfMember(m) } });
    }

    //This method will allow the coordinator to edit the details of a member
    private void editMember() throws RescueSystemException {
        if (!viewAllMembers()) { return; }

        TeamMember m = ui.readExistingOrExit("Which member do you want to edit? Enter the ID (or 0 to go back): ",
                memberManager::searchMember);
        if (m == null) { return; }

        Integer attribute = readAttribute(List.of("Name", "Phone", "Email", "Role"));
        if (attribute == null) { printCancelled(); return; }

        String value = readAttributeValue(attribute);
        if (value == null) { printCancelled(); return; }

        //Edit the member using the member manager
        memberManager.editMember(m.getStaffID(), value, attribute);
        ui.printSuccess("Member " + m.getStaffID() + " updated.");
    }

    //This method will allow the coordinator to remove a member
    private void removeMember() throws RescueSystemException {
        if (!viewAllMembers()) { return; }

        TeamMember m = ui.readExistingOrExit("Which member do you want to remove? Enter the ID (or 0 to go back): ",
                memberManager::searchMember);
        if (m == null) { return; }

        if (!confirmDelete()) { return; }

        //The manager also removes the member from their team
        memberManager.removeMember(m.getStaffID(), teamManager);
        ui.printSuccess("Member " + m.getStaffID() + " removed.");
    }

    //4. Manage teams

    //This method will show the manage teams menu
    private void manageTeamsMenu() {
        while (true) {
            ui.printMenu("MANAGE TEAMS",
                    "Register a team",
                    "View all teams",
                    "View available teams",
                    "Search a team",
                    "Edit a team",
                    "Remove a team");
            int choice = ui.readMenuChoice(6, "Back");

            switch (choice) {
                case 1 -> ui.runAction(this::registerTeam);
                case 2 -> ui.runAction(this::viewAllTeams);
                case 3 -> ui.runAction(this::viewAvailableTeams);
                case 4 -> ui.runAction(this::searchTeam);
                case 5 -> ui.runAction(this::editTeam);
                case 6 -> ui.runAction(this::removeTeam);
                case 0 -> { return; }
            }
        }
    }

    //This method will allow the coordinator to register a new team
    private void registerTeam() throws RescueSystemException {
        ui.printSectionTitle("Register a team");
        ui.printInfo("Enter 0 at any time to exit.");

        //1. Members
        if (!viewAllMembers()) {
            ui.printInfo("Add members first, a team needs at least one member.");
            return;
        }
        List<TeamMember> members = ui.readExistingListOrExit(
                "Enter the member IDs separated by commas (e.g. SM-0001, SM-0002): ", memberManager::searchMember, false);
        if (members == null) { printCancelled(); return; }

        //2. Animal types
        Set<AnimalType> categories = ui.readChoicesOrExit("Select the animal types the team can handle",
                AnimalType.values(), false);
        if (categories == null) { printCancelled(); return; }

        //3. Skills (the skill words come from the EquipmentType enum)
        List<String> allSkills = EquipmentType.getAllSkills();
        List<Integer> skillIndexes = ui.readOptionsOrExit("Select the team's rescue skills", allSkills, false);
        if (skillIndexes == null) { printCancelled(); return; }
        Set<String> skills = new HashSet<>();
        for (int index : skillIndexes) {
            skills.add(allSkills.get(index));
        }

        //4. Equipment (optional)
        List<Equipment> equipment = new ArrayList<>();
        if (viewAllEquipment()) {
            equipment = ui.readExistingListOrExit("Enter the equipment IDs separated by commas (press Enter for none): ",
                    equipmentManager::searchEquipment, true);
            if (equipment == null) { printCancelled(); return; }
        }

        //5. Maximum number of simultaneous incidents
        Integer max = ui.readIntOrExit("Maximum number of simultaneous incidents: ", 1, 100);
        if (max == null) { printCancelled(); return; }

        //Register the team using the team manager
        RescueTeam team = teamManager.registerTeam(members, categories, skills, new HashSet<>(equipment), max);
        ui.printSuccess("Registration successful. Team ID: " + team.getTeamID());
    }

    //This method will show all the teams in a table
    //Returns false if there are no teams to show
    private boolean viewAllTeams() {
        List<RescueTeam> list = new ArrayList<>(teamManager.getAllTeams());
        if (list.isEmpty()) {
            ui.printInfo("No teams have been registered.");
            return false;
        }
        list.sort(Comparator.comparing(RescueTeam::getTeamID));
        ui.printTeamTable("All teams", list);
        return true;
    }

    //This method will show only the teams that are available
    private void viewAvailableTeams() {
        if (teamManager.getAllTeams().isEmpty()) {
            ui.printInfo("No teams have been registered.");
            return;
        }

        //Get the available teams from the team manager
        List<RescueTeam> list = new ArrayList<>(teamManager.getAvailableTeams());
        if (list.isEmpty()) {
            ui.printInfo("No teams are available.");
            return;
        }
        list.sort(Comparator.comparing(RescueTeam::getTeamID));
        ui.printTeamTable("Available teams", list);
    }

    //This method will allow the coordinator to search for a team by ID
    private void searchTeam() {
        RescueTeam team = ui.readExistingOrExit("Enter the team ID (or 0 to go back): ", teamManager::searchTeam);
        if (team == null) { return; }
        ui.printTeamProfile(team);
    }

    //This method will allow the coordinator to choose a team and what to change in it
    private void editTeam() {
        if (!viewAllTeams()) { return; }

        RescueTeam team = ui.readExistingOrExit("Which team do you want to edit? Enter the ID (or 0 to go back): ",
                teamManager::searchTeam);
        if (team == null) { return; }

        while (true) {
            //Show the current profile of the team and the edit options
            ui.printTeamProfile(team);
            ui.printMenu("EDIT TEAM " + team.getTeamID() + " - What do you want to update?",
                    "Add a member",
                    "Remove a member",
                    "Add a skill",
                    "Remove a skill",
                    "Add an animal type",
                    "Remove an animal type",
                    "Add equipment",
                    "Remove equipment",
                    "Change maximum simultaneous incidents",
                    "Set available or unavailable");
            int choice = ui.readMenuChoice(10, "Back");
            if (choice == 0) { return; }

            try {
                //Run the selected edit
                boolean changed = switch (choice) {
                    case 1 -> addTeamMember(team);
                    case 2 -> removeTeamMember(team);
                    case 3 -> addTeamSkill(team);
                    case 4 -> removeTeamSkill(team);
                    case 5 -> addTeamAnimalType(team);
                    case 6 -> removeTeamAnimalType(team);
                    case 7 -> addTeamEquipment(team);
                    case 8 -> removeTeamEquipment(team);
                    case 9 -> changeTeamMaxIncidents(team);
                    case 10 -> changeTeamAvailability(team);
                    default -> false;
                };

                if (changed) {
                    //The team methods only change the object, so the teams are saved here
                    teamManager.saveAll();
                    ui.printSuccess("Team " + team.getTeamID() + " updated.");
                } else {
                    printCancelled();
                }
            } catch (RescueSystemException e) {
                ui.printError(e.getMessage());
            }
            ui.pause();
        }
    }

    //Methods which are used to edit a team
    //Each edit method returns false if the user entered 0

    //This method will add a member to the team
    private boolean addTeamMember(RescueTeam team) throws RescueSystemException {
        viewAllMembers();
        TeamMember member = ui.readExistingOrExit("Member ID to add (or 0 to go back): ", memberManager::searchMember);
        if (member == null) { return false; }
        team.addMember(member);
        return true;
    }

    //This method will remove a member from the team
    private boolean removeTeamMember(RescueTeam team) throws RescueSystemException {
        TeamMember member = ui.readExistingOrExit("Member ID to remove (or 0 to go back): ", memberManager::searchMember);
        if (member == null) { return false; }
        team.removeMember(member);
        return true;
    }

    //This method will add a skill to the team
    private boolean addTeamSkill(RescueTeam team) throws RescueSystemException {
        List<String> allSkills = EquipmentType.getAllSkills();
        Integer index = ui.readOptionOrExit("Select the skill to add", allSkills);
        if (index == null) { return false; }
        team.addSkill(allSkills.get(index));
        return true;
    }

    //This method will remove a skill from the team
    private boolean removeTeamSkill(RescueTeam team) throws RescueSystemException {
        List<String> skills = new ArrayList<>(team.getSkills());
        skills.sort(null);
        Integer index = ui.readOptionOrExit("Select the skill to remove", skills);
        if (index == null) { return false; }
        team.removeSkill(skills.get(index));
        return true;
    }

    //This method will add an animal type that the team can handle
    private boolean addTeamAnimalType(RescueTeam team) throws RescueSystemException {
        AnimalType type = ui.readChoiceOrExit("Select the animal type to add", AnimalType.values());
        if (type == null) { return false; }
        team.addAnimalCategory(type);
        return true;
    }

    //This method will remove an animal type from the team
    private boolean removeTeamAnimalType(RescueTeam team) throws RescueSystemException {
        AnimalType type = ui.readChoiceOrExit("Select the animal type to remove", AnimalType.values());
        if (type == null) { return false; }
        team.removeAnimalCategory(type);
        return true;
    }

    //This method will add equipment to the team
    private boolean addTeamEquipment(RescueTeam team) throws RescueSystemException {
        viewAllEquipment();
        Equipment equipment = ui.readExistingOrExit("Equipment ID to add (or 0 to go back): ", equipmentManager::searchEquipment);
        if (equipment == null) { return false; }
        team.addEquipment(equipment);
        return true;
    }

    //This method will remove equipment from the team
    private boolean removeTeamEquipment(RescueTeam team) throws RescueSystemException {
        Equipment equipment = ui.readExistingOrExit("Equipment ID to remove (or 0 to go back): ", equipmentManager::searchEquipment);
        if (equipment == null) { return false; }
        team.removeEquipment(equipment);
        return true;
    }

    //This method will change the maximum number of simultaneous incidents of the team
    private boolean changeTeamMaxIncidents(RescueTeam team) throws RescueSystemException {
        Integer max = ui.readIntOrExit("New maximum simultaneous incidents: ", 1, 100);
        if (max == null) { return false; }
        team.setMaxSimulIncidents(max);
        return true;
    }

    //This method will set the team as available or unavailable
    private boolean changeTeamAvailability(RescueTeam team) {
        Integer option = ui.readOptionOrExit("Set the team as", List.of("Available", "Unavailable"));
        if (option == null) { return false; }

        if (option == 0) {
            team.markAvailable();
        } else {
            //Warn the coordinator if the team is still handling incidents
            List<String> active = team.markUnavailable();
            if (!active.isEmpty()) {
                ui.printWarning("The team is still handling " + String.join(", ", active)
                        + ". It will not receive new incidents.");
            }
        }
        return true;
    }

    //This method will allow the coordinator to remove a team
    private void removeTeam() throws RescueSystemException {
        if (!viewAllTeams()) { return; }

        RescueTeam team = ui.readExistingOrExit("Which team do you want to remove? Enter the ID (or 0 to go back): ",
                teamManager::searchTeam);
        if (team == null) { return; }

        if (!confirmDelete()) { return; }

        //The manager stops a team with active incidents from being removed
        teamManager.removeTeam(team.getTeamID());
        ui.printSuccess("Team " + team.getTeamID() + " removed.");
    }

    //5. Manage incidents

    //This method will show the manage incidents menu
    private void manageIncidentsMenu() {
        while (true) {
            ui.printMenu("MANAGE INCIDENTS",
                    "View all incidents",
                    "View pending incidents",
                    "Search an incident",
                    "Assign a team to an incident",
                    "Cancel an incident");
            int choice = ui.readMenuChoice(5, "Back");

            switch (choice) {
                case 1 -> ui.runAction(this::viewAllIncidents);
                case 2 -> ui.runAction(this::viewPendingIncidents);
                case 3 -> ui.runAction(this::searchIncident);
                case 4 -> ui.runAction(this::assignTeam);
                case 5 -> ui.runAction(this::cancelIncident);
                case 0 -> { return; }
            }
        }
    }

    //This method will show every incident, highest priority first
    private void viewAllIncidents() {
        List<RescueIncident> list = ui.sortByPriority(incidentManager.getAllIncidents());
        if (list.isEmpty()) {
            ui.printInfo("No incidents recorded.");
            return;
        }
        ui.printIncidentTable("All incidents", list);
    }

    //This method will show the incidents that are pending assignment
    private void viewPendingIncidents() {
        List<RescueIncident> list = incidentManager.getAllPendingIncidents();
        if (list.isEmpty()) {
            ui.printInfo("There are no incidents pending assignment.");
            return;
        }
        ui.printIncidentTable("Pending assignment", list);
    }

    //This method will allow the coordinator to search for an incident by ID
    private void searchIncident() {
        RescueIncident incident = ui.readExistingOrExit("Enter the incident ID (or 0 to go back): ",
                incidentManager::searchIncident);
        if (incident == null) { return; }
        ui.printIncidentDetails(incident);
    }

    //This method will allow the coordinator to pick a pending incident and then assign one of the suitable teams
    private void assignTeam() throws RescueSystemException {
        List<RescueIncident> pending = incidentManager.getAllPendingIncidents();
        if (pending.isEmpty()) {
            ui.printInfo("There are no incidents pending assignment.");
            return;
        }
        ui.printIncidentTable("Pending assignment", pending);

        //Select a pending incident
        RescueIncident incident = readIncidentFrom(pending, "Enter the incident ID to assign (or 0 to go back): ",
                "Incident is not in the pending list.");
        if (incident == null) { return; }

        //Find the suitable teams, already sorted from the most to the least suitable
        List<RescueTeam> suitable = teamMatcher.matchTeams(incident.getIncidentID());
        if (suitable.isEmpty()) {
            ui.printWarning("No suitable teams are found. The incident remains in Pending Assignment.");
            return;
        }
        ui.printTeamTable("Suitable teams for " + incident.getIncidentID() + " (most suitable first)", suitable);

        //Select one of the suitable teams
        RescueTeam team = readTeamFrom(suitable, "Enter the team ID to assign (or 0 to go back): ");
        if (team == null) { return; }

        //Assign the selected team to the incident
        incidentManager.assignIncident(suitable, team.getTeamID(), incident.getIncidentID());
        ui.printSuccess("Team assigned successfully.");
    }

    //This method will allow the coordinator to cancel an incident
    //Only incidents that are pending or assigned can be cancelled
    private void cancelIncident() throws RescueSystemException {
        //Get the incidents that are still open
        List<RescueIncident> open = new ArrayList<>();
        for (RescueIncident i : incidentManager.getAllIncidents()) {
            if (i.getStatus() == IncidentStatus.PENDING_ASSIGNMENT || i.getStatus() == IncidentStatus.ASSIGNED) {
                open.add(i);
            }
        }
        if (open.isEmpty()) {
            ui.printInfo("There are no incidents that can be cancelled.");
            return;
        }
        open = ui.sortByPriority(open);
        ui.printIncidentTable("Incidents that can be cancelled", open);

        RescueIncident incident = readIncidentFrom(open, "Enter the incident ID to cancel (or 0 to go back): ",
                "Incident is not in the list above.");
        if (incident == null) { return; }

        //Ask the coordinator to confirm the cancellation
        Boolean sure = ui.readYesNoOrExit("Are you sure you want to cancel it? (Y/N): ");
        if (sure == null || !sure) { printCancelled(); return; }

        //The manager also frees the team's workload if the incident was assigned
        incidentManager.cancelIncident(incident.getIncidentID());
        ui.printSuccess("Incident " + incident.getIncidentID() + " cancelled.");
    }

    //6. Generate incident report

    //This method will save a report of the incidents to the reports folder
    private void generateReport() throws RescueSystemException {
        if (incidentManager.getAllIncidents().isEmpty()) {
            ui.printInfo("No incidents have been recorded.");
            return;
        }

        try {
            //Generate the report and show where it was saved
            new GenerateIncidentReport(incidentManager).generateReport();
            ui.printSuccess("Report saved to " + findLatestReport());
        } catch (IOException e) {
            ui.printError("Report generation failed: " + e.getMessage());
        }
    }

    //This method will find the newest file in the reports folder (the report that was just saved)
    private String findLatestReport() throws IOException {
        Path folder = Path.of("reports");
        try (Stream<Path> files = Files.list(folder)) {
            return files.max(Comparator.comparing(p -> p.toFile().lastModified()))
                    .map(p -> p.toAbsolutePath().toString())
                    .orElse(folder.toAbsolutePath().toString());
        }
    }

    //7. Concurrent processing

    //This method will show the concurrent processing menu
    private void concurrencyMenu() {
        while (true) {
            ui.printMenu("CONCURRENT PROCESSING",
                    "Recalculate the priority of all pending incidents",
                    "Find suitable teams for all pending incidents");
            int choice = ui.readMenuChoice(2, "Back");

            switch (choice) {
                case 1 -> ui.runAction(this::classifyAll);
                case 2 -> ui.runAction(this::findTeamsForAll);
                case 0 -> { return; }
            }
        }
    }

    //This method will recalculate the priority of all pending incidents at the same time using threads
    private void classifyAll() throws RescueSystemException {
        if (incidentManager.getAllPendingIncidents().isEmpty()) {
            ui.printInfo("There are no pending incidents to classify.");
            return;
        }

        ui.printSectionTitle("Classifying priorities using threads");
        try {
            //Classify the priorities of the pending incidents using threads
            List<PriorityResult> results = concurrentProcessor.classifyPriorities();

            List<String[]> rows = new ArrayList<>();
            for (PriorityResult r : results) {
                rows.add(new String[] { r.incidentID(), String.valueOf(r.score()), ui.colourPriority(r.level()) });
            }
            ui.printTable("Priority results", new String[] { "Incident ID", "Score", "Priority" }, rows);
            ui.printSuccess(results.size() + " incident(s) classified.");

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            ui.printError("The processing was interrupted.");
        }
    }

    //This method will find the suitable teams for all pending incidents at the same time using threads
    private void findTeamsForAll() {
        if (incidentManager.getAllPendingIncidents().isEmpty()) {
            ui.printInfo("There are no pending incidents.");
            return;
        }

        ui.printSectionTitle("Searching for teams using threads");
        try {
            //Search for the suitable teams of each pending incident using threads
            Map<String, List<RescueTeam>> results = concurrentProcessor.findTeams();

            List<String[]> rows = new ArrayList<>();
            for (Map.Entry<String, List<RescueTeam>> entry : results.entrySet()) {
                List<String> ids = new ArrayList<>();
                for (RescueTeam t : entry.getValue()) {
                    ids.add(t.getTeamID());
                }
                //Show a message if no suitable teams were found for the incident
                String teams = ids.isEmpty() ? ui.colour(ConsoleUI.YELLOW, "None - stays pending") : String.join(", ", ids);
                rows.add(new String[] { entry.getKey(), teams });
            }
            ui.printTable("Suitable teams (most suitable first)", new String[] { "Incident ID", "Suitable teams" }, rows);
            ui.printSuccess(results.size() + " incident(s) searched.");

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            ui.printError("The processing was interrupted.");
        }
    }

    //Helper methods

    //This method will show the fields as 1 - Name, 2 - Phone ... and return the selected number (null if 0)
    private Integer readAttribute(List<String> fields) {
        System.out.println();
        System.out.println("  What do you want to edit?");
        for (int i = 0; i < fields.size(); i++) {
            System.out.println("    " + (i + 1) + " - " + fields.get(i));
        }
        return ui.readIntOrExit("Choice: ", 1, fields.size());
    }

    //This method will read the new value and check it against the format of the selected field
    //1 = name, 2 = phone, 3 = email, 4 = role (the same numbers the managers use)
    private String readAttributeValue(int attribute) {
        return switch (attribute) {
            case 1 -> ui.readValidOrExit("New name: ", ConsoleUI.NAME_FORMAT, "Name must contain only letters.");
            case 2 -> ui.readValidOrExit("New phone (07XXXXXXXX): ", ConsoleUI.PHONE_FORMAT, "Enter a valid phone number (e.g. 0771234567).");
            case 3 -> ui.readValidOrExit("New email: ", ConsoleUI.EMAIL_FORMAT, "Enter a valid email (e.g. name@example.com).");
            default -> ui.readValidOrExit("New role: ", ConsoleUI.NAME_FORMAT, "Role must contain only letters.");
        };
    }

    //This method will ask for an incident ID until it is one of the given incidents (null if the user entered 0)
    private RescueIncident readIncidentFrom(List<RescueIncident> incidents, String prompt, String notFoundMessage) {
        while (true) {
            String id = ui.readLine(prompt).toUpperCase();
            if (id.equals(ConsoleUI.EXIT)) { return null; }

            for (RescueIncident i : incidents) {
                if (i.getIncidentID().equals(id)) { return i; }
            }
            ui.printError(notFoundMessage + " Re-enter the incident ID or enter 0 to go back.");
        }
    }

    //This method will ask for a team ID until it is one of the given teams (null if the user entered 0)
    private RescueTeam readTeamFrom(List<RescueTeam> teams, String prompt) {
        while (true) {
            String id = ui.readLine(prompt).toUpperCase();
            if (id.equals(ConsoleUI.EXIT)) { return null; }

            for (RescueTeam t : teams) {
                if (t.getTeamID().equals(id)) { return t; }
            }
            ui.printError("Team is not in the suitable teams list. Re-enter the team ID or enter 0 to go back.");
        }
    }

    //This method will ask the coordinator to confirm before deleting
    private boolean confirmDelete() {
        Boolean sure = ui.readYesNoOrExit("Are you sure you want to delete it? (Y/N): ");
        if (sure == null || !sure) {
            printCancelled();
            return false;
        }
        return true;
    }

    //This method will tell the user that the task was cancelled
    private void printCancelled() {
        ui.printInfo("Cancelled. Nothing was changed.");
    }

    //This method will find which team a member belongs to
    private String findTeamOfMember(TeamMember member) {
        for (RescueTeam t : teamManager.getAllTeams()) {
            if (t.findMember(member) != null) {
                return t.getTeamID();
            }
        }
        return "Not in a team";
    }

    //This method will find which team an equipment item belongs to
    private String findTeamOfEquipment(Equipment equipment) {
        for (RescueTeam t : teamManager.getAllTeams()) {
            if (t.findEquipment(equipment) != null) {
                return t.getTeamID();
            }
        }
        return "Not in a team";
    }
}