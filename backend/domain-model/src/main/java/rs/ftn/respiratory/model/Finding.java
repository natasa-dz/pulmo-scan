package rs.ftn.respiratory.model;

import java.io.Serializable;

public class Finding implements Serializable {

    private String type;
    private Patient patient;
    private boolean finalDiagnosis = false;

    public Finding() {
    }

    public Finding(String type, Patient patient) {
        this.type = type;
        this.patient = patient;
    }

    public Finding(String type, Patient patient, boolean finalDiagnosis) {
        this.type = type;
        this.patient = patient;
        this.finalDiagnosis = finalDiagnosis;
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

    public boolean isFinalDiagnosis() {
        return finalDiagnosis;
    }

    public void setFinalDiagnosis(boolean finalDiagnosis) {
        this.finalDiagnosis = finalDiagnosis;
    }

    // OVA METODA JE KLJUČNA ZA BACKWARD CHAINING
    public boolean isConfirmed() {
        return finalDiagnosis;
    }

    @Override
    public String toString() {
        return "Finding{" +
                "type='" + type + '\'' +
                ", patient=" + (patient != null ? patient.getName() : "null") +
                ", finalDiagnosis=" + finalDiagnosis +
                '}';
    }
}