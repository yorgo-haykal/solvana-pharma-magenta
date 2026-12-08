# Cardinality verification (UML V1, 22 classes)

Sources: team model (`solvana-corrections-diagramme-ism.html`, section 04), ISM class diagram (Guide p.3) and reference SQL. Status: **Kept** = same as ISM, **Changed** = ISM link modified, **New** = no ISM equivalent.

| # | A | Mult. A | B | Mult. B | Status | ISM / SQL reference | Check |
|---|---|---|---|---|---|---|---|
| 1 | Region | 1 | Site | 0..* | New | CHG-001 | Every site belongs to exactly one region; country derived. |
| 2 | Region | 0..1 | User | 0..* | New | CHG-003 | Regional planner scope. Rule needed: if user also has a site, site.region must equal user.region. |
| 3 | Site | 0..1 | User | 0..* | Kept | ISM/SQL fk_user_site 0..1 | Pharmacist scope. |
| 4 | BusinessPartner | 0..1 | User | 0..* | Kept | ISM User *-0..1 Supplier | Renamed (CHG-004). External partner scope. |
| 5 | User | 0..1 | AuditLog | 0..* | Changed | ISM 'performs' 1..* / SQL author_id NOT NULL | Now 0..1 so system actions can be logged (CHG-005). ISM 'concerns' User link replaced by entityType/entityId: no FK integrity. |
| 6 | Site | 1 | Stock | 0..* | Kept | ISM Site 1-* Stock |  |
| 7 | Product | 1 | Stock | 0..* | Kept | ISM Stock *-1 Product |  |
| 8 | Product | 1 | Batch | 0..* | Kept | ISM Product 1-* Batch |  |
| 9 | BusinessPartner (supplier) | 1 | Batch | 0..* | New | none (no CHG, no FK in SQL) | OPEN: not covered by any CHG. Add one or drop it. |
| 10 | Stock | 1 | StockBatch | 0..* | Changed | ISM Stock 1-* Batch 'contains' (CHG-006) | Replaces the direct Stock-Batch link; quantity moves to StockBatch. |
| 11 | Batch | 1 | StockBatch | 0..* | Changed | CHG-006 | A batch can sit in several stocks (transfers). |
| 12 | StockBatch | 1 | StockMovement | 0..* | New | CHG-007 | Movements immutable. |
| 13 | User | 0..1 | StockMovement | 0..* | New | CHG-007 | Optional: system movements. |
| 14 | Site (destination) | 1 | Order | 0..* | Changed | ISM Order *-1..* Stock 'replenishes' | Destination now explicit on Order (CHG-008). |
| 15 | User (creator) | 0..1 | Order | 0..* | New | none (not in ISM/SQL) | OPEN: not covered by a CHG. Needed for audit/permissions? |
| 16 | User (validator) | 0..1 | Order | 0..* | New | none (not in ISM/SQL) | OPEN: same. Matches status VALIDATED + validatedAt. |
| 17 | Order | 1 | OrderLine | 1..* | New | CHG-008 | Composition. An order needs at least one line (1..*). |
| 18 | Product | 1 | OrderLine | 0..* | New | CHG-008 |  |
| 19 | BusinessPartner (supplier) | 0..1 | OrderLine | 0..* | Changed | ISM Order *-1..* Supplier 'handles' | Supplier per line, optional (internal replenishment). Order-level 1..* is now derived. |
| 20 | Order | 1 | Shipment | 0..* | Kept | ISM Order 1-* Shipment / SQL NOT NULL |  |
| 21 | Site (origin) | 0..1 | Shipment | 0..* | New | CHG-010 (gap 3) | XOR with origin BusinessPartner: exactly one origin must be set. |
| 22 | BusinessPartner (origin) | 0..1 | Shipment | 0..* | New | CHG-010 | See XOR above. |
| 23 | Site (destination) | 1 | Shipment | 0..* | Kept | ISM Shipment *-1 Site / SQL NOT NULL |  |
| 24 | BusinessPartner (carrier) | 0..1 | Shipment | 0..* | New | CHG-004/010 | partner.type must be CARRIER or BOTH. |
| 25 | TransportMode | 0..1 | Shipment | 0..* | Changed | ISM *-1 mandatory / SQL id_transport_mode NOT NULL | Now 0..1: mandatory only from status PLANNED. Needs a status-dependent rule. |
| 26 | Shipment | 1 | ShipmentLine | 1..* | New | CHG-009 | Composition, at least one line. |
| 27 | OrderLine | 1 | ShipmentLine | 0..* | New | CHG-009 | Rule: shipped quantity per line <= requestedQuantity. |
| 28 | Batch | 1 | ShipmentLine | 0..* | New | CHG-009 | Rule: batch.product = orderLine.product. |
| 29 | ShipmentLine | 0..1 | StockMovement | 0..* | New | CHG-007/009 | Optional: movements not tied to a shipment. |
| 30 | Shipment | 1 | Recommendation | 0..* | Kept | ISM Shipment 1-* Recommendation (composition) |  |
| 31 | TransportMode | 1 | Recommendation | 0..* | Kept | ISM *-1 |  |
| 32 | User (reviewer) | 0..1 | Recommendation | 0..* | Kept | ISM 'reviewed by' / SQL reviewed_by |  |
| 33 | Batch | 1 | QualityIncident | 0..* | New | CHG-012 |  |
| 34 | User | 1 | QualityIncident | 0..* | New | CHG-012 | reportedBy, mandatory. |
| 35 | Site | 0..1 | QualityIncident | 0..* | New | CHG-012 | Optional context. |
| 36 | Shipment | 0..1 | QualityIncident | 0..* | New | CHG-012 | Optional context. |
| 37 | Batch | 1 | Recall | 0..* | Kept | ISM Recall *-1 Batch |  |
| 38 | User | 1 | Recall | 0..* | Kept | ISM 'triggered by' *-1 |  |
| 39 | QualityIncident | 0..1 | Recall | 0..* | New | CHG-012 | Optional: a recall may start without an incident. |
| 40 | Recall | 0..1 | Alert | 0..* | Kept | ISM Recall 1-* Alert 'generates' |  |
| 41 | Stock | 0..1 | Alert | 0..* | Kept | ISM Alert *-0..1 Stock / SQL id_stock |  |
| 42 | StockBatch | 0..1 | Alert | 0..* | New | CHG-014 | Targets near-expiry per batch. |
| 43 | Shipment | 0..1 | Alert | 0..* | Kept | ISM Alert *-0..1 Shipment |  |
| 44 | Alert | 1 | AlertRecipient | 0..* | Changed | ISM Alert *-* User 'notifies' / SQL alert_user | Many-to-many split into association class (CHG-015). |
| 45 | User | 1 | AlertRecipient | 0..* | Changed | CHG-015 |  |

