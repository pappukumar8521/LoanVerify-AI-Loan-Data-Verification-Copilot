# Architecture

Browser (React)
    |
    | REST/JSON + multipart CSV
    v
Spring Boot API
    |
    +-- CSV ingestion + normalization
    +-- Validation engine
    +-- Exception resolution
    +-- AI explanation service
    +-- SHA-256 hashing
    +-- Audit logging
    |
    v
H2 / MySQL

Core workflow:
CSV -> parse -> normalize -> validate -> persist -> exception review -> resolve
-> recompute hash -> audit log -> verified dataset
