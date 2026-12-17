# ER Diagram

```mermaid
erDiagram
    USER ||--o| BUSINESS_PROFILE : has
    USER ||--o{ MATERIAL_LISTING : supplies
    USER ||--o{ EXCHANGE_REQUEST : makes
    MATERIAL_LISTING ||--o{ LISTING_IMAGE : has
    MATERIAL_LISTING ||--o{ EXCHANGE_REQUEST : receives
    MATERIAL_LISTING ||--o{ LISTING_FLAG : flagged_by
    EXCHANGE_REQUEST ||--o{ REQUEST_NEGOTIATION : history
    EXCHANGE_REQUEST ||--o| EXCHANGE : becomes
    EXCHANGE ||--o| HANDOVER_PROOF : proven_by
    USER ||--o{ LISTING_FLAG : reports
    USER ||--o{ NOTIFICATION : receives

    USER {
        bigint id PK
        string name
        string email UK
        string password_hash
        enum role
    }
    BUSINESS_PROFILE {
        bigint id PK
        bigint user_id FK
        string organization_name
        string business_type
        string service_area
    }
    MATERIAL_LISTING {
        bigint id PK
        bigint supplier_id FK
        enum category
        string title
        string description
        string composition
        string dimensions
        decimal total_quantity
        decimal available_quantity
        enum unit
        enum condition_grade
        string location
        enum status
        int version
    }
    LISTING_IMAGE {
        bigint id PK
        bigint listing_id FK
        string file_url
    }
    EXCHANGE_REQUEST {
        bigint id PK
        bigint listing_id FK
        bigint buyer_id FK
        decimal requested_qty
        decimal current_qty
        string proposed_terms
        enum status
    }
    REQUEST_NEGOTIATION {
        bigint id PK
        bigint request_id FK
        bigint actor_id FK
        enum action
        decimal qty
        string terms
        datetime created_at
    }
    EXCHANGE {
        bigint id PK
        bigint request_id FK
        decimal agreed_qty
        datetime pickup_slot
        enum status
    }
    HANDOVER_PROOF {
        bigint id PK
        bigint exchange_id FK
        decimal supplier_qty
        decimal buyer_qty
        decimal verified_qty
        string proof_url
        datetime confirmed_at
    }
    LISTING_FLAG {
        bigint id PK
        bigint listing_id FK
        bigint reporter_id FK
        string reason
        enum status
    }
    NOTIFICATION {
        bigint id PK
        bigint user_id FK
        string message
        boolean is_read
        datetime created_at
    }
```