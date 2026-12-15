-- The leaderboard sorts every profile to hand back ten.
--
-- SELECT ... WHERE total_runs > 0 ORDER BY best_run DESC LIMIT ? runs every time a player opens
-- the board. The only key on this table is the player's own id, which answers a lookup and nothing
-- else, so the database read every row and sorted all of them. A server with one season behind it
-- has a row per player who ever jumped.
--
-- best_run first, because that is what the sort reads. total_runs follows it so the filter is
-- answered from the same index rather than from the row, which is what makes the read stop at ten.
CREATE INDEX {prefix}profile_board ON {prefix}profile (best_run, total_runs);
