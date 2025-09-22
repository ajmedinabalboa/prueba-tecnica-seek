-- ========================================
-- CREACIÓN DE TABLAS
-- ========================================

-- Crear tabla de roles
CREATE TABLE IF NOT EXISTS roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255)
);

-- Crear tabla de usuarios
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    first_name VARCHAR(50),
    last_name VARCHAR(50),
    is_enabled BOOLEAN DEFAULT TRUE,
    is_account_non_expired BOOLEAN DEFAULT TRUE,
    is_account_non_locked BOOLEAN DEFAULT TRUE,
    is_credentials_non_expired BOOLEAN DEFAULT TRUE,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Crear tabla de relación muchos a muchos entre usuarios y roles
CREATE TABLE IF NOT EXISTS user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE
);

-- ========================================
-- INSERCIÓN DE DATOS INICIALES
-- ========================================

-- NOTA: Contraseñas encriptadas con BCrypt (factor de coste 12)
-- 
-- Usuarios de prueba:
-- - admin / admin123 (rol: ADMINISTRADOR)
-- - cliente1 / cliente123 (rol: CLIENTE)

-- Insertar roles iniciales
INSERT INTO roles (name, description) VALUES 
('ADMINISTRADOR', 'Rol de administrador del sistema con acceso completo')
ON DUPLICATE KEY UPDATE description = VALUES(description);

INSERT INTO roles (name, description) VALUES 
('CLIENTE', 'Rol de cliente con acceso limitado a funcionalidades')
ON DUPLICATE KEY UPDATE description = VALUES(description);

-- Insertar usuario administrador por defecto
-- Contraseña: admin123 (hash BCrypt real y verificado)
INSERT INTO users (username, email, password, first_name, last_name, is_enabled, is_account_non_expired, is_account_non_locked, is_credentials_non_expired, created_at) VALUES 
('admin', 'admin@seguridad.com', '$2a$10$7znAPLlV50TB.TcletXzkeepdCZNLVYb.2cfCFvKThz0Vx1kOXa2u', 'Administrador', 'Sistema', true, true, true, true, NOW())
ON DUPLICATE KEY UPDATE password = VALUES(password);

-- Asignar rol de administrador al usuario admin (usar INSERT IGNORE para evitar duplicados)
INSERT IGNORE INTO user_roles (user_id, role_id) 
SELECT u.id, r.id 
FROM users u, roles r 
WHERE u.username = 'admin' AND r.name = 'ADMINISTRADOR';

-- Insertar usuario cliente de ejemplo
-- Contraseña: cliente123 (hash BCrypt real y verificado)
INSERT INTO users (username, email, password, first_name, last_name, is_enabled, is_account_non_expired, is_account_non_locked, is_credentials_non_expired, created_at) VALUES 
('cliente1', 'cliente1@seguridad.com', '$2a$10$P4x7BfEwIgNf6ewn1VplyOqKOanEYRelO7QjB2IiTgn84swGoB34C', 'Juan', 'Pérez', true, true, true, true, NOW())
ON DUPLICATE KEY UPDATE password = VALUES(password);

-- Asignar rol de cliente al usuario cliente1 (usar INSERT IGNORE para evitar duplicados)
INSERT IGNORE INTO user_roles (user_id, role_id) 
SELECT u.id, r.id 
FROM users u, roles r 
WHERE u.username = 'cliente1' AND r.name = 'CLIENTE';