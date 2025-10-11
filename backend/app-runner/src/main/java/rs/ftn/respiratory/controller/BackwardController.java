package rs.ftn.respiratory.controller;

import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieSession;
import org.springframework.web.bind.annotation.*;
import rs.ftn.respiratory.model.Finding;
import rs.ftn.respiratory.model.Patient;

import java.util.Collection;
import java.util.List;

@RestController
@RequestMapping("/backward")
@CrossOrigin("http://localhost:4200")
public class BackwardController {

    private final KieContainer kieContainer;

    public BackwardController(KieContainer kieContainer) {
        this.kieContainer = kieContainer;
    }

    @PostMapping("/asthma")
    public List<Finding> diagnoseAsthma(@RequestBody Patient patient) {
        KieSession kSession = kieContainer.newKieSession("respiratoryKS");
        kSession.insert(patient);
        kSession.fireAllRules();

        Collection<?> findings = kSession.getObjects(o -> o instanceof Finding);
        List<Finding> result = findings.stream().map(f -> (Finding) f).toList();
        System.out.println("Findings: " + findings);

        kSession.dispose();
        return result;
    }
}
