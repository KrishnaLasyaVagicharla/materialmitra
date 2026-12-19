\# Demo script (15 minutes)



Accounts: ravi@test.com / Password123 (supplier), meena@test.com / Password123 (buyer), verifier@test.com / Verifier123.

Use two browser windows: one normal, one private.



\## 0:00-2:00 Problem (2 min)

Factories, workshops and event teams throw away offcuts and spare stock that others could use. There is no easy way to find, negotiate and verify an exchange. MaterialMitra is a marketplace for reusable materials, aligned to SDG 12. No payments, and only verified quantities count as reused.



\## 2:00-10:00 Live app (8 min)

1\. (1 min) Log in as Ravi. Show the dashboard and create a listing with category, quantity, unit and condition.

2\. (1 min) Log in as Meena in the private window. Search by keyword and category, show pagination, open the listing.

3\. (1 min) Meena requests 60 kg. Ravi's bell shows the notification. Click it.

4\. (1 min) Ravi counters with 50 kg. Meena sees the offer and accepts. Show the listing now has 50 available.

5\. (1 min) Over-allocation: request more than is available and show the 422 error.

6\. (1 min) Exchanges page: Meena schedules the pickup, then both confirm the handover.

7\. (1 min) Mismatch: confirm 50 and 45 on another exchange. It becomes DISPUTED. Log in as the Verifier, set the final quantity with a note.

8\. (1 min) Flag a listing, uphold or dismiss it as the Verifier, then open Reports. Point out that only the Verified column counts as reused.



\## 10:00-13:00 Technical (3 min)

\- Architecture: React, Axios, Spring Security JWT, controllers, DTOs, services, JPA, MySQL.

\- ExchangeRequest (negotiation) and Exchange (agreed deal) are separate tables. Every counter is saved in request\_negotiations.

\- Stock is reserved only on acceptance, in one transaction, with a pessimistic lock on the listing row. Show OverAllocationTest.

\- Roles are enforced with @PreAuthorize: 401 without a token, 403 for the wrong role.

\- Swagger at /swagger-ui.html, Postman collection in /docs, 10 automated tests.



\## 13:00-15:00 Questions (2 min)

Likely questions:

\- What stops two buyers taking the same stock? The row lock plus the available-quantity check inside one transaction.

\- Why no CO2 figures? No validated conversion factors, so we report recorded quantities only.

\- What if both parties disagree? The Verifier decides and records a note.

\- What would you build next? Image upload, CSV export, distance filter.



\## Before you start

\- Fresh database with demo data, backend and frontend running.

\- Both browser windows open and logged out.

\- Swagger and GitHub tabs ready.

