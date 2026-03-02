CREATE TABLE IF NOT EXISTS franchise (
    id UUID PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version INT NOT NULL DEFAULT 0
);

-- Índice único case-insensitive para nombres de franquicia
-- Este índice garantiza que "McDonalds" y "mcdonalds" sean considerados iguales
CREATE UNIQUE INDEX IF NOT EXISTS uk_franchise_name_lower ON franchise(lower(name));
