# TIP CM Retention — Lean MVP

**CONTROLLED//FDIC INTERNAL ONLY**

Spring Boot implementation of the two lean-MVP retention user stories:

| Story | Description |
|---|---|
| **US-1.13-Lean** | Classify Document at Creation — `POST /api/v1/cm/documents` |
| **US-1.24-Lean** | Classify Operational Record at INSERT (Pattern B) — trigger-only, no API call |

---

## Architecture

```
Upstream Module (Examination Workflow, Request Manager, Case Mgmt)
        │  HTTP POST /api/v1/cm/documents
        ▼
┌─────────────────────────────────────────────────────┐
│  DocumentPromotionController                        │
│    @PreAuthorize("SCOPE_cm.documents.promote")      │
│    + ServicePrincipalAllowlist (OID check, AC-2)    │
│                   │                                 │
│  DocumentPromotionService                           │
│    jdbc.save(CmDocument)  ──────────────────────┐   │
└─────────────────────────────────────────────────┼───┘
                                                  │
                          PostgreSQL BEFORE INSERT trigger
                          tip_retention_classify_document
                            1. Validates sub-cat + category status
                               (SQLSTATE 23503 / 23514 → HTTP 422)
                            2. tip_compute_eligibility_date()
                            3. Flips has_ever_held_content flags
                            4. tip_retention_emit_audit()
                            All atomic with the source INSERT
```

### Pattern B (US-1.24-Lean) — zero-code registration

```
Upstream service does:   INSERT INTO examination_workflow.examination_findings (...)
                                                         │
                                    BEFORE INSERT trigger fires
                                    tip_retention_classify_pattern_b()
                                      1. Reads registry for this table
                                      2. COALESCE(caller-supplied, default) sub-cat
                                      3. Validates status
                                      4. Computes eligibility_date
                                      5. Stamps retention columns on NEW row
                                      6. Emits audit event
                                    Atomic with source INSERT
```

---

## Database schema

| Table | Purpose |
|---|---|
| `tip_retention_categories` | Top-level taxonomy groupings |
| `tip_retention_sub_categories` | Leaf buckets with retention duration |
| `tip_retention_configuration` | Key-value config (allowlist, etc.) |
| `tip_operational_table_registrations` | Pattern B registry (one row per table) |
| `content_manager.documents` | Promoted documents (US-1.13-Lean) |
| `tip_retention_audit_archive` | Immutable audit log (trigger-written only) |

All tables carry six audit columns: `created_at`, `created_by`, `updated_at`, `updated_by`, `deleted_at`, `deleted_by`.

### Flyway migrations

| Version | Description |
|---|---|
| V1 | Core schema (all tables) |
| V2 | Functions and triggers (`tip_compute_eligibility_date`, `tip_retention_classify_document`, `tip_retention_classify_pattern_b`, `tip_admin_correct_classification`) |
| V3 | Example taxonomy seed + Pattern B registration for `examination_workflow.examination_findings` |

---

## API Endpoints

### Document Promotion (US-1.13-Lean)

```
POST /api/v1/cm/documents
Authorization: Bearer <Entra OAuth2 client_credentials token>
Scope required: cm.documents.promote

Request body (all fields required):
{
  "sourceSystem":      "examination_workflow",    // max 64 chars
  "sourceReference":   "finding:EW-2026-0314-1", // max 255 chars
  "subCategoryId":     "<uuid>",
  "basisDate":         "2026-05-29",              // ISO 8601
  "filename":          "finding-1-summary.pdf",
  "sizeBytes":         1048576,
  "sha256":            "<64-char hex>",
  "uploadedByUserId":  "examiner_jdoe"
}

200 OK response:
{
  "cmDocumentId":          "<uuid>",
  "subCategoryId":         "<uuid>",
  "basisDate":             "2026-05-29",
  "eligibilityDate":       "2051-05-29",   // computed by trigger
  "retentionEvaluatedAt":  "2026-05-29T18:42:11Z"
}

Errors:
  400 — Bean validation failure (missing/invalid fields)
  401 — No token
  403 — Token present but OID not in allowlist, or wrong scope
  422 — sub-category doesn't exist (SQLSTATE 23503)
        sub-category or parent category inactive (SQLSTATE 23514)
```

