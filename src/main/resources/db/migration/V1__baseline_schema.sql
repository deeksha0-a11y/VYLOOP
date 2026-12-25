CREATE TABLE IF NOT EXISTS users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(255) NOT NULL,
    created_at DATETIME(6),
    points INT NOT NULL,
    streaks INT NOT NULL,
    bio VARCHAR(500),
    phone_number VARCHAR(255),
    phone_verified BIT NOT NULL,
    email_verified BIT NOT NULL,
    profile_picture_url VARCHAR(255),
    PRIMARY KEY (id),
    UNIQUE KEY uk_users_email (email)
);

CREATE TABLE IF NOT EXISTS email_verification_tokens (
    id BIGINT NOT NULL AUTO_INCREMENT,
    token_hash VARCHAR(64) NOT NULL,
    user_id BIGINT NOT NULL,
    expires_at DATETIME(6) NOT NULL,
    used BIT NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_email_verification_token_hash (token_hash),
    UNIQUE KEY uk_email_verification_user (user_id),
    CONSTRAINT fk_email_verification_user
        FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE IF NOT EXISTS password_reset_tokens (
    id BIGINT NOT NULL AUTO_INCREMENT,
    token_hash VARCHAR(64) NOT NULL,
    user_id BIGINT NOT NULL,
    expires_at DATETIME(6) NOT NULL,
    used BIT NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_password_reset_token_hash (token_hash),
    UNIQUE KEY uk_password_reset_user (user_id),
    CONSTRAINT fk_password_reset_user
        FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE IF NOT EXISTS fcm_tokens (
    id BIGINT NOT NULL AUTO_INCREMENT,
    token VARCHAR(1000) NOT NULL,
    user_id BIGINT NOT NULL,
    created_at DATETIME(6),
    active BIT NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_fcm_token (token),
    KEY idx_fcm_user_active (user_id, active),
    CONSTRAINT fk_fcm_token_user
        FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE IF NOT EXISTS friend_connections (
    id BIGINT NOT NULL AUTO_INCREMENT,
    sender_id BIGINT NOT NULL,
    receiver_id BIGINT NOT NULL,
    status VARCHAR(255) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    KEY idx_friend_sender (sender_id),
    KEY idx_friend_receiver (receiver_id),
    CONSTRAINT fk_friend_sender
        FOREIGN KEY (sender_id) REFERENCES users (id),
    CONSTRAINT fk_friend_receiver
        FOREIGN KEY (receiver_id) REFERENCES users (id)
);

CREATE TABLE IF NOT EXISTS goals (
    id BIGINT NOT NULL AUTO_INCREMENT,
    title VARCHAR(255) NOT NULL,
    description VARCHAR(1000),
    target_date DATE,
    status VARCHAR(255) NOT NULL,
    created_at DATETIME(6),
    user_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    KEY idx_goals_user_created (user_id, created_at),
    CONSTRAINT fk_goal_user
        FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE IF NOT EXISTS habits (
    id BIGINT NOT NULL AUTO_INCREMENT,
    title VARCHAR(255) NOT NULL,
    description VARCHAR(500),
    frequency VARCHAR(255) NOT NULL,
    start_date DATE,
    created_at DATETIME(6),
    user_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    KEY idx_habits_user (user_id),
    CONSTRAINT fk_habit_user
        FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE IF NOT EXISTS habit_completions (
    id BIGINT NOT NULL AUTO_INCREMENT,
    habit_id BIGINT NOT NULL,
    completed_date DATE NOT NULL,
    created_at DATETIME(6),
    PRIMARY KEY (id),
    UNIQUE KEY uk_habit_completion_date (habit_id, completed_date),
    CONSTRAINT fk_habit_completion_habit
        FOREIGN KEY (habit_id) REFERENCES habits (id)
);

CREATE TABLE IF NOT EXISTS reminders (
    id BIGINT NOT NULL AUTO_INCREMENT,
    title VARCHAR(255) NOT NULL,
    description VARCHAR(500),
    reminder_time DATETIME(6) NOT NULL,
    completed BIT NOT NULL,
    triggered BIT NOT NULL,
    recurrence_type VARCHAR(255) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    user_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    KEY idx_reminder_due (triggered, completed, reminder_time),
    KEY idx_reminders_user_time (user_id, reminder_time),
    CONSTRAINT fk_reminder_user
        FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT NOT NULL AUTO_INCREMENT,
    title VARCHAR(255) NOT NULL,
    message VARCHAR(500),
    is_read BIT NOT NULL,
    created_at DATETIME(6) NOT NULL,
    user_id BIGINT NOT NULL,
    actor_id BIGINT,
    type VARCHAR(30),
    post_id BIGINT,
    PRIMARY KEY (id),
    KEY idx_notifications_user_created (user_id, created_at),
    CONSTRAINT fk_notification_user
        FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_notification_actor
        FOREIGN KEY (actor_id) REFERENCES users (id)
);

CREATE TABLE IF NOT EXISTS posts (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    caption VARCHAR(1000) NOT NULL,
    image_url VARCHAR(255) NOT NULL,
    audience VARCHAR(255) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    KEY idx_posts_user_created (user_id, created_at),
    KEY idx_posts_created (created_at),
    CONSTRAINT fk_post_user
        FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE IF NOT EXISTS post_recipients (
    post_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    PRIMARY KEY (post_id, user_id),
    KEY idx_post_recipients_user (user_id),
    CONSTRAINT fk_post_recipient_post
        FOREIGN KEY (post_id) REFERENCES posts (id),
    CONSTRAINT fk_post_recipient_user
        FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE IF NOT EXISTS post_likes (
    id BIGINT NOT NULL AUTO_INCREMENT,
    post_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_post_like (post_id, user_id),
    KEY idx_post_likes_post (post_id),
    CONSTRAINT fk_post_like_post
        FOREIGN KEY (post_id) REFERENCES posts (id),
    CONSTRAINT fk_post_like_user
        FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE IF NOT EXISTS post_comments (
    id BIGINT NOT NULL AUTO_INCREMENT,
    post_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    content VARCHAR(500) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    KEY idx_post_comments_post (post_id),
    CONSTRAINT fk_post_comment_post
        FOREIGN KEY (post_id) REFERENCES posts (id),
    CONSTRAINT fk_post_comment_user
        FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE IF NOT EXISTS refresh_tokens (
    id BIGINT NOT NULL AUTO_INCREMENT,
    token_hash VARCHAR(255) NOT NULL,
    user_id BIGINT NOT NULL,
    expires_at DATETIME(6) NOT NULL,
    revoked BIT NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_refresh_token_hash (token_hash),
    KEY idx_refresh_tokens_user (user_id),
    CONSTRAINT fk_refresh_token_user
        FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE IF NOT EXISTS delivery_outbox (
    id BIGINT NOT NULL AUTO_INCREMENT,
    channel VARCHAR(32) NOT NULL,
    encrypted_payload TEXT NOT NULL,
    status VARCHAR(16) NOT NULL,
    attempts INT NOT NULL,
    available_at DATETIME(6) NOT NULL,
    last_error VARCHAR(500),
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    KEY idx_outbox_ready (status, available_at, created_at)
);
