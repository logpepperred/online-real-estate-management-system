# Entity-Relationship (ER) Diagram

The relational database for **EstateHub – Online Real Estate Management System** consists of 12 normalized tables (`3NF`) supporting role-based user accounts, categorized property listings, multi-photo galleries, public & property inquiries, viewing tour appointments, rental applications, rental agreements, messaging, notifications, audit logs, and system settings.

```mermaid
erDiagram
    USERS ||--o{ PROPERTIES : "manages (manager_id)"
    PROPERTY_CATEGORIES ||--o{ PROPERTIES : "categorizes (category_id)"
    PROPERTIES ||--o{ PROPERTY_IMAGES : "has gallery (property_id)"
    PROPERTIES ||--o{ PROPERTY_INQUIRIES : "receives (property_id)"
    USERS ||--o{ PROPERTY_INQUIRIES : "submits (user_id)"
    PROPERTIES ||--o{ APPOINTMENTS : "scheduled for (property_id)"
    USERS ||--o{ APPOINTMENTS : "attends as visitor (visitor_id)"
    USERS ||--o{ APPOINTMENTS : "hosts as agent (agent_id)"
    PROPERTIES ||--o{ RENTAL_APPLICATIONS : "applied for (property_id)"
    USERS ||--o{ RENTAL_APPLICATIONS : "submits as tenant (tenant_id)"
    PROPERTIES ||--o{ RENTAL_AGREEMENTS : "leased under (property_id)"
    USERS ||--o{ RENTAL_AGREEMENTS : "signs as tenant (tenant_id)"
    USERS ||--o{ RENTAL_AGREEMENTS : "manages as manager (manager_id)"
    USERS ||--o{ MESSAGES : "sends / receives"
    PROPERTIES ||--o{ MESSAGES : "referenced in"
    USERS ||--o{ NOTIFICATIONS : "receives"
    USERS ||--o{ ACTIVITY_LOGS : "triggers"

    USERS {
        BIGINT id PK
        VARCHAR name
        VARCHAR email UK
        VARCHAR password
        VARCHAR role
        VARCHAR phone_number
        BOOLEAN enabled
    }

    PROPERTY_CATEGORIES {
        BIGINT id PK
        VARCHAR name UK
        VARCHAR slug UK
        VARCHAR description
        VARCHAR icon_class
    }

    PROPERTIES {
        BIGINT id PK
        VARCHAR title
        VARCHAR city
        DOUBLE price
        INT bedrooms
        INT bathrooms
        BIGINT category_id FK
        BIGINT manager_id FK
        VARCHAR status
    }

    PROPERTY_IMAGES {
        BIGINT id PK
        BIGINT property_id FK
        VARCHAR image_url
        BOOLEAN is_primary
        INT display_order
    }

    PROPERTY_INQUIRIES {
        BIGINT id PK
        BIGINT property_id FK
        BIGINT user_id FK
        VARCHAR sender_name
        VARCHAR sender_email
        TEXT message
        VARCHAR status
    }

    APPOINTMENTS {
        BIGINT id PK
        BIGINT property_id FK
        BIGINT visitor_id FK
        BIGINT agent_id FK
        DATE appointment_date
        VARCHAR time_slot
        VARCHAR status
    }

    RENTAL_APPLICATIONS {
        BIGINT id PK
        BIGINT property_id FK
        BIGINT tenant_id FK
        DATE move_in_date
        VARCHAR status
    }

    RENTAL_AGREEMENTS {
        BIGINT id PK
        BIGINT property_id FK
        BIGINT tenant_id FK
        BIGINT manager_id FK
        DATE start_date
        DATE end_date
        DOUBLE monthly_rent
        VARCHAR status
    }
```

## Key Relationships Summary

| Parent Entity | Child Entity | Cardinality | Foreign Key |
| :--- | :--- | :--- | :--- |
| `users` | `properties` | `1 : N` | `properties.manager_id` |
| `property_categories` | `properties` | `1 : N` | `properties.category_id` |
| `properties` | `property_images` | `1 : N` | `property_images.property_id` |
| `properties` | `property_inquiries` | `1 : N` | `property_inquiries.property_id` |
| `properties` | `appointments` | `1 : N` | `appointments.property_id` |
| `users` (Agent/Manager) | `appointments` | `1 : N` | `appointments.agent_id` |
| `properties` | `rental_applications` | `1 : N` | `rental_applications.property_id` |
| `users` (Tenant) | `rental_applications` | `1 : N` | `rental_applications.tenant_id` |
| `properties` | `rental_agreements` | `1 : N` | `rental_agreements.property_id` |
