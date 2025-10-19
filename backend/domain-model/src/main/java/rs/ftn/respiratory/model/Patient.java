package rs.ftn.respiratory.model;

import java.util.ArrayList; // Uvezeno za kreiranje nove liste u getteru
import java.util.HashMap;
import java.util.HashSet;
import java.util.List; // Uvezeno
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class Patient {
    private String id;
    private String name;
    private int age;
    private int symptomDuration;
    private Set<String> symptoms = new HashSet<>();
    private Map<String, Double> labResults = new HashMap<>();

    // NOVO POLJE: Simptomi za koje je eksplicitno rečeno NE.
    private Set<String> negatedSymptoms = new HashSet<>();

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

    // Simptomi (DA)
    public Set<String> getSymptoms() { return symptoms; }
    public void setSymptoms(Set<String> symptoms) {
        this.symptoms = symptoms.stream()
                .map(String::toLowerCase)
                .collect(Collectors.toSet());
    }

    // NOVO: Negirani simptomi (NE)
    // Getter vraća Set, ali je poželjno da seteri primaju Set ili List
    public Set<String> getNegatedSymptoms() { return negatedSymptoms; }
    public void setNegatedSymptoms(Set<String> negatedSymptoms) {
        this.negatedSymptoms = negatedSymptoms.stream()
                .map(String::toLowerCase)
                .collect(Collectors.toSet());
    }

    public void addSymptom(String s) {
        if (s != null) {
            String lowerS = s.trim().toLowerCase();
            symptoms.add(lowerS);
            // Opciono: Uklonimo ga iz negiranih ako je dodato u potvrđene
            negatedSymptoms.remove(lowerS);
        }
    }

    // OVA METODA JE KLJUČNA ZA BACKWARD CHAINING
    public boolean hasSymptom(String s) {
        return symptoms.contains(s.trim().toLowerCase());
    }

    public Map<String, Double> getLabResults() { return labResults; }
    public void setLabResults(Map<String, Double> labResults) { this.labResults = labResults; }

    public void addLabResult(String test, Double value) {
        labResults.put(test, value);
    }
    public Double getLabResult(String test) {
        return labResults.get(test);
    }

    private Map<String, Integer> symptomDurations = new HashMap<>();
    private Map<String, Double> symptomValues = new HashMap<>();
    private double crpValue;

    public void setSymptomDuration(String symptom, int duration) {
        this.symptomDurations.put(symptom, duration);
    }
    public int symptomDuration(String symptom) {
        return this.symptomDurations.getOrDefault(symptom, 0);
    }

    public void setSymptomValue(String symptom, double value) {
        this.symptomValues.put(symptom, value);
    }
    public double symptomValue(String symptom) {
        return this.symptomValues.getOrDefault(symptom, 0.0);
    }

    public double getCrpValue() {
        return crpValue;
    }

    public void setCrpValue(double crpValue) {
        this.crpValue = crpValue;
    }

    @Override
    public String toString() {
        return "Patient{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", age=" + age +
                ", symptomDuration=" + symptomDuration +
                ", symptoms=" + symptoms +
                ", negatedSymptoms=" + negatedSymptoms + // DODATO
                ", labResults=" + labResults +
                '}';
    }
}