package com.github.diegopacheco.javapocs.triage.web;

import com.github.diegopacheco.javapocs.triage.decision.Priority;
import com.github.diegopacheco.javapocs.triage.rules.RuleInfo;
import com.github.diegopacheco.javapocs.triage.service.TriageService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class TriageController {
    private final TriageService service;

    public TriageController(TriageService service) {
        this.service = service;
    }

    @PostMapping("/triage")
    public TriageResponse triage(@Valid @RequestBody TriageRequest request) {
        return TriageResponse.from(service.triage(request.toPatient()));
    }

    @GetMapping("/triage")
    public List<TriageResponse> history() {
        return service.history().stream().map(TriageResponse::from).toList();
    }

    @GetMapping("/triage/stats")
    public Map<Priority, Long> stats() {
        return service.countsByPriority();
    }

    @GetMapping("/rules")
    public List<RuleInfo> rules() {
        return service.rules();
    }
}
