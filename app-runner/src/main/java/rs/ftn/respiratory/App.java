package rs.ftn.respiratory;

import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieSession;
import org.kie.api.KieServices;
import org.kie.api.builder.ReleaseId;
import org.kie.api.builder.KieScanner;

import org.kie.api.runtime.rule.QueryResults;
import org.kie.api.runtime.rule.QueryResultsRow;
import rs.ftn.respiratory.model.Patient;
import rs.ftn.respiratory.model.Symptom;

import java.time.Instant;
import java.util.Date;

public class App {
    public static void main(String[] args) {
        KieServices ks = KieServices.Factory.get();

        ReleaseId releaseId = ks.newReleaseId(
                "rs.ftn.respiratory", "rules-kjar", "1.0-SNAPSHOT");

        KieContainer kContainer = ks.newKieContainer(releaseId);

        KieScanner kScanner = ks.newKieScanner(kContainer);
        kScanner.start(5000);

        KieSession kSession = kContainer.newKieSession("respiratoryKS");

        if (kSession == null) {
            System.err.println("❌ Nije pronađena sesija 'respiratoryKS'. Proveri kmodule.xml.");
            return;
        }
        // ---------------------------
        // Forward chaining
        // ---------------------------
        Patient pForward = new Patient("F1", "Alice Forward", 22);
        pForward.addSymptom("shortness of breath");
        pForward.addSymptom("chest tightness");
        pForward.addSymptom("wheezing");
        pForward.addSymptom("periodic symptoms");
        pForward.addSymptom("worse at night");
        pForward.addSymptom("family allergy history");
        kSession.insert(pForward);

        // ---------------------------
        // Backward chaining
        // ---------------------------
        Patient pBackward1 = new Patient("B1", "Bob Backward", 30);
        pBackward1.addSymptom("runny nose");
        pBackward1.addSymptom("sneezing");
        pBackward1.addSymptom("itchy eyes");
        pBackward1.addSymptom("seasonal occurrence");
        pBackward1.addSymptom("pollen exposure");
        // nema fever, nema fatigue
        kSession.insert(pBackward1);

        Patient pBackward2 = new Patient("B2", "Clara Backward", 25);
        pBackward2.addSymptom("shortness of breath");
        pBackward2.addSymptom("chest tightness");
        pBackward2.addSymptom("wheezing");
        pBackward2.addSymptom("periodic symptoms");
        pBackward2.addSymptom("worse at night");
        pBackward2.addSymptom("family allergy history");
        kSession.insert(pBackward2);

        // ---------------------------
        // CEP events
        // ---------------------------
        Symptom s1 = new Symptom("dry cough", "Persistent cough", 0.0, "moderate");
        s1.setTimestamp(Date.from(Instant.now().minusSeconds(60 * 60 * 24 * 30))); // pre mesec dana
        Symptom s2 = new Symptom("dry cough", "Persistent cough", 0.0, "moderate");
        s2.setTimestamp(Date.from(Instant.now().minusSeconds(60 * 60 * 24 * 10))); // pre 10 dana
        Symptom s3 = new Symptom("pollen exposure", "High pollen count", null, "high");
        s3.setTimestamp(Date.from(Instant.now()));

        kSession.insert(s1);
        kSession.insert(s2);
        kSession.insert(s3);
        kSession.insert(new Symptom("asthma-like symptoms", "Breathing problems", null, "moderate"));
        kSession.insert(new Symptom("symptoms worsen", "Noticed worse symptoms", null, "mild"));

        // ---------------------------
        // Fire forward rules
        // ---------------------------
        int fired = kSession.fireAllRules();
        System.out.println(">>> Forward fired rules: " + fired);

        // ---------------------------
        // Run backward queries
        // ---------------------------
        checkQuery(kSession, "confirmedAllergicRhinitis", pBackward1);
        checkQuery(kSession, "hasAsthma", pBackward2);

        // ---------------------------
        // CEP rules will be fired automatically in fireAllRules() above,
        // since inserted Symptom events are marked as @role(event).
        // ---------------------------

        kSession.dispose();
    }

    private static void checkQuery(KieSession kSession, String queryName, Patient patient) {
        QueryResults results = kSession.getQueryResults(queryName, patient);
        if (!results.toList().isEmpty()) {
            for (QueryResultsRow row : results) {
                Patient matched = (Patient) row.get("$p");
                System.out.println("Backward: Patient " + matched.getId() +
                        " satisfies query '" + queryName + "'");
            }
        } else {
            System.out.println("Backward: Patient " + patient.getId() +
                    " does NOT satisfy query '" + queryName + "'");
        }
    }
}
