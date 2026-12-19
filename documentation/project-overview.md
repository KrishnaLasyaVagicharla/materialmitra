# MaterialMitra - Project Overview

## Problem and Solution
Small manufacturers, repair shops, event organizers and community groups often have leftover materials such as offcuts, packaging and equipment that other organizations could use. These materials are hard to find, compare and exchange, so they are usually thrown away. MaterialMitra is a marketplace where suppliers list reusable materials with clear quantity and condition details, buyers search and request them, and both sides confirm the handover. The platform records every step and reports only verified quantities as reused.

## Actors
- Supplier: lists materials, responds to requests (accept, reject or counter), and confirms handover.
- Buyer: searches listings, requests a quantity, schedules collection, and confirms handover.
- Verifier: reviews flagged listings, resolves quantity mismatches, and views circularity reports.

## Main Workflow
List material -> Buyer requests quantity -> Supplier accepts, rejects or counters -> Collection is scheduled -> Both parties confirm handover -> Exchange is verified -> Circularity report counts verified quantity.

## Technology
Java 21, Spring Boot 3.5, Spring Security with JWT, Spring Data JPA, MySQL, React with Vite.

## SDG Alignment
SDG 12 (Responsible Consumption and Production) and SDG 9. Impact is measured by verified exchanged quantity by category and time period, taken from recorded events only. No environmental savings are estimated.