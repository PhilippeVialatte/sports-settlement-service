CREATE TABLE bets (
    bet_id VARCHAR(255) PRIMARY KEY,
    user_id VARCHAR(255) NOT NULL,
    event_id VARCHAR(255) NOT NULL,
    event_winner_id VARCHAR(255),
    bet_amount DECIMAL(10, 2)
);