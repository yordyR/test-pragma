CREATE TABLE IF NOT EXISTS branch (
    id UUID PRIMARY KEY,
    franchise_id UUID NOT NULL,
    name VARCHAR(120) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version INT NOT NULL DEFAULT 0,
    CONSTRAINT fk_branch_franchise FOREIGN KEY (franchise_id) REFERENCES franchise(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_branch_franchise_id ON branch(franchise_id);

-- Índice único case-insensitive compuesto para nombres de sucursal por franquicia
-- Este índice funcional garantiza que "Sucursal Sur" y "sucursal sur" sean considerados iguales
CREATE UNIQUE INDEX IF NOT EXISTS uk_branch_franchise_name_lower ON branch(franchise_id, lower(name));

CREATE TABLE IF NOT EXISTS product (
    id UUID PRIMARY KEY,
    branch_id UUID NOT NULL,
    name VARCHAR(120) NOT NULL,
    stock INT NOT NULL CHECK (stock >= 0),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version INT NOT NULL DEFAULT 0,
    CONSTRAINT fk_product_branch FOREIGN KEY (branch_id) REFERENCES branch(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_product_branch_id ON product(branch_id);
CREATE INDEX IF NOT EXISTS idx_product_branch_stock_desc ON product(branch_id, stock DESC);

-- Índice único case-insensitive compuesto para nombres de producto por sucursal
-- Este índice funcional garantiza que "Producto X" y "producto x" sean considerados iguales
CREATE UNIQUE INDEX IF NOT EXISTS uk_product_branch_name_lower ON product(branch_id, lower(name));
