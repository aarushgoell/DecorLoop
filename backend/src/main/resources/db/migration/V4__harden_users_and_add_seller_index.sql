ALTER TABLE users
    ALTER COLUMN role SET NOT NULL,
    ALTER COLUMN city  SET NOT NULL,
    ALTER COLUMN created_at SET NOT NULL,
    ALTER COLUMN updated_at SET NOT NULL;

CREATE INDEX idx_decor_kits_seller_id ON decor_kits(seller_id);