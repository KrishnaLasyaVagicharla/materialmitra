
# MaterialMitra Database

MaterialMitra uses **MySQL 8** as its relational database.

## Database Name
`defaultdb`

## Tables

The database contains 9 tables:

| Table | Purpose |
|---|---|
| `users` | Stores buyer, supplier, and verifier accounts. |
| `material_listings` | Stores materials listed by suppliers. |
| `buyer_requirements` | Stores material requirements posted by buyers. |
| `exchange_requests` | Stores buyer requests for listed materials. |
| `exchanges` | Tracks accepted exchange transactions. |
| `request_negotiations` | Stores negotiation activities and decisions. |
| `handover_proofs` | Stores handover confirmation and verification details. |
| `listing_flags` | Stores reports about material listings. |
| `notifications` | Stores notifications for users. |

## Main Relationships

- One user can create multiple material listings.
- One user can post multiple buyer requirements.
- One user can submit multiple exchange requests.
- Each exchange request is linked to a material listing and a buyer.
- Each exchange is linked to an exchange request.
- Each exchange can have one handover proof.
- Each request can have multiple negotiation records.
- Users can report material listings through listing flags.
- Each user can receive multiple notifications.

## Database Files

| File | Description |
|---|---|
| `schema.sql` | Contains the database table definitions, primary keys, indexes, and foreign keys. |
| `seed.sql` | Reserved for sample development data. |

## Importing the Schema

1. Open MySQL Workbench.
2. Connect to your MySQL 8 database.
3. Open `schema.sql`.
4. Review the database name and target environment before execution.
5. Execute the script only in a suitable development database.

**Note:** The schema file documents the database structure. Do not execute it against a production database because it creates tables.
