package com.github.diegopacheco.javapocs.triage.decision;

import org.springframework.data.domain.Sort;
import org.springframework.data.jdbc.core.JdbcAggregateTemplate;
import org.springframework.data.relational.core.query.Criteria;
import org.springframework.data.relational.core.query.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class JdbcDecisionStore implements DecisionStore {
    private final JdbcAggregateTemplate template;

    public JdbcDecisionStore(JdbcAggregateTemplate template) {
        this.template = template;
    }

    @Override
    public TriageDecision insert(TriageDecision decision) {
        return template.insert(decision);
    }

    @Override
    public List<TriageDecision> latest(int limit) {
        Query query = Query.empty().sort(Sort.by(Sort.Direction.DESC, "createdAt")).limit(limit);
        return template.findAll(query, TriageDecision.class);
    }

    @Override
    public long countBy(Priority priority) {
        return template.count(Query.query(Criteria.where("priority").is(priority.name())), TriageDecision.class);
    }
}
