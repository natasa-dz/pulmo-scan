package rs.ftn.respiratory.model;

import java.util.ArrayList;
import java.util.List;

public class Diagnosis {
    private String name;
    private double probability;   // 0.0 – 1.0
    private List<String> recommendedActions = new ArrayList<>();
    private String notes;

    public Diagnosis() {}

    public Diagnosis(String name, double probability) {
        this.name = name;
        this.probability = probability;
    }

    // --- getters/setters ---
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getProbability() { return probability; }
    public void setProbability(double probability) { this.probability = probability; }

    public List<String> getRecommendedActions() { return recommendedActions; }
    public void setRecommendedActions(List<String> recommendedActions) { this.recommendedActions = recommendedActions; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    // --- helper methods ---
    public void addRecommendedAction(String action) {
        recommendedActions.add(action);
    }

    @Override
    public String toString() {
        return "Diagnosis{" +
                "name='" + name + '\'' +
                ", probability=" + (probability * 100) + "%" +
                ", recommendedActions=" + recommendedActions +
                ", notes='" + notes + '\'' +
                '}';
    }
}
