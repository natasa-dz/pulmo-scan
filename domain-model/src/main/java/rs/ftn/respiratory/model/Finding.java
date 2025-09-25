package rs.ftn.respiratory.model;

import java.io.Serializable;

public class Finding implements Serializable {

    private String type;
    private Patient patient;

    public Finding() {
    }

    public Finding(String type, Patient patient) {
        this.type = type;
        this.patient = patient;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Patient getPatient() {
        return patient;
    }

    public void setPatient(Patient patient) {
        this.patient = patient;
    }

    @Override
    public String toString() {
        return "Finding{" +
                "type='" + type + '\'' +
                ", patient=" + (patient != null ? patient.getName() : "null") +
                '}';
    }
}
