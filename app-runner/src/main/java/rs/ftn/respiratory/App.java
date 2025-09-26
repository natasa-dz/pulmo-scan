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
            System.err.println("Nije pronađena sesija 'respiratoryKS'. Proveri kmodule.xml.");
            return;
        }

        // ======== POSTOJEĆI KOD ========
        // Forward chaining
        Patient pForward = new Patient("F1", "Alice Forward", 22);
        pForward.addSymptom("shortness of breath");
        pForward.addSymptom("chest tightness");
        pForward.addSymptom("wheezing");
        pForward.addSymptom("periodic symptoms");
        pForward.addSymptom("worse at night");
        pForward.addSymptom("family allergy history");
        kSession.insert(pForward);

        // Backward chaining
        Patient pBackward1 = new Patient("B1", "Bob Backward", 30);
        pBackward1.addSymptom("runny nose");
        pBackward1.addSymptom("sneezing");
        pBackward1.addSymptom("itchy eyes");
        pBackward1.addSymptom("seasonal occurrence");
        pBackward1.addSymptom("pollen exposure");
        kSession.insert(pBackward1);

        Patient pBackward2 = new Patient("B2", "Clara Backward", 25);
        pBackward2.addSymptom("shortness of breath");
        pBackward2.addSymptom("chest tightness");
        pBackward2.addSymptom("wheezing");
        pBackward2.addSymptom("periodic symptoms");
        pBackward2.addSymptom("worse at night");
        pBackward2.addSymptom("family allergy history");
        kSession.insert(pBackward2);

        // CEP events
        Symptom s1 = new Symptom("dry cough", "Persistent cough", 0.0, "moderate");
        s1.setTimestamp(Date.from(Instant.now().minusSeconds(60 * 60 * 24 * 30)));
        Symptom s2 = new Symptom("dry cough", "Persistent cough", 0.0, "moderate");
        s2.setTimestamp(Date.from(Instant.now().minusSeconds(60 * 60 * 24 * 10)));
        Symptom s3 = new Symptom("pollen exposure", "High pollen count", null, "high");
        s3.setTimestamp(Date.from(Instant.now()));

        kSession.insert(s1);
        kSession.insert(s2);
        kSession.insert(s3);
        kSession.insert(new Symptom("asthma-like symptoms", "Breathing problems", null, "moderate"));
        kSession.insert(new Symptom("symptoms worsen", "Noticed worse symptoms", null, "mild"));
        // ======== KRAJ POSTOJEĆEG ========


        // ======== MOJ KOD =======
        // Forward - Chronic cough chain
        Patient pForward2 = new Patient("F2", "Mark Chronic", 40);
        pForward2.addSymptom("dry cough");
        pForward2.addSymptom("mild wheezing");
        pForward2.addSymptom("cough >8 weeks");
        pForward2.addSymptom("family allergy history");
        kSession.insert(pForward2);

        // Backward - Severe allergy chain
        Patient pBackward3 = new Patient("B3", "Nina Allergy", 28);
        pBackward3.addSymptom("runny nose");
        pBackward3.addSymptom("itchy eyes");
        pBackward3.addSymptom("watery eyes");
        pBackward3.addSymptom("seasonal occurrence");
        pBackward3.addSymptom("pollen exposure");
        kSession.insert(pBackward3);

        // CEP - Chronic cough events
        Symptom ce1 = new Symptom("dry cough", "Repeated cough", 0.0, "moderate");
        ce1.setTimestamp(Date.from(Instant.now().minusSeconds(60 * 60)));
        Symptom ce2 = new Symptom("dry cough", "Repeated cough", 0.0, "moderate");
        ce2.setTimestamp(Date.from(Instant.now().minusSeconds(60 * 30)));
        Symptom ce3 = new Symptom("dry cough", "Repeated cough", 0.0, "moderate");
        ce3.setTimestamp(Date.from(Instant.now().minusSeconds(60 * 10)));
        Symptom ce4 = new Symptom("wheezing", "Breathing problem", 0.0, "moderate");
        ce4.setTimestamp(Date.from(Instant.now()));
        Symptom ce5 = new Symptom("family allergy history", "Genetic risk", null, "high");
        ce5.setTimestamp(Date.from(Instant.now()));

        kSession.insert(ce1);
        kSession.insert(ce2);
        kSession.insert(ce3);
        kSession.insert(ce4);
        kSession.insert(ce5);
        // ======== KRAJ  ========

        int fired = kSession.fireAllRules();
        System.out.println(">>> Forward fired rules: " + fired);

        // Backward queries
        checkQuery(kSession, "confirmedAllergicRhinitis", pBackward1);
        checkQuery(kSession, "hasAsthma", pBackward2);
        checkQuery(kSession, "severeAllergyStage3", pBackward3);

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