### Taxonomy Administration (retention.admin scope)

```
GET    /api/v1/retention/categories
POST   /api/v1/retention/categories
GET    /api/v1/retention/categories/{id}
PATCH  /api/v1/retention/categories/{id}/status?status=active

GET    /api/v1/retention/sub-categories?categoryId=<uuid>
POST   /api/v1/retention/sub-categories
GET    /api/v1/retention/sub-categories/{id}
PATCH  /api/v1/retention/sub-categories/{id}/status?status=active
```

### Audit Archive (retention.audit scope)

```
GET /api/v1/retention/audit/by-sub-category/{subCategoryId}
GET /api/v1/retention/audit/by-table?schemaName=X&tableName=Y
GET /api/v1/retention/audit/by-source-system/{sourceSystem}
GET /api/v1/retention/audit/by-date-range?from=...&to=...
```

---

## Security (AC-2)

1. **Entra OAuth2** — token must be obtained via `client_credentials` flow (service principal). Human-user tokens are rejected (HTTP 403).
2. **Scope check** — `@PreAuthorize("hasAuthority('SCOPE_cm.documents.promote')")` on the controller.
3. **OID allowlist** — `ServicePrincipalAllowlist` reads `tip_retention_configuration` key `cm_documents.authorized_promotion_services` (JSONB array). Refreshes every 60 seconds. Defence-in-depth alongside scope check.

---

## Setup

### Prerequisites

- Java 21+
- Maven 3.9+
- PostgreSQL 15+

### Environment variables

| Variable | Default | Description |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/tip_retention` | JDBC URL |
| `DB_USERNAME` | `tip_retention` | DB user |
| `DB_PASSWORD` | `changeme` | DB password |
| `ENTRA_ISSUER_URI` | (required) | Microsoft Entra issuer, e.g. `https://login.microsoftonline.com/<TENANT_ID>/v2.0` |
| `ALLOWLIST_REFRESH_MS` | `60000` | Allowlist cache refresh interval (ms) |

### Build & run

```bash
# Build
mvn clean package -DskipTests

# Run (Flyway migrations auto-apply on startup)
java -jar target/tip-cm-retention-0.1.0-SNAPSHOT.jar

# Tests (requires Docker for Testcontainers)
mvn verify
```

### Add a service principal to the allowlist

```sql
UPDATE tip_retention_configuration
SET value = value || '["<ew-service-principal-oid>"]'::jsonb,
    updated_by = 'dba', updated_at = NOW()
WHERE key = 'cm_documents.authorized_promotion_services';
```

### Register a new Pattern B table (Appendix A.2)

```sql
-- Step 1: Alter the operational table
ALTER TABLE <schema>.<table>
    ADD COLUMN sub_category_id         UUID REFERENCES tip_retention_sub_categories(id),
    ADD COLUMN eligibility_date        DATE,
    ADD COLUMN retention_evaluated_at  TIMESTAMPTZ;

-- Step 2: Insert registry row
INSERT INTO tip_operational_table_registrations
    (schema_name, table_name, primary_key_columns, basis_date_column,
     default_sub_category_id, registered_by, created_by, updated_by)
VALUES ('<schema>', '<table>', ARRAY['id'], '<date_col>', '<sub_cat_uuid>', 'dba', 'dba', 'dba');

-- Step 3: Install trigger
CREATE TRIGGER trg_<table>_classify
    BEFORE INSERT ON <schema>.<table>
    FOR EACH ROW EXECUTE FUNCTION tip_retention_classify_pattern_b();
```

### Manual correction (Appendix A.3)

```sql
CALL tip_admin_correct_classification(
    '<schema>', '<table>', 'id', '<pk_value>',
    '<new_sub_cat_uuid>',
    'Corrected per records-management ticket #1234',
    '<dba_user_id>',
    gen_random_uuid()
);
```

---

## Out of scope (lean MVP)

- Taxonomy management UI (changes via migration scripts)
- Reclassification UI (Appendix A.3 procedure only)
- Retention-schedule edits UI (migration scripts)
- Audit export UI (SQL / Power BI directly)
- Pattern A and Pattern C tables
- Bulk operations, cascade workers
- Legal hold (R2)
- Deletion enforcement (R2)
