package rs.ftn.respiratory.model;

import java.time.Instant;

public class Symptom {
    private String name;
    private String description;
    private Double value;        // e.g. temperature = 38.5
    private Instant timestamp;   // time when recorded
    private String severity;     // e.g. mild, moderate, severe

    public Symptom() {
        this.timestamp = Instant.now();
    }

    public Symptom(String name, String description, Double value, String severity) {
        this.name = name;
        this.description = description;
        this.value = value;
        this.severity = severity;
        this.timestamp = Instant.now();
    }

    // --- getters/setters ---
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Double getValue() { return value; }
    public void setValue(Double value) { this.value = value; }

    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }

    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }

    @Override
    public String toString() {
        return "Symptom{" +
                "name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", value=" + value +
                ", severity='" + severity + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }
}
