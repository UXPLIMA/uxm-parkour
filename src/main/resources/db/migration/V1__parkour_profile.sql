CREATE TABLE IF NOT EXISTS {prefix}profile (
    player_id   VARCHAR(36) NOT NULL,
    best_run    INTEGER     NOT NULL,
    total_jumps BIGINT      NOT NULL,
    total_runs  INTEGER     NOT NULL,
    theme       VARCHAR(64) NOT NULL,
    difficulty  VARCHAR(64) NOT NULL,
    PRIMARY KEY (player_id)
);
