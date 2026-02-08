-- Add latitude/longitude to vendor table (for Find Nearby map).
-- Run this once if your vendor table was created before this change.
-- (If you get "Duplicate column" error, the columns already exist.)
ALTER TABLE vendor ADD COLUMN latitude DOUBLE NULL;
ALTER TABLE vendor ADD COLUMN longitude DOUBLE NULL;
