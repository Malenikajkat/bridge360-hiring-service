-- Seed data for Bridge360 hiring service
-- Companies
MERGE INTO companies (id, name) KEY(id) VALUES (1, 'Компания Альфа');
MERGE INTO companies (id, name) KEY(id) VALUES (2, 'Компания Бета');
ALTER TABLE companies ALTER COLUMN id RESTART WITH 3;

-- Vacancies
MERGE INTO vacancies (id, company_id, title, specialization, min_experience_years, salary_budget_max, status, created_at, updated_at) KEY(id)
VALUES (
    1,
    1,
    'Java-разработчик',
    'Java',
    3,
    200000,
    'open',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);

MERGE INTO vacancies (id, company_id, title, specialization, min_experience_years, salary_budget_max, status, created_at, updated_at) KEY(id)
VALUES (
    2,
    2,
    'QA-инженер',
    'QA',
    2,
    150000,
    'open',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);

ALTER TABLE vacancies ALTER COLUMN id RESTART WITH 100;

-- Candidates
MERGE INTO candidates (id, name, specialization, experience_years, salary_expectation, created_at) KEY(id)
VALUES (
    1,
    'Иван',
    'Java',
    4,
    180000,
    CURRENT_TIMESTAMP
);

MERGE INTO candidates (id, name, specialization, experience_years, salary_expectation, created_at) KEY(id)
VALUES (
    2,
    'Анна',
    'Java',
    1,
    190000,
    CURRENT_TIMESTAMP
);

MERGE INTO candidates (id, name, specialization, experience_years, salary_expectation, created_at) KEY(id)
VALUES (
    3,
    'Олег',
    'QA',
    1,
    230000,
    CURRENT_TIMESTAMP
);

ALTER TABLE candidates ALTER COLUMN id RESTART WITH 100;
