package wildliferescue.concurrency;

//Importing the relavent codes and libraries
import wildliferescue.model.enums.PriorityLevel;

//A record holds the details of one priority classification
//Records are immutable, so one can be passed safely between threads
public record PriorityResult(String incidentID, int score, PriorityLevel level) {}