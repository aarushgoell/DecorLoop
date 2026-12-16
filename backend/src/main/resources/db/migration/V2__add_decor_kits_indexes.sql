CREATE INDEX idx_decor_kits_city_lower on decor_kits(LOWER(city));

CREATE INDEX idx_decor_kits_category on decor_kits(category);

CREATE INDEX idx_decor_kits_created_at  on decor_kits(created_at DESC);




