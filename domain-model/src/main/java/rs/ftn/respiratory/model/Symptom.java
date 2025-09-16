package rs.ftn.respiratory.model;

import java.time.Instant;
import java.util.Date;
import org.kie.api.definition.type.Role;
import org.kie.api.definition.type.Timestamp;

import static org.kie.api.definition.type.Role.Type;

@Role(Type.EVENT)
@Timestamp("timestamp")

public class Symptom {
    private String name;
    private String description;
    private Double value;        // e.g. temperature = 38.5
    private Date timestamp;   // time when recorded
    private String severity;     // e.g. mild, moderate, severe

    public Symptom() {
        this.timestamp = Date.from(Instant.now());
    }

    public Symptom(String name, String description, Double value, String severity) {
        this.name = name;
        this.description = description;
        this.value = value;
        this.severity = severity;
        this.timestamp = Date.from(Instant.now());
    }

    // --- getters/setters ---
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Double getValue() { return value; }
    public void setValue(Double value) { this.value = value; }

    public Date getTimestamp() { return timestamp; }
    public void setTimestamp(Date timestamp) { this.timestamp = timestamp; }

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
