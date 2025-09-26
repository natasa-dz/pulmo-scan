package rs.ftn.respiratory.controller;

import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieSession;
import org.springframework.web.bind.annotation.*;
import rs.ftn.respiratory.model.Finding;
import rs.ftn.respiratory.model.Patient;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;

@RestController
@RequestMapping("/forward")
public class ForwardController {

    private final KieContainer kieContainer;

    public ForwardController(KieContainer kieContainer) {
        this.kieContainer = kieContainer;
    }

    @PostMapping("/asthma")
    public List<Finding> checkAsthma(@RequestBody Patient patient) {
        KieSession kSession = kieContainer.newKieSession("cep-forwardKS");
        kSession.insert(patient);
        kSession.fireAllRules();

        Collection<?> findings = kSession.getObjects(o -> o instanceof Finding);

        List<Finding> finalFindings = findings.stream()
                .map(f -> (Finding) f)
                .filter(f -> List.of(
                        "Asthma",
                        "ConfirmedAllergicRhinitis",
                        "ChronicAsthmaPattern",
                        "AllergicAsthmaSyndrome"
                ).contains(f.getType()))
                // Opcionalno sortiranje po tipu radi konzistentnog prikaza
                .sorted(Comparator.comparing(Finding::getType))
                .toList();

        kSession.dispose();
        return finalFindings;
    }
}
