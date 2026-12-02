CREATE TABLE books (
                       id BIGSERIAL PRIMARY KEY,
                       title VARCHAR(255) NOT NULL,
                       author VARCHAR(255) NOT NULL,
                       year INTEGER NOT NULL,
                       owner VARCHAR(100) NOT NULL
);

INSERT INTO books (title, author, year, owner)
VALUES
    ('Effective Java', 'Joshua Bloch', 2018, 'admin'),
    ('Clean Code', 'Robert Martin', 2008, 'user'),
    ('Spring in Action', 'Craig Walls', 2022, 'user');