package rs.ftn.respiratory.controller;

import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieSession;
import org.springframework.web.bind.annotation.*;
import rs.ftn.respiratory.model.Finding;
import rs.ftn.respiratory.model.Patient;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import static java.util.Map.entry;


@RestController
@RequestMapping("/backward")
@CrossOrigin("http://localhost:4200")
public class BackwardController {

    private final KieContainer kieContainer;

    public static final Map<String, String> SYMPTOM_MAP = Map.ofEntries(
            entry("ShortnessOfBreath", "shortness of breath"),
            entry("ChestTightness", "chest tightness"),
            entry("Wheezing", "wheezing"),
            entry("PeriodicSymptoms", "periodic symptoms"),
            entry("WorseAtNight", "worse at night"),
            entry("FamilyAllergyHistory", "family allergy history"),

            entry("RunnyNose", "runny nose"),
            entry("Sneezing", "sneezing"),
            entry("ItchyEyes", "itchy eyes"),
            entry("SeasonalOccurrence", "seasonal occurrence"),
            entry("PollenExposure", "pollen exposure"),

            entry("DryCough", "dry cough"),
            entry("MildWheezing", "mild wheezing"),
            entry("CoughLongerThan8Weeks", "cough >8 weeks"),

            entry("fever", "fever"),
            entry("fatigue", "fatigue")
    );

    private static final Map<String, String> SYMPTOM_QUESTIONS = Map.ofEntries(
            entry("ShortnessOfBreath", "Does the patient experience shortness of breath?"),
            entry("ChestTightness", "Does the patient feel chest tightness?"),
            entry("Wheezing", "Does the patient have wheezing?"),
            entry("PeriodicSymptoms", "Are the symptoms periodic?"),
            entry("WorseAtNight", "Are the symptoms worse at night?"),
            entry("FamilyAllergyHistory", "Is there a family history of allergies?"),

            entry("RunnyNose", "Does the patient have a runny nose?"),
            entry("Sneezing", "Does the patient sneeze frequently?"),
            entry("ItchyEyes", "Does the patient have itchy eyes?"),
            entry("SeasonalOccurrence", "Do the symptoms occur seasonally?"),
            entry("PollenExposure", "Is the patient exposed to pollen?"),

            entry("DryCough", "Does the patient have a dry cough?"),
            entry("MildWheezing", "Does the patient have mild wheezing?"),
            entry("CoughLongerThan8Weeks", "Does the cough last longer than 8 weeks?"),

            entry("fever", "Does the patient have a fever?"),
            entry("fatigue", "Does the patient feel severe fatigue?")
    );

    public BackwardController(KieContainer kieContainer) {
        this.kieContainer = kieContainer;
    }

    public static boolean safeHasSymptom(Patient patient, String symptomName) {
        if (symptomName == null) return false;

        String target = symptomName.trim().toLowerCase();

        return patient.getSymptoms().stream()
                .anyMatch(s -> s.trim().toLowerCase().equals(target));
    }


    @PostMapping("/next_step/{targetHypothesis}")
    public Map<String, Object> nextStep(
            @RequestBody Patient patient,
            @PathVariable String targetHypothesis) {

        KieSession kSession = kieContainer.newKieSession("respiratoryKS");
        kSession.insert(patient);
        int initialRulesFired = kSession.fireAllRules();
        System.out.println("DEBUG: Initial rules fired: " + initialRulesFired);

        List<Finding> confirmed = kSession.getObjects(o ->
                        o instanceof Finding &&
                                ((Finding) o).getType().equals(targetHypothesis) &&
                                ((Finding) o).isConfirmed())
                .stream().map(f -> (Finding) f).collect(Collectors.toList());

        if (!confirmed.isEmpty()) {
            kSession.dispose();
            return Map.of("status", "DIAGNOSIS_CONFIRMED", "findings", confirmed);
        }

        String nextSymptomHypothesisCode = getNextRequiredSymptom(patient, targetHypothesis);

        if (nextSymptomHypothesisCode != null) {
            kSession.dispose();

            return Map.of(
                    "status", "ASK_QUESTION",
                    "question", SYMPTOM_QUESTIONS.get(nextSymptomHypothesisCode),
                    "symptomCodeForPatient", SYMPTOM_MAP.get(nextSymptomHypothesisCode)
            );
        } else {
            System.out.println("DEBUG: All base symptoms for " + targetHypothesis + " are gathered (confirmed or negated). Rerunning FC for final confirmation.");

            kSession.insert(patient);
            int finalRulesFired = kSession.fireAllRules();

            System.out.println("DEBUG: Final rules fired: " + finalRulesFired);

            confirmed = kSession.getObjects(o ->
                            o instanceof Finding &&
                                    ((Finding) o).getType().equals(targetHypothesis) &&
                                    ((Finding) o).isConfirmed())
                    .stream().map(f -> (Finding) f).collect(Collectors.toList());

            kSession.dispose();

            if (!confirmed.isEmpty()) {
                return Map.of("status", "DIAGNOSIS_CONFIRMED", "findings", confirmed);
            } else {
                // KORIGOVANA USER-FRIENDLY PORUKA
                String rejectionMessage = "The system has checked all available information for " + targetHypothesis + " and determined that the full criteria have not been met. No definitive finding could be confirmed.";
                return Map.of("status", "DIAGNOSIS_REJECTED", "message", rejectionMessage);
            }
        }
    }

    private String getNextRequiredSymptom(Patient patient, String hypothesis) {
        Set<String> requiredBaseSymptoms;

        if (hypothesis.equals("Asthma")) {
            requiredBaseSymptoms = Set.of(
                    "ShortnessOfBreath", "ChestTightness", "Wheezing",
                    "PeriodicSymptoms", "WorseAtNight", "FamilyAllergyHistory"
            );
        } else if (hypothesis.equals("ConfirmedAllergicRhinitis")) {
            requiredBaseSymptoms = Set.of(
                    "RunnyNose", "Sneezing", "ItchyEyes",
                    "SeasonalOccurrence", "PollenExposure",
                    "fever", "fatigue"
            );
        } else if (hypothesis.equals("ChronicAsthmaPattern")) {
            requiredBaseSymptoms = Set.of(
                    "DryCough", "MildWheezing",
                    "CoughLongerThan8Weeks", "FamilyAllergyHistory"
            );
        } else {
            return null;
        }

        Set<String> negatedSymptoms = patient.getNegatedSymptoms();


        for (String code : requiredBaseSymptoms) {
            String symptomName = SYMPTOM_MAP.get(code);
            String symptomNameLower = symptomName != null ? symptomName.toLowerCase() : null;

            if (symptomNameLower != null) {
                boolean isConfirmed = patient.getSymptoms().contains(symptomNameLower);
                boolean isNegated = negatedSymptoms.contains(symptomNameLower);

                if (!isConfirmed && !isNegated) {
                    return code;
                }
            }
        }

        return null;
    }
}