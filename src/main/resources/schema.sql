CREATE TABLE IF NOT EXISTS registry_users (id VARCHAR(36) PRIMARY KEY, payload CLOB NOT NULL);
CREATE TABLE IF NOT EXISTS ml_models (id VARCHAR(36) PRIMARY KEY, owner_id VARCHAR(36) NOT NULL REFERENCES registry_users(id), payload CLOB NOT NULL);
CREATE TABLE IF NOT EXISTS evaluations (id VARCHAR(36) PRIMARY KEY, author_id VARCHAR(36) NOT NULL REFERENCES registry_users(id), model_id VARCHAR(36) NOT NULL REFERENCES ml_models(id), payload CLOB NOT NULL);
CREATE INDEX IF NOT EXISTS idx_model_owner ON ml_models(owner_id);
CREATE INDEX IF NOT EXISTS idx_eval_author ON evaluations(author_id);
CREATE INDEX IF NOT EXISTS idx_eval_model ON evaluations(model_id);
