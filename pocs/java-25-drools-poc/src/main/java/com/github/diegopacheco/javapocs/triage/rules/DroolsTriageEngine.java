package com.github.diegopacheco.javapocs.triage.rules;

import com.github.diegopacheco.javapocs.triage.decision.Decision;
import com.github.diegopacheco.javapocs.triage.patient.Patient;
import org.kie.api.KieBase;
import org.kie.api.KieServices;
import org.kie.api.builder.KieBuilder;
import org.kie.api.builder.KieFileSystem;
import org.kie.api.builder.Message;
import org.kie.api.definition.rule.Rule;
import org.kie.api.definition.type.Description;
import org.kie.api.event.rule.AfterMatchFiredEvent;
import org.kie.api.event.rule.DefaultAgendaEventListener;
import org.kie.api.runtime.KieSession;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

@Component
public class DroolsTriageEngine implements TriageEngine {
    private static final List<String> RULE_FILES = List.of("rules/triage.drl", "rules/routing.drl");
    private static final String GLOBAL = "assessment";

    private final KieBase kieBase;
    private final Map<String, RuleSource> sources;

    public DroolsTriageEngine() {
        this.kieBase = build();
        this.sources = RuleSources.load(RULE_FILES);
    }

    @Override
    public Decision evaluate(Patient patient) {
        long start = System.nanoTime();
        Assessment assessment = new Assessment();
        List<String> fired = new ArrayList<>();
        KieSession session = kieBase.newKieSession();
        try {
            session.addEventListener(new DefaultAgendaEventListener() {
                @Override
                public void afterMatchFired(AfterMatchFiredEvent event) {
                    fired.add(event.getMatch().getRule().getName());
                }
            });
            session.setGlobal(GLOBAL, assessment);
            session.insert(patient);
            session.fireAllRules();
            session.insert(assessment);
            session.fireAllRules();
        } finally {
            session.dispose();
        }
        double engineMillis = (System.nanoTime() - start) / 1_000_000.0;
        return new Decision(assessment.getPriority(), assessment.careArea(), assessment.reasons(),
                assessment.alerts(), List.copyOf(fired), engineMillis);
    }

    @Override
    public List<RuleInfo> rules() {
        return kieBase.getKiePackages().stream()
                .flatMap(pkg -> pkg.getRules().stream())
                .map(this::toInfo)
                .sorted(Comparator.comparing(RuleInfo::stage).reversed().thenComparing(RuleInfo::name))
                .toList();
    }

    private RuleInfo toInfo(Rule rule) {
        Object description = rule.getMetaData().get(Description.class.getName());
        RuleSource source = sources.get(rule.getName());
        if (source == null) {
            throw new RulesCompilationException("no source found for rule " + rule.getName());
        }
        return new RuleInfo(rule.getName(), rule.getPackageName(), description == null ? "" : description.toString(),
                source.file(), source.startLine(), source.text());
    }

    private static KieBase build() {
        KieServices services = KieServices.Factory.get();
        KieFileSystem fileSystem = services.newKieFileSystem();
        RULE_FILES.forEach(path -> fileSystem.write("src/main/resources/" + path,
                services.getResources().newClassPathResource(path, DroolsTriageEngine.class.getClassLoader())));
        KieBuilder builder = services.newKieBuilder(fileSystem).buildAll();
        List<Message> errors = builder.getResults().getMessages(Message.Level.ERROR);
        if (!errors.isEmpty()) {
            throw new RulesCompilationException(errors.toString());
        }
        return services.newKieContainer(services.getRepository().getDefaultReleaseId()).getKieBase();
    }
}
