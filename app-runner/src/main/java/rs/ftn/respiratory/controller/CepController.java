package rs.ftn.respiratory.controller;

import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieSession;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rs.ftn.respiratory.model.Finding;
import rs.ftn.respiratory.model.Symptom;

import java.util.Collection;
import java.util.List;

@RestController
@RequestMapping("/cep")
public class CepController {

    private final KieContainer kieContainer;

    public CepController(KieContainer kieContainer) {
        this.kieContainer = kieContainer;
    }

    @PostMapping("/symptoms")
    public List<Finding> processSymptoms(@RequestBody List<Symptom> symptoms) {
        KieSession kSession = kieContainer.newKieSession("respiratoryKS");

        symptoms.forEach(kSession::insert);
        kSession.fireAllRules();

        Collection<?> findings = kSession.getObjects(o -> o instanceof Finding);
        List<Finding> result = findings.stream().map(f -> (Finding) f).toList();

        kSession.dispose();
        return result;
    }
}
