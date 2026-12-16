CREATE TABLE users(
    id BIGSERIAL PRIMARY KEY, 
    name VARCHAR(100) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL, 
    role VARCHAR(50),
    city VARCHAR(100),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_users_email ON users(email);

ALTER TABLE decor_kits
ADD COLUMN seller_id BIGINT;

INSERT INTO users (
    name,
    email,
    password_hash,
    role,
    city
)
VALUES (
    'Aarush',
    'seller@yopmail.com',
    'Aarush',
    'SELLER',
    'Chandigarh'
);


UPDATE decor_kits SET seller_id = (SELECT id FROM users WHERE email = 'seller@yopmail.com') WHERE seller_id IS NULL;

ALTER TABLE decor_kits
ALTER COLUMN seller_id SET NOT NULL;

ALTER TABLE decor_kits 
ADD CONSTRAINT fk_decor_kits_seller FOREIGN KEY (seller_id) 
REFERENCES users(id);

