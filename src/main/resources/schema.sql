CREATE TABLE IF NOT EXISTS reports (
 id INTEGER PRIMARY KEY,
 kind TEXT NOT NULL CHECK(kind IN ('LOST','FOUND')),
 species TEXT NOT NULL CHECK(species IN ('DOG','CAT','OTHER')),
 size TEXT NOT NULL CHECK(size IN ('SMALL','MEDIUM','LARGE')),
 color TEXT NOT NULL CHECK(color IN ('BLACK','WHITE','GRAY','BROWN','MIXED','OTHER')),
 district TEXT NOT NULL CHECK(district IN ('A','B','C','D','E')),
 event_date TEXT NOT NULL CHECK(length(event_date)=10 AND date(event_date) IS NOT NULL AND date(event_date)=event_date),
 description TEXT NOT NULL CHECK(length(trim(description)) BETWEEN 10 AND 500),
 contact TEXT NOT NULL CHECK(length(trim(contact)) BETWEEN 3 AND 80),
 status TEXT NOT NULL DEFAULT 'OPEN' CHECK(status IN ('OPEN','RESOLVED','ARCHIVED')),
 created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE IF NOT EXISTS matches (
 id INTEGER PRIMARY KEY,
 lost_id INTEGER NOT NULL REFERENCES reports(id),
 found_id INTEGER NOT NULL REFERENCES reports(id),
 score INTEGER NOT NULL CHECK(score BETWEEN 0 AND 100),
 status TEXT NOT NULL DEFAULT 'PENDING' CHECK(status IN ('PENDING','REJECTED','CONFIRMED')),
 created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
 decided_at TEXT,
 UNIQUE(lost_id, found_id),
 CHECK(lost_id <> found_id),
 CHECK((status='PENDING' AND decided_at IS NULL) OR (status<>'PENDING' AND decided_at IS NOT NULL))
);
CREATE INDEX IF NOT EXISTS idx_reports_kind_status ON reports(kind,status);
CREATE INDEX IF NOT EXISTS idx_matches_found ON matches(found_id,status);
