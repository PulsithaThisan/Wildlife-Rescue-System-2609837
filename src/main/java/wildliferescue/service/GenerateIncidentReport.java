package wildliferescue.service;

//Importing the relavent codes and libraries
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import wildliferescue.exception.ReportGenerationException;
import wildliferescue.model.RescueIncident;

public class GenerateIncidentReport {

    private final IncidentManager incidentManager;

    //Created a constructor to pass the incident manager
    public GenerateIncidentReport (IncidentManager incidentManager) {
        this.incidentManager = incidentManager;
    }

    //This method will allow the user to generate a report of the recorded incidents
    public boolean generateReport () throws ReportGenerationException, IOException{
        //Create a string object
        StringBuilder sb = new StringBuilder();

        //Obtain the current time and date and format it
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        //Append the first line into the string
        sb.append("Time Stamp - ").append(now.format(formatter)).append("\n\n");

        //Collect the incident data and sort them
        List<RescueIncident> incidents = incidentManager.getAllIncidents();
        List<RescueIncident> completed = new ArrayList<>();
        List<RescueIncident> pending = new ArrayList<>();
        List<RescueIncident> assigned = new ArrayList<>();
        List<RescueIncident> canceled = new ArrayList<>();

        for (RescueIncident i : incidents) {
            switch (i.getStatus()) {
                case COMPLETED -> completed.add(i);
                case PENDING_ASSIGNMENT -> pending.add(i);
                case ASSIGNED -> assigned.add(i);
                case CANCELED -> canceled.add(i);
            }
        }

        //Append the list into the string
        sb.append(createPendingString(pending));
        sb.append(createCompletedString(completed));
        sb.append(createCanceledString(canceled));
        sb.append(createAssignedString(assigned));

        DateTimeFormatter fileNameFormatter = DateTimeFormatter.ofPattern("yyyy_MM_dd_HH_mm");

        Path customPath = Path.of("reports", now.format(fileNameFormatter) + "_report.txt");
        Files.createDirectories(customPath.getParent());

        try (BufferedWriter writer = Files.newBufferedWriter(customPath)) {
            writer.write(sb.toString());
        }

        return true;
    }

    //This method will create a string for all completed incidents
    private String createCompletedString(List<RescueIncident> incidents) {
        return createIncidentSection("Completed incidents", incidents);
    }

    //This method will create a string for all pending incidents
    private String createPendingString(List<RescueIncident> incidents) {
        return createIncidentSection("Pending incidents", incidents);
    }

    //This method will create a string for all assigned incidents
    private String createAssignedString(List<RescueIncident> incidents) {
        return createIncidentSection("Assigned incidents", incidents);
    }

    //This method will create a string for all canceled incidents
    private String createCanceledString(List<RescueIncident> incidents) {
        return createIncidentSection("Canceled incidents", incidents);
    }

    //This method will format a list of incidents into a table
    private String createIncidentSection(String title, List<RescueIncident> incidents) {
        List<String> headers = List.of(
                "Incident ID", "Animal", "Condition", "Location", "Risk", "Animals",
                "Immediate Danger", "Required Equipment", "Reporter", "Status", "Priority",
                "Priority Score", "Assigned Team", "Required Skills");
        List<List<String>> rows = new ArrayList<>();

        //Loop through each incident and add its details to the table
        for (RescueIncident incident : incidents) {
            //Collect the reporter details for the table
            String reporter = incident.getReporter() == null
                    ? "N/A"
                    : incident.getReporter().getName() + " (" + incident.getReporter().getRoleDescription()
                            + "; " + incident.getReporter().getPhone()
                            + "; " + incident.getReporter().getEmail() + ")";

            rows.add(List.of(
                    tableValue(incident.getIncidentID()),
                    tableValue(incident.getAnimal()),
                    tableValue(incident.getCondition()),
                    tableValue(incident.getLocation()),
                    tableValue(incident.getRisk()),
                    tableValue(incident.getNoOfAnimals()),
                    tableValue(incident.getImmediateDanger()),
                    tableValue(incident.getRequiredEquipment().stream()
                            .map(Object::toString).sorted().collect(Collectors.joining(", "))),
                    tableValue(reporter),
                    tableValue(incident.getStatus()),
                    tableValue(incident.getPriorityLevel()),
                    tableValue(incident.getPriorityScore()),
                    tableValue(incident.getRescueTeam()),
                    tableValue(incident.getRequiredSkills().stream()
                            .sorted().collect(Collectors.joining(", ")))));
        }

        return "## " + title + "\n\n" + formatTable(headers, rows) + "\n";
    }

    private String formatTable(List<String> headers, List<List<String>> rows) {
        List<Integer> widths = new ArrayList<>();
        for (int column = 0; column < headers.size(); column++) {
            int width = headers.get(column).length();
            for (List<String> row : rows) {
                width = Math.max(width, row.get(column).length());
            }
            widths.add(width);
        }

        StringBuilder table = new StringBuilder();
        appendTableRow(table, headers, widths, false);

        List<String> separators = new ArrayList<>();
        for (int column = 0; column < widths.size(); column++) {
            int width = widths.get(column);
            String dashes = "-".repeat(width - 1);
            separators.add(column == 5 || column == 11 ? dashes + ":" : ":" + dashes);
        }
        appendTableRow(table, separators, widths, false);

        for (List<String> row : rows) {
            appendTableRow(table, row, widths, true);
        }
        return table.toString();
    }

    private void appendTableRow(StringBuilder table, List<String> values, List<Integer> widths,
            boolean rightAlignNumericColumns) {
        table.append("|");
        for (int column = 0; column < values.size(); column++) {
            String value = values.get(column);
            int padding = widths.get(column) - value.length();
            boolean rightAligned = rightAlignNumericColumns && (column == 5 || column == 11);
            table.append(" ");
            if (rightAligned) {
                table.append(" ".repeat(padding)).append(value);
            } else {
                table.append(value).append(" ".repeat(padding));
            }
            table.append(" |");
        }
        table.append("\n");
    }

    //This method will format values so they can be displayed safely in the table
    private String tableValue(Object value) {
        if (value == null) {
            return "N/A";
        }

        String formattedValue = value.toString()
                .replace("\\", "\\\\")
                .replace("|", "\\|")
                .replace("\r", " ")
                .replace("\n", " ");
        return formattedValue.isBlank() ? "N/A" : formattedValue;
    }
}
