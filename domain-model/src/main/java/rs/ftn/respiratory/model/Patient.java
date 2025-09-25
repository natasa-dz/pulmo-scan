package rs.ftn.respiratory.model;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class Patient {
    private String id;
    private String name;
    private int age;
    private int symptomDuration;   // in days
    private Set<String> symptoms = new HashSet<>();
    private Map<String, Double> labResults = new HashMap<>();

    public Patient() {}

    public Patient(String id, String name, int age) {
        this.id = id;
        this.name = name;
        this.age = age;
    }

    // --- getters/setters ---
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public int getSymptomDuration() { return symptomDuration; }
    public void setSymptomDuration(int symptomDuration) { this.symptomDuration = symptomDuration; }

    public Set<String> getSymptoms() { return symptoms; }
    public void setSymptoms(Set<String> symptoms) { this.symptoms = symptoms; }

    public Map<String, Double> getLabResults() { return labResults; }
    public void setLabResults(Map<String, Double> labResults) { this.labResults = labResults; }

    public void addSymptom(String s) {
        if (s != null) {
            symptoms.add(s.trim().toLowerCase());
        }
    }
    public boolean hasSymptom(String s) {
        return symptoms.contains(s.trim().toLowerCase());
    }
    public void addLabResult(String test, Double value) {
        labResults.put(test, value);
    }
    public Double getLabResult(String test) {
        return labResults.get(test);
    }

    @Override
    public String toString() {
        return "Patient{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", age=" + age +
                ", symptomDuration=" + symptomDuration +
                ", symptoms=" + symptoms +
                ", labResults=" + labResults +
                '}';
    }
}
