create table if not exists triage_decisions (
    id uuid primary key,
    patient_name varchar(120) not null,
    age int not null,
    complaint varchar(40) not null,
    priority varchar(10) not null,
    max_wait_minutes int not null,
    care_area varchar(20) not null,
    reasons text[] not null,
    alerts text[] not null,
    fired_rules text[] not null,
    created_at timestamptz not null
);

create index if not exists idx_triage_decisions_created_at on triage_decisions (created_at desc);
