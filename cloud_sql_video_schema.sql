-- Lumora Cloud SQL (PostgreSQL) Video Storage Schema
-- Deploy alongside a Cloud Run / Cloud Functions REST API that validates
-- Firebase ID Tokens (Authorization: Bearer <token>) and exposes:
--   POST   /api/videos/upload  (multipart: video, owner_id, mime_type)
--   GET    /api/videos/{id}/stream
--   DELETE /api/videos/{id}

CREATE TABLE IF NOT EXISTS lumora_videos (
    id              VARCHAR(64) PRIMARY KEY,
    owner_id        VARCHAR(128) NOT NULL,
    mime_type       VARCHAR(64) NOT NULL DEFAULT 'video/mp4',
    size_bytes      BIGINT NOT NULL CHECK (size_bytes > 0),
    duration_ms     BIGINT NOT NULL DEFAULT 0,
    stream_url      TEXT NOT NULL,
    thumbnail_url   TEXT DEFAULT '',
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS lumora_video_chunks (
    video_id        VARCHAR(64) NOT NULL REFERENCES lumora_videos(id) ON DELETE CASCADE,
    chunk_index     INTEGER NOT NULL,
    chunk_data      BYTEA NOT NULL,
    PRIMARY KEY (video_id, chunk_index)
);

CREATE INDEX IF NOT EXISTS idx_lumora_videos_owner_created
    ON lumora_videos (owner_id, created_at DESC);
