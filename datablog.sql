-- =========================
-- TẠO DATABASE
-- =========================
CREATE DATABASE IF NOT EXISTS blognews
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE blognews;

-- =========================
-- BẢNG ROLES
-- =========================
CREATE TABLE roles (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE
);

-- =========================
-- BẢNG USERS
-- =========================
CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(150) UNIQUE,
    avatar VARCHAR(255),
    role_id INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
	token text,
    CONSTRAINT fk_users_roles
        FOREIGN KEY (role_id)
        REFERENCES roles(id)
);

-- =========================
-- BẢNG CATEGORIES
-- =========================
CREATE TABLE categories (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    slug VARCHAR(150) UNIQUE
);

-- =========================
-- BẢNG TAGS
-- =========================
CREATE TABLE tags (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    slug VARCHAR(150) UNIQUE
);

-- =========================
-- BẢNG ARTICLE 
-- =========================
CREATE TABLE article (
    id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    slug VARCHAR(255) UNIQUE,
    thumbnail TEXT,
    views INT DEFAULT 0,
    content TEXT,
    author_id INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NULL,

    CONSTRAINT fk_article_user
        FOREIGN KEY (author_id)
        REFERENCES users(id)
);
-- mô tả ảnh
CREATE TABLE article_images (
    id INT AUTO_INCREMENT PRIMARY KEY,
    article_id INT NOT NULL,
    image_url TEXT NOT NULL,
    description VARCHAR(255),
    sort_order INT DEFAULT 0,

    CONSTRAINT fk_ai_article
        FOREIGN KEY (article_id)
        REFERENCES article(id)
        ON DELETE CASCADE
);


-- =========================
-- BẢNG TRUNG GIAN ARTICLE - CATEGORY (N-N)
-- =========================
CREATE TABLE article_categories (
    article_id INT NOT NULL,
    category_id INT NOT NULL,

    PRIMARY KEY (article_id, category_id),

    CONSTRAINT fk_ac_article
        FOREIGN KEY (article_id)
        REFERENCES article(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_ac_category
        FOREIGN KEY (category_id)
        REFERENCES categories(id)
        ON DELETE CASCADE
);

-- =========================
-- BẢNG TRUNG GIAN ARTICLE - TAG (N-N)
-- =========================
CREATE TABLE article_tags (
    article_id INT NOT NULL,
    tag_id INT NOT NULL,

    PRIMARY KEY (article_id, tag_id),

    CONSTRAINT fk_at_article
        FOREIGN KEY (article_id)
        REFERENCES article(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_at_tag
        FOREIGN KEY (tag_id)
        REFERENCES tags(id)
        ON DELETE CASCADE
);

-- =========================
-- BẢNG COMMENTS
-- =========================
CREATE TABLE comments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    article_id INT NOT NULL,
    user_id INT NOT NULL,
    content TEXT NOT NULL,
    parent_id INT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_comment_article
        FOREIGN KEY (article_id)
        REFERENCES article(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_comment_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_comment_parent
        FOREIGN KEY (parent_id)
        REFERENCES comments(id)
        ON DELETE CASCADE
);


-- =========================
-- BẢNG LIKE COMMENT
-- =========================
CREATE TABLE comment_likes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    comment_id INT NOT NULL,
    user_id INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    -- 1 user chỉ được like 1 lần / 1 comment
    UNIQUE KEY uq_comment_like (comment_id, user_id),

    CONSTRAINT fk_cl_comment
        FOREIGN KEY (comment_id)
        REFERENCES comments(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_cl_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE CASCADE
);


-- =========================
-- BẢNG LIKES
-- =========================
CREATE TABLE likes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    article_id INT NOT NULL,
    user_id INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    UNIQUE KEY uq_like (article_id, user_id),

    CONSTRAINT fk_like_article
        FOREIGN KEY (article_id)
        REFERENCES article(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_like_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
);

-- =========================
-- DỮ LIỆU MẪU
-- =========================
INSERT INTO roles (name) VALUES
('Admin'),
('User');
