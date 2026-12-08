# Design Change Log - Solvana Pharma

Changes proposed to the ISM class diagram (V1 target model). Sources: ISM Class Diagram (sections 2, 4 and 5) and the project subject (mandatory and optional features). The ISM model is kept as far as possible: the result is 22 business classes instead of 15 (7 additions, 1 renaming), and `Site` stays abstract.

## Status of the changes

| Status | Meaning |
|---|---|
| Validated | Agreed by the whole team |
| Proposed | Waiting for collective confirmation |

Only CHG-001 is validated. CHG-002 to CHG-020 must be confirmed by the team before the related code is written.

## Change log

| ID | Subject | Finding in the ISM design | Change | Justification | Status |
|---|---|---|---|---|---|
| CHG-001 | Region | `Site` only has a country attribute | Add `Region`, link every `Site` to a region, derive the country from it | Regional scope required by the Regional Planner profile | Validated |
| CHG-002 | Role | Six roles for five profiles | Merge SUPPLIER and PARTNER into EXTERNAL_PARTNER | Permissions consistent with the five profiles of the subject | Proposed |
| CHG-003 | User scope | The planner is attached to a site | Attach the planner to a `Region`, the pharmacist to a `Site`, the external partner to a `BusinessPartner` | Data isolation by role | Proposed |
| CHG-004 | BusinessPartner | Supplier also stands for carriers | Rename `Supplier` to `BusinessPartner`, add `PartnerType` (SUPPLIER, CARRIER, BOTH) | Distinguish the companies | Proposed |
| CHG-005 | AuditLog | The target is limited to `User` | Add `entityType` and `entityId`; the actor may be the system | Business audit, not only user audit | Proposed |
| CHG-006 | StockBatch | Global `Stock.quantity`, 1:N link between `Stock` and `Batch` | Replace the link with `StockBatch` carrying a quantity; the total is computed | Quantity per site and per batch | Proposed |
| CHG-007 | StockMovement | No history of movements | Add immutable stock movements | Traceability of quantities | Proposed |
| CHG-008 | OrderLine | `Order` is linked directly to `Stock` and `Supplier` | Add order lines (product, quantity, supplier); the destination is on `Order` | Multi-product orders | Proposed |
| CHG-009 | ShipmentLine | No detail of the batches carried | Add shipment lines linked to an `OrderLine` and a `Batch` | Physical traceability | Proposed |
| CHG-010 | Shipment | Destination only | Add origin (site or supplier), carrier and actual dates | Complete journey of a shipment | Proposed |
| CHG-011 | Recommendation | Cost and delay without calculation parameters | Add distance, rates, speed, score and justification | Explainable transport choice | Proposed |
| CHG-012 | QualityIncident | A recall exists but no incident | Add a quality incident distinct from the recall | Investigation before a recall | Proposed |
| CHG-013 | BatchStatus | No temporary blocking | Add QUARANTINED | Safety | Proposed |
| CHG-014 | Alert | Stock and shipment targets are imprecise | Add optional `StockBatch` and `Recall` targets; the target depends on the type | Targeted alerts | Proposed |
| CHG-015 | AlertRecipient | Direct Alert-User relation | Add an association with individual read and acknowledgement dates | Individual follow-up | Proposed |
| CHG-016 | Architecture | The ISM design puts business rules in controllers | Move business rules to services and data access to repositories | Validated layered architecture | Proposed |
| CHG-017 | Integrity | Concurrent constraints are not detailed | Add uniqueness rules, transactions and optimistic locking | Avoid inconsistent data | Proposed |
| CHG-018 | Scope | The ISM design presents the shared stock as mandatory | Distinguish mandatory features from bonus features | Compliance with the subject | Proposed |
| CHG-019 | Conventions | Names and types are inconsistent | `id` as `Long`, `Instant`, `LocalDate`, `BigDecimal`, explicit statuses | Java and SQL consistency | Proposed |
| CHG-020 | Legacy | Retirement of the old tool is not detailed | List the existing reports and processes and prove their equivalents | Mandatory requirement | Proposed |

## Open points

These points are not decided yet and may add new changes to this log.

1. **Requested delivery date.** `Order` has no requested delivery date, so a transport delay cannot be judged acceptable. A `requestedDeliveryDate` attribute is suggested.
2. **Stock reservation.** Batches are chosen at planning time, but nothing reserves them, so two shipments could take the same stock. Decide whether to reserve persistently and, if so, add a reserved quantity or a dedicated entity.
3. **Alert acknowledgement.** It exists twice: an ACKNOWLEDGED status on `Alert` and an `acknowledgedAt` date per recipient. Decide which one is authoritative.
4. **Order lifecycle.** The proposed enums add PARTIALLY_SHIPPED to `OrderStatus` and MANUAL to `OrderType`. Partial delivery rules must be confirmed.
5. **ONLINE channel.** Regional attachment and possible shared stock are not defined.
6. **Account activation.** The PENDING status and the activation rules are not defined.
7. **Patient traceability.** The subject mentions source-to-patient tracing, but the explicit minimum concerns sites. Check the use cases before collecting any personal data.
8. **Legacy reports and distance calculation.** The reports to keep and the way distances are computed remain to be defined.

## Next steps

1. Review the 22 classes and the cardinalities together as a team.
2. Update the original UML file and save the corrected version in `docs/diagrams/`.
3. Keep this log up to date: one new entry per later change to the model.