Totals: Kept 15, Changed 8, New 22 (45 associations + Site generalization).

## ISM links removed (replaced, not lost)
- Stock-Batch 'contains' -> StockBatch (CHG-006)
- Order-Stock 'replenishes' -> OrderLine + Order.destinationSite (CHG-008)
- Order-Supplier 'handles' -> OrderLine.supplier (CHG-008)
- Alert-User 'notifies' -> AlertRecipient (CHG-015)
- AuditLog 'concerns' User -> entityType/entityId (CHG-005)

## Constraints to add to the diagram as notes
1. Alert: exactly one of stock / stockBatch / shipment / recall, according to type (SQL already has `chk_alert_one_target`).
2. Shipment: exactly one of originSite / originSupplier.
3. Shipment.transportMode mandatory from status PLANNED (ISM and SQL had it NOT NULL).
4. User scope by role: ADMIN none, REGIONAL_PLANNER region, PHARMACIST site, EXTERNAL_PARTNER businessPartner. QUALITY has no defined scope: ask the team.
5. Partner types: Batch.supplier SUPPLIER/BOTH, Shipment.carrier CARRIER/BOTH.

## Open points
- Batch-BusinessPartner (supplier), Order.createdBy and Order.validatedBy have no CHG entry: add CHG-021/022 or remove them.
- ISM/SQL still have a mandatory AuditLog author; confirm that nullable actor is accepted (CHG-005).
- Document and SQL differ on Order enums (AUTOMATIC/EXCEPTIONAL in SQL vs MANUAL in the team plan): align before migrations.