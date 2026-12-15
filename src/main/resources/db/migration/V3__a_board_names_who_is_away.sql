-- The board names players who are not online.
--
-- It asked the server for the name of each id, and the server only knows the players its own
-- cache still holds. A player it had forgotten read as their id on the board. The name a player
-- joined under is now written with their row, and a row from before this reads as no name until
-- that player joins again.
ALTER TABLE {prefix}profile ADD COLUMN player_name VARCHAR(64);
