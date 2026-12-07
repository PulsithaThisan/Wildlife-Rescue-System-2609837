package wildliferescue.ui;

//Importing the relavent codes and libraries
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import wildliferescue.concurrency.ConcurrentProcessor;
import wildliferescue.concurrency.ReportDetails;
import wildliferescue.exception.InvalidAnimalTypeException;
import wildliferescue.exception.RescueSystemException;
import wildliferescue.model.Reporter;
import wildliferescue.model.RescueIncident;
import wildliferescue.model.enums.AnimalCondition;
import wildliferescue.model.enums.AnimalType;
import wildliferescue.model.enums.EquipmentType;
import wildliferescue.model.enums.RiskLevel;
import wildliferescue.service.IncidentManager;

//This class holds every function of a reporter (member of the public or staff)
//Entering 0 at any prompt cancels the current task and returns to the reporter menu
public class ReporterMenu {

    //The value the user enters to exit a task
    private static final String EXIT = "0";

    //Defining the variables (the shared console helpers and the managers used by the reporter)
    private final ConsoleUI ui;
    private final IncidentManager incidentManager;
    private final ConcurrentProcessor concurrentProcessor;

    //Constructor for the reporter menu
    public ReporterMenu(ConsoleUI ui, IncidentManager incidentManager, ConcurrentProcessor concurrentProcessor) {
        this.ui = ui;
        this.incidentManager = incidentManager;
        this.concurrentProcessor = concurrentProcessor;
    }

    //This method will open the reporter menu (no login is needed)
    public void start() {
        while (true) {
            ui.printMenu("REPORTER",
                    "Report an incident",
                    "Report multiple incidents");
            int choice = ui.readMenuChoice(2, "Back");

            switch (choice) {
                case 1 -> ui.runAction(this::reportIncident);
                case 2 -> ui.runAction(this::reportMultipleIncidents);
                case 0 -> { return; }
            }
        }
    }

    //Reporter task methods

    //This method will allow the reporter to report one incident
    private void reportIncident() throws RescueSystemException {
        ui.printSectionTitle("Report an incident");
        ui.printInfo("Enter 0 at any time to exit.");

        //Collect the incident details (null means the user entered 0)
        ReportDetails details = readIncidentDetails();
        if (details == null) { printCancelled(); return; }

        //Collect the reporter's contact details
        Reporter reporter = readReporter();
        if (reporter == null) { printCancelled(); return; }

        //Report the incident using the incident manager
        incidentManager.reportIncident(details.animal(), details.condition(), details.location(), details.risk(),
                details.noOfAnimals(), details.immediateDanger(), details.equipment(), reporter);
        ui.printSuccess("Report submitted.");
    }

    //Concurrency - This method will collect several incidents and then process them together using threads
    private void reportMultipleIncidents() {
        ui.printSectionTitle("Report multiple incidents");
        ui.printInfo("Enter 0 at any time to exit. Nothing is submitted until the end.");

        //Collect the incidents one by one (nothing is processed yet)
        List<ReportDetails> incidents = new ArrayList<>();
        while (true) {
            ui.printSectionTitle("Incident " + (incidents.size() + 1));
            ReportDetails details = readIncidentDetails();
            if (details == null) { printCancelled(); return; }
            incidents.add(details);

            Boolean another = readYesNo("Add another incident? (Y/N): ");
            if (another == null) { printCancelled(); return; }
            if (!another) { break; }
        }

        //Ask the contact details once and use them for every incident
        Reporter reporter = readReporter();
        if (reporter == null) { printCancelled(); return; }

        //Add the reporter details to every incident
        List<ReportDetails> reports = new ArrayList<>();
        for (ReportDetails d : incidents) {
            reports.add(new ReportDetails(d.animal(), d.condition(), d.location(), d.risk(),
                    d.noOfAnimals(), d.immediateDanger(), d.equipment(), reporter));
        }

        //Process every report at the same time
        try {
            List<RescueIncident> reported = concurrentProcessor.processReports(reports);

            if (reported.size() == reports.size()) {
                ui.printSuccess("Reports submitted.");
            } else {
                ui.printWarning(reported.size() + " of " + reports.size() + " reports submitted.");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            ui.printError("The processing was interrupted.");
        }
    }

    //Methods which are used to collect the details
    //Each method returns null if the user entered 0

    //This method will collect the details of one incident, checking each answer as it is entered
    private ReportDetails readIncidentDetails() {
        AnimalType animal = readAnimalType();
        if (animal == null) { return null; }

        AnimalCondition condition = readChoice("Select the animal's condition", AnimalCondition.values());
        if (condition == null) { return null; }

        String location = readRequired("Approximate location: ", "Location is required.");
        if (location == null) { return null; }

        RiskLevel risk = readChoice("Select the location's risk level", RiskLevel.values());
        if (risk == null) { return null; }

        Integer animals = readNumberOfAnimals();
        if (animals == null) { return null; }

        Boolean danger = readYesNo("Are the animals in immediate danger? (Y/N): ");
        if (danger == null) { return null; }

        Set<EquipmentType> equipment = readSpecialRequirements();
        if (equipment == null) { return null; }

        return new ReportDetails(animal, condition, location, risk, animals, danger, equipment, null);
    }

    //This method will collect the reporter's contact details and create the reporter object
    private Reporter readReporter() {
        ui.printSectionTitle("Your contact details");

        String name = readValid("Name: ", "[a-zA-Z\\s]+", "Name must contain only letters.");
        if (name == null) { return null; }

        String phone = readValid("Phone (07XXXXXXXX): ", "^07[01245678]\\d{7}$", "Enter a valid phone number (e.g. 0771234567).");
        if (phone == null) { return null; }

        String email = readValid("Email: ", "^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$", "Enter a valid email (e.g. name@example.com).");
        if (email == null) { return null; }

        Boolean isStaff = readYesNo("Are you a staff member of Urban Wildlife Rescue? (Y/N): ");
        if (isStaff == null) { return null; }

        return new Reporter(name, phone, email, isStaff);
    }

    //Input helper methods (entering 0 exits)

    //This method will read the animal type using the validation from the AnimalType enum
    private AnimalType readAnimalType() {
        while (true) {
            String input = ui.readLine("Animal type " + ui.animalTypeList(AnimalType.values()) + ": ");
            if (input.equals(EXIT)) { return null; }

            try {
                return AnimalType.validateType(input);
            } catch (InvalidAnimalTypeException e) {
                ui.printError(e.getMessage() + " (or enter 0 to exit)");
            }
        }
    }

    //This method will show the values as a numbered list and return the selected one
    private <E extends Enum<E>> E readChoice(String title, E[] values) {
        System.out.println();
        System.out.println("  " + title);
        for (int i = 0; i < values.length; i++) {
            System.out.println("    " + (i + 1) + ". " + values[i].name());
        }

        while (true) {
            String input = ui.readLine("Choice: ");
            if (input.equals(EXIT)) { return null; }

            try {
                int number = Integer.parseInt(input);
                if (number >= 1 && number <= values.length) {
                    return values[number - 1];
                }
            } catch (NumberFormatException e) {
                //Falls through to the error message below
            }
            ui.printError("Please enter a number from 1 to " + values.length + " (or 0 to exit).");
        }
    }

    //Helper method which is used to read text that is not blank
    private String readRequired(String prompt, String errorMessage) {
        while (true) {
            String input = ui.readLine(prompt);
            if (input.equals(EXIT)) { return null; }
            if (!input.isBlank()) { return input; }
            ui.printError(errorMessage + " (or enter 0 to exit)");
        }
    }

    //Helper method which is used to read text that matches the given format
    private String readValid(String prompt, String regex, String errorMessage) {
        while (true) {
            String input = ui.readLine(prompt);
            if (input.equals(EXIT)) { return null; }
            if (input.matches(regex)) { return input; }
            ui.printError(errorMessage + " (or enter 0 to exit)");
        }
    }

    //Helper method which is used to read the number of animals (at least one)
    private Integer readNumberOfAnimals() {
        while (true) {
            String input = ui.readLine("Number of animals involved: ");
            if (input.equals(EXIT)) { return null; }

            try {
                int number = Integer.parseInt(input);
                if (number >= 1) { return number; }
            } catch (NumberFormatException e) {
                //Falls through to the error message below
            }
            ui.printError("Please enter a whole number of 1 or more (or 0 to exit).");
        }
    }

    //Helper method which is used to read a Y or N answer
    private Boolean readYesNo(String prompt) {
        while (true) {
            String input = ui.readLine(prompt).toUpperCase();
            if (input.equals(EXIT)) { return null; }
            if (input.equals("Y")) { return true; }
            if (input.equals("N")) { return false; }
            ui.printError("Please enter Y or N (or 0 to exit).");
        }
    }

    //This method will allow the reporter to type the equipment they need, separated by commas
    //A blank line means no special requirements
    private Set<EquipmentType> readSpecialRequirements() {
        //Show the list of special requirements
        List<String> names = new ArrayList<>();
        for (EquipmentType type : EquipmentType.values()) {
            names.add(toDisplayName(type));
        }
        System.out.println();
        System.out.println("  Special requirements: " + String.join(", ", names));

        while (true) {
            String input = ui.readLine("Enter the ones needed separated by commas (press Enter for none): ");
            if (input.equals(EXIT)) { return null; }

            Set<EquipmentType> selected = EnumSet.noneOf(EquipmentType.class);
            if (input.isBlank()) { return selected; }

            //Match each requirement that was entered and keep track of any unknown ones
            List<String> unknown = new ArrayList<>();
            for (String part : input.split(",")) {
                if (part.isBlank()) { continue; }
                EquipmentType type = findEquipmentType(part);
                if (type == null) {
                    unknown.add(part.trim());
                } else {
                    selected.add(type);
                }
            }

            if (unknown.isEmpty()) { return selected; }
            ui.printError("Unknown requirement(s): " + String.join(", ", unknown) + " (or enter 0 to exit)");
        }
    }

    //This method will match typed text such as "protective gear" to PROTECTIVE_GEAR
    private EquipmentType findEquipmentType(String text) {
        String clean = text.trim().toUpperCase().replace(' ', '_');
        for (EquipmentType type : EquipmentType.values()) {
            if (type.name().equals(clean)) { return type; }
        }
        return null;
    }

    //This method will turn PROTECTIVE_GEAR into "protective gear"
    private String toDisplayName(EquipmentType type) {
        return type.name().toLowerCase().replace('_', ' ');
    }

    //This method will tell the user that the task was cancelled
    private void printCancelled() {
        ui.printInfo("Cancelled. Nothing was submitted.");
    }
}