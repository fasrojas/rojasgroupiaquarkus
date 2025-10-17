CREATE EXTENSION IF NOT EXISTS vector;

DROP TABLE IF EXISTS embeddings;

CREATE TABLE embeddings (
  embedding_id UUID PRIMARY KEY,
  embedding VECTOR(1536),
  text TEXT,
  metadata JSONB
);


