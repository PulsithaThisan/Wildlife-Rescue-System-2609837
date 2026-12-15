package wildliferescue.ui;

//Importing the relevant java libraries
import java.util.ArrayList;
import java.util.HashSet;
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

//This class holds all the functions a reporter is able to do
//If the user enters 0 the current task is cancelled and the user is sent back to the menu
public class ReporterMenu {

    //Initializing the variables
    private final IncidentManager incidentManager;
    private final ConcurrentProcessor concurrentProcessor;

    //Constructor for the reporter menu
    public ReporterMenu(IncidentManager incidentManager, ConcurrentProcessor concurrentProcessor) {
        this.incidentManager = incidentManager;
        this.concurrentProcessor = concurrentProcessor;
    }

    //This method will display the reporter menu
    public void start() {
        while (true) {
            System.out.println("\n------------------ REPORTER ------------------");
            System.out.println("1. Report an incident");
            System.out.println("2. Report multiple incidents");
            System.out.println("0. Back");
            int choice = ConsoleUI.readNumber("\nSelect an option: ", 1, 2);

            switch (choice) {
                case 1 -> reportIncident();
                case 2 -> reportMultipleIncidents();
                case 0 -> { return; }
            }
            ConsoleUI.pause();
        }
    }

    //This method will allow the reporter to report an incident
    private void reportIncident() {
        System.out.println("\n----- Report an incident (enter 0 at any time to exit) -----");

        //Obtain the incident details and the reporter details
        ReportDetails details = readIncidentDetails();
        if (details == null) {
            System.out.println("Cancelled. Nothing was submitted.");
            return;
        }
        Reporter reporter = readReporter();
        if (reporter == null) {
            System.out.println("Cancelled. Nothing was submitted.");
            return;
        }

        //Report the incident
        try {
            incidentManager.reportIncident(details.animal(), details.condition(), details.location(), details.risk(),
                    details.noOfAnimals(), details.immediateDanger(), details.equipment(), reporter);
            System.out.println("Report submitted.");
        } catch (RescueSystemException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    //This method will allow the reporter to report multiple incidents which are processed at the same time
    private void reportMultipleIncidents() {
        System.out.println("\n----- Report multiple incidents (enter 0 at any time to exit) -----");

        //Obtain the incidents one by one without processing them
        List<ReportDetails> incidents = new ArrayList<>();
        while (true) {
            System.out.println("\nIncident " + (incidents.size() + 1));
            ReportDetails details = readIncidentDetails();
            if (details == null) {
                System.out.println("Cancelled. Nothing was submitted.");
                return;
            }
            incidents.add(details);

            String another = ConsoleUI.readYesNo("Add another incident? (Y/N): ");
            if (another.equals("0")) {
                System.out.println("Cancelled. Nothing was submitted.");
                return;
            }
            if (another.equals("N")) { break; }
        }

        //Obtain the reporter details once and add them to every incident
        Reporter reporter = readReporter();
        if (reporter == null) {
            System.out.println("Cancelled. Nothing was submitted.");
            return;
        }
        List<ReportDetails> reports = new ArrayList<>();
        for (ReportDetails d : incidents) {
            reports.add(new ReportDetails(d.animal(), d.condition(), d.location(), d.risk(),
                    d.noOfAnimals(), d.immediateDanger(), d.equipment(), reporter));
        }

        //Process all the reports at the same time using the concurrent processor
        try {
            List<RescueIncident> reported = concurrentProcessor.processReports(reports);
            System.out.println(reported.size() + " of " + reports.size() + " reports submitted.");
        } catch (InterruptedException e) {
            System.out.println("Error: The reports could not be processed.");
        }
    }

    //This method will obtain the details of an incident and validate each value when it is entered
    //Returns null if the user entered 0
    private ReportDetails readIncidentDetails() {
        //Animal type (validated using the animal type enum)
        AnimalType animal;
        while (true) {
            String input = ConsoleUI.readLine("Animal type (BIRD / MAMMAL / REPTILE): ");
            if (input.equals("0")) { return null; }
            try {
                animal = AnimalType.validateType(input);
                break;
            } catch (InvalidAnimalTypeException e) {
                System.out.println(e.getMessage() + "\n");
            }
        }

        //Animal condition
        AnimalCondition[] conditions = AnimalCondition.values();
        System.out.println("Animal condition:");
        for (int i = 0; i < conditions.length; i++) {
            System.out.println("  " + (i + 1) + ". " + conditions[i]);
        }
        int conditionChoice = ConsoleUI.readNumber("Choice: ", 1, conditions.length);
        if (conditionChoice == 0) { return null; }

        //Location
        String location = ConsoleUI.readText("Approximate location: ", null, "Location is required.");
        if (location == null) { return null; }

        //Location risk level
        RiskLevel[] risks = RiskLevel.values();
        System.out.println("Location risk level:");
        for (int i = 0; i < risks.length; i++) {
            System.out.println("  " + (i + 1) + ". " + risks[i]);
        }
        int riskChoice = ConsoleUI.readNumber("Choice: ", 1, risks.length);
        if (riskChoice == 0) { return null; }

        //Number of animals
        int noOfAnimals = ConsoleUI.readNumber("Number of animals involved: ", 1, 1000);
        if (noOfAnimals == 0) { return null; }

        //Immediate danger
        String danger = ConsoleUI.readYesNo("Are the animals in immediate danger? (Y/N): ");
        if (danger.equals("0")) { return null; }

        //Special requirements (equipment needed)
        EquipmentType[] types = EquipmentType.values();
        System.out.println("Special requirements:");
        for (int i = 0; i < types.length; i++) {
            System.out.println("  " + (i + 1) + ". " + types[i]);
        }
        List<Integer> picked = ConsoleUI.readNumberList("Enter numbers separated by commas (press Enter for none): ",
                types.length, true);
        if (picked == null) { return null; }
        Set<EquipmentType> equipment = new HashSet<>();
        for (int number : picked) {
            equipment.add(types[number - 1]);
        }

        return new ReportDetails(animal, conditions[conditionChoice - 1], location, risks[riskChoice - 1],
                noOfAnimals, danger.equals("Y"), equipment, null);
    }

    //This method will obtain the reporter details and create the reporter object
    //Returns null if the user entered 0
    private Reporter readReporter() {
        System.out.println("\nYour contact details:");

        String name = ConsoleUI.readText("Name: ", "[a-zA-Z\\s]+", "Name must contain only letters.");
        if (name == null) { return null; }

        String phone = ConsoleUI.readText("Phone (07XXXXXXXX): ", "^07[01245678]\\d{7}$", "Enter a valid phone number (Eg - 0771234567).");
        if (phone == null) { return null; }

        String email = ConsoleUI.readText("Email: ", "^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$", "Enter a valid email (Eg - name@example.com).");
        if (email == null) { return null; }

        String isStaff = ConsoleUI.readYesNo("Are you a staff member of Urban Wildlife Rescue? (Y/N): ");
        if (isStaff.equals("0")) { return null; }

        return new Reporter(name, phone, email, isStaff.equals("Y"));
    }
}