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
// DODAJEMO STATIČKI IMPORT ZA Map.entry
import static java.util.Map.entry;


@RestController
@RequestMapping("/backward")
@CrossOrigin("http://localhost:4200")
public class BackwardController {

    private final KieContainer kieContainer;

    // KORIGOVANO: Korišćenje Map.ofEntries umesto Map.of zbog ograničenja argumenata
    private static final Map<String, String> SYMPTOM_MAP = Map.ofEntries(
            // Simptomi za Astmu (A)
            entry("ShortnessOfBreath", "shortness of breath"),
            entry("ChestTightness", "chest tightness"),
            entry("Wheezing", "wheezing"),
            entry("PeriodicSymptoms", "periodic symptoms"),
            entry("WorseAtNight", "worse at night"),
            entry("FamilyAllergyHistory", "family allergy history"),

            // Simptomi za Rinitis (B)
            entry("RunnyNose", "runny nose"),
            entry("Sneezing", "sneezing"),
            entry("ItchyEyes", "itchy eyes"),
            entry("SeasonalOccurrence", "seasonal occurrence"),
            entry("PollenExposure", "pollen exposure"),

            // Simptomi za Hroničnu Astmu (C)
            entry("DryCough", "dry cough"),
            entry("MildWheezing", "mild wheezing"),
            entry("CoughLongerThan8Weeks", "cough >8 weeks")
    );

    // KORIGOVANO: Korišćenje Map.ofEntries umesto Map.of
    private static final Map<String, String> SYMPTOM_QUESTIONS = Map.ofEntries(
            entry("ShortnessOfBreath", "Da li pacijent oseća kratak dah?"),
            entry("ChestTightness", "Da li pacijent oseća stezanje u grudima?"),
            entry("Wheezing", "Da li pacijent ima pištanje u grudima?"),
            entry("PeriodicSymptoms", "Da li su simptomi povremeni/periodični?"),
            entry("WorseAtNight", "Da li su simptomi gori noću?"),
            entry("FamilyAllergyHistory", "Da li postoji porodična istorija alergija?"),

            entry("RunnyNose", "Da li pacijentu curi nos?"),
            entry("Sneezing", "Da li pacijent kija?"),
            entry("ItchyEyes", "Da li pacijent ima svrab u očima?"),
            entry("SeasonalOccurrence", "Da li se simptomi javljaju sezonski?"),
            entry("PollenExposure", "Da li je pacijent izložen polenu?"),

            entry("DryCough", "Da li pacijent ima suv kašalj?"),
            entry("MildWheezing", "Da li pacijent ima blago pištanje u grudima?"),
            entry("CoughLongerThan8Weeks", "Da li kašalj traje duže od 8 nedelja?")
    );

    public BackwardController(KieContainer kieContainer) {
        this.kieContainer = kieContainer;
    }

    /**
     * Endpoint za interaktivni Backward Chaining.
     */
    @PostMapping("/next_step/{targetHypothesis}")
    public Map<String, Object> nextStep(
            @RequestBody Patient patient,
            @PathVariable String targetHypothesis) {

        KieSession kSession = kieContainer.newKieSession("respiratoryKS");
        kSession.insert(patient);
        kSession.fireAllRules();

        // 1. Proveravamo da li je hipoteza već potvrđena (KRAJ)
        List<Finding> confirmed = kSession.getObjects(o ->
                        o instanceof Finding && ((Finding) o).getType().equals(targetHypothesis) && ((Finding) o).isConfirmed())
                .stream().map(f -> (Finding) f).collect(Collectors.toList());

        if (!confirmed.isEmpty()) {
            kSession.dispose();
            return Map.of("status", "DIAGNOSIS_CONFIRMED", "findings", confirmed);
        }

        // 2. Tražimo sledeći nepoznati bazni uslov (simptom)
        String nextSymptomHypothesisCode = getNextRequiredSymptom(patient, targetHypothesis);

        kSession.dispose();

        if (nextSymptomHypothesisCode != null) {
            // Vraćamo sledeće pitanje
            return Map.of(
                    "status", "ASK_QUESTION",
                    "question", SYMPTOM_QUESTIONS.get(nextSymptomHypothesisCode),
                    "symptomCodeForPatient", SYMPTOM_MAP.get(nextSymptomHypothesisCode)
            );
        } else {

            return Map.of("status", "DIAGNOSIS_REJECTED", "message", "Nema dovoljno dokaza za hipotezu: " + targetHypothesis + " (Svi direktno proverljivi simptomi su ispitani).");
        }
    }

    /**
     * Pronalazi sledeći neispitani bazni dokaz (symptom leaf) potreban za dokazivanje ciljne hipoteze.
     */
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
                    "SeasonalOccurrence", "PollenExposure"
            );
        } else if (hypothesis.equals("ChronicAsthmaPattern")) {
            requiredBaseSymptoms = Set.of(
                    "DryCough", "MildWheezing",
                    "CoughLongerThan8Weeks", "FamilyAllergyHistory"
            );
        } else {
            return null;
        }

        for (String code : requiredBaseSymptoms) {
            String symptomName = SYMPTOM_MAP.get(code);

            // Provera da li je simptom unet u pacijentu (koristi toLowerCase jer je u mapi mala slova)
            if (symptomName != null && !patient.getSymptoms().contains(symptomName.toLowerCase())) {
                return code;
            }
        }

        return null;
    }
}