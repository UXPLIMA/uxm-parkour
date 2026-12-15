-- The board reads names from a table of its own, the shape every UXM plugin's board shares.
--
-- The name a player joined under is written there when they are let in. The names the profile
-- table already holds are copied over, so a player who is away keeps their name on the board.
CREATE TABLE IF NOT EXISTS {prefix}name (
    player_id VARCHAR(36) NOT NULL,
    name      VARCHAR(64) NOT NULL,
    PRIMARY KEY (player_id)
);

INSERT INTO {prefix}name (player_id, name)
    SELECT player_id, player_name FROM {prefix}profile
    WHERE player_name IS NOT NULL AND player_name <> '';
