\# MaterialMitra - Reusable Materials Marketplace



MaterialMitra lets small manufacturers, repair shops, event organizers and community groups list reusable materials, and lets other organizations find, request and collect them. Every step is recorded, and the report counts only verified exchanges as reused.



Problem statement: ReLoop Market (TechForChange Hackathon 2026).

SDG alignment: SDG 12 (Responsible Consumption and Production) and SDG 9.



\## Roles



| Role | What they do |

|---|---|

| Supplier | Lists materials, accepts, rejects or counters requests, schedules pickup, confirms handover |

| Buyer | Searches listings, requests a quantity, accepts counter-offers, schedules pickup, confirms handover |

| Verifier | Resolves disputed handovers, reviews flagged listings |



\## Main workflow



List material -> Buyer requests quantity -> Supplier accepts, rejects or counters -> Buyer accepts the counter -> Exchange created, quantity locked -> Pickup scheduled -> Both parties confirm handed-over quantity -> VERIFIED (quantities match) or DISPUTED (Verifier decides) -> Circularity report counts verified quantity.



\## Technology



\- Backend: Java 21, Spring Boot 3.5, Spring Web, Spring Data JPA (Hibernate), Spring Security with JWT, Bean Validation

\- Database: MySQL 8

\- Frontend: React (Vite), React Router, Axios, Bootstrap, Recharts

\- Tests: JUnit 5, Spring Boot Test, MockMvc

\- API docs: springdoc OpenAPI (Swagger UI)



Open-source libraries used: Spring Boot, Hibernate, JJWT, springdoc-openapi, Lombok, React, React Router, Axios, Bootstrap, Recharts.



\## Architecture



React UI -> Axios -> Spring Security (JWT filter) -> REST controllers -> DTOs -> service layer (business rules, transactions) -> Spring Data JPA / Hibernate -> MySQL



Packages (`com.materialmitra`): `entity`, `repository`, `service`, `controller`, `dto`, `security`, `exception`, `config`.



\## Key design decisions



\- `ExchangeRequest` (the negotiation) is separate from `Exchange` (the agreed deal), so accepted terms stay locked.

\- `RequestNegotiation` stores every request, counter, accept, reject and cancel as a row, so negotiation history is never lost.

\- Stock is reserved only on acceptance, inside one transaction, with a pessimistic lock on the listing row, so two accepts cannot reserve the same stock.

\- Both parties confirm the handed-over quantity. Equal quantities give VERIFIED; different quantities give DISPUTED and go to the Verifier, who records a final quantity and a note.

\- The report counts listed, requested, reserved and verified quantities separately, grouped by category and unit. Only verified quantity counts as reused. No environmental savings are claimed.

\- Enums are stored as text for category, unit, condition grade and all statuses.



\## Setup



\### Prerequisites



JDK 21, Maven (or the included `mvnw`), Node.js 18+, MySQL 8, Git.



\### 1. Database



```sql

CREATE DATABASE reloop\_db;

```



\### 2. Backend



Create the file `materialmitra/src/main/resources/application-local.properties` (it is git-ignored, so no secrets are committed):



```properties

spring.datasource.url=jdbc:mysql://localhost:3306/reloop\_db

spring.datasource.username=YOUR\_MYSQL\_USER

spring.datasource.password=YOUR\_MYSQL\_PASSWORD

app.jwt.secret=ANY\_RANDOM\_TEXT\_AT\_LEAST\_32\_CHARACTERS\_LONG

app.jwt.expiration-ms=3600000

app.seed.verifier-email=verifier@test.com

app.seed.verifier-password=Verifier123

```



Then run:



```

cd materialmitra

mvnw spring-boot:run

```



The backend starts on http://localhost:8080 and creates all tables automatically. The Verifier account is created at first start.



\### 3. Frontend



```

cd frontend

npm install

npm run dev

```



Open http://localhost:5173.



\## Test credentials



| Role | Email | Password |

|---|---|---|

| Supplier | ravi@test.com | Password123 |

| Buyer | meena@test.com | Password123 |

| Verifier | verifier@test.com | Verifier123 |



Supplier and Buyer accounts can also be created from the Register page. Verifier accounts cannot self-register.



\## API documentation



\- Swagger UI: http://localhost:8080/swagger-ui.html (use Authorize with a token from `/api/auth/login`)

\- Postman collection: `docs/MaterialMitra.postman\_collection.json`



| Method | Endpoint | Role | Purpose |

|---|---|---|---|

| POST | /api/auth/register | Public | Register Supplier or Buyer |

| POST | /api/auth/login | Public | Log in, returns JWT |

| POST | /api/listings | Supplier | Create listing |

| GET | /api/listings | Any | Search with filters and pagination |

| GET | /api/listings/{id} | Any | Listing details |

| GET | /api/listings/mine | Supplier | My listings |

| POST | /api/listings/{id}/flags | Any | Flag a listing |

| POST | /api/requests | Buyer | Request a quantity |

| GET | /api/requests/mine | Buyer | My requests |

| GET | /api/requests/incoming | Supplier | Requests on my listings |

| POST | /api/requests/{id}/accept | Supplier | Accept and reserve |

| POST | /api/requests/{id}/reject | Supplier | Reject |

| POST | /api/requests/{id}/counter | Supplier | Counter-offer |

| POST | /api/requests/{id}/accept-counter | Buyer | Accept a counter-offer |

| POST | /api/requests/{id}/cancel | Buyer | Cancel |

| GET | /api/exchanges/mine | Buyer, Supplier | My exchanges |

| POST | /api/exchanges/{id}/schedule | Buyer, Supplier | Set pickup slot |

| POST | /api/exchanges/{id}/handover | Buyer, Supplier | Confirm handed-over quantity |

| GET | /api/verifier/disputes | Verifier | Disputed handovers |

| POST | /api/verifier/disputes/{id}/resolve | Verifier | Set final quantity |

| GET | /api/verifier/flags | Verifier | Open flags |

| POST | /api/verifier/flags/{id}/review | Verifier | Uphold or dismiss |

| GET | /api/reports/circularity | Any | Report by category, unit and period |

| GET | /api/notifications | Any | My notifications |

| GET | /api/notifications/unread-count | Any | Unread count |

| POST | /api/notifications/read-all | Any | Mark all read |



Error codes: 400 validation, 401 not logged in, 403 wrong role or not your record, 409 conflict, 422 business-rule violation.



\## Tests



Stop the app, then run in `materialmitra`:



```

mvnw test

```



Covered: over-allocation of stock, handover VERIFIED and DISPUTED, double confirmation, and role-based access (401 and 403).



\## Measurement and limitations



\- Reported figures come only from recorded database events.

\- Verified quantity is the only figure treated as material reused.

\- Quantities are grouped by unit and are never added across units.

\- No lifecycle or emissions savings are estimated or claimed.

\- This is an educational prototype. It has no payments, no hazardous or regulated materials, and no real email or map integration.

