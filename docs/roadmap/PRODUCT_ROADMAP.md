# DistributorOS Product Roadmap

## Purpose and status

DistributorOS is a multi-tenant SaaS platform for wholesalers and distributors to manage
catalogs, inventory, trading partners, orders, procurement, finances, and operational
decisions. Its goal is to replace fragmented spreadsheets and manual coordination with
traceable workflows and useful, human-controlled automation.

This is the **15-sprint implementation reference**, not a claim that the features below
already exist or a commitment to calendar dates. Sprints 0 through 14 are ordered by
dependency; scope and sequencing may change through a reviewed pull request informed by
customer discovery, security, and delivery evidence. Acceptance criteria supplement, and do
not replace, the cross-cutting Definition of Done. Endpoint names and entities below are
proposed contracts: finalize them through design and API review before implementation.
Every endpoint that accesses business data requires authentication, tenant isolation, and
authorization unless explicitly identified as public.

### Current baseline

The repository currently has a Spring Boot application, health endpoint, initial
`businesses` and `users` entities and Flyway V1 migration, Maven quality gates, and
PostgreSQL Testcontainers coverage. Identity, tenant enforcement, operational modules,
React frontend, and AI capabilities described below are planned, not assumed complete.
V1 already defines a business-scoped user email, a role, and a business reference; extend
these deliberately with forward-only migrations rather than rewriting applied migrations.
Consult [CONTRIBUTING.md](../../CONTRIBUTING.md) and [AGENTS.md](../../AGENTS.md) for the
current authoritative development practices.

## Scope and technology

| Area | Direction |
| --- | --- |
| Backend | Java 25, Spring Boot 4.2.0, Maven wrapper, Spring Security; keep the existing version baseline unless a reviewed compatibility change is needed. |
| Persistence | PostgreSQL, Flyway versioned migrations, Spring Data JPA; parameterized database access. |
| Frontend | React and TypeScript are planned; introduce a real project, lockfile, accessibility and build checks when development starts. |
| AI | Spring AI is planned; select and verify a Spring Boot-compatible release and provider configuration when implementing it. It is not assumed to be installed. |
| Architecture | Modular monolith with cohesive domain modules, explicit interfaces and transactions; deploy as one application until evidence justifies a different boundary. |
| Tenancy | Multiple businesses share the application. Derive tenant context from authenticated membership, enforce it in every data operation, and verify isolation at all boundaries. Choose and document database isolation controls before implementation. |
| External services | WhatsApp, email, model providers and observability integrations require explicit contracts, credentials, operational ownership and failure handling. |

### Product boundaries

The initial product supports business operations from catalog and stock through orders,
procurement, settlement and reports, with AI-assisted drafts and recommendations. GST
calculations, invoice rules, retention and jurisdiction-specific behavior require validation
with customers and qualified advisers; do not claim regulatory compliance merely from this
roadmap. Native apps, broad marketplace integrations and autonomous financial or stock
transactions are not part of this committed roadmap.

## Cross-cutting engineering and delivery policy

### Architecture and coding

- Organize identity, business, catalog, inventory, partners, sales, procurement, finance,
  reporting, AI and integrations as cohesive modules within the modular monolith. Define
  ownership and communicate through narrow interfaces; avoid cross-module entity exposure.
- Apply SOLID and Clean Code pragmatically. Use domain language, small cohesive methods,
  constructor injection, DTOs at API boundaries, centralized exception handling and explicit
  transaction boundaries. Keep business logic out of controllers.
- Use parameterized queries, database constraints, suitable indexes and optimistic or
  pessimistic locking where justified. Protect monetary values with decimal types, explicit
  currency, rounding and immutable transaction snapshots.
- Apply a design pattern only when it solves a demonstrated problem. Avoid speculative
  frameworks, unnecessary static utility classes and premature microservices.
- Version and document APIs, validate inputs, paginate bounded lists, handle idempotency
  where retries can cause duplicate effects, and make error responses actionable without
  disclosing sensitive data.

### Tenant and security requirements

- Treat tenant isolation and authorization as mandatory for all sprints: resolve an active
  membership server-side, deny by default, scope reads and writes including joins, exports,
  background jobs, caches and integrations, and prevent cross-tenant references at the
  database boundary where practical. Client-supplied tenant identifiers are never authority.
- Define least-privilege permissions and audit security-relevant and business-critical
  actions with actor, tenant, time and outcome. Do not log passwords, tokens, secrets, payment
  information, sensitive document contents or full prompts by default.
- Use TLS, environment variables or a secret manager, rotation and least-privilege service
  accounts. Establish data retention, deletion, backup and incident response procedures.
- Treat user content, documents and AI output as untrusted. Validate tool inputs and
  reauthorize every tool execution; no AI-generated business transaction is committed or
  executed without explicit, authorized human approval and server-side revalidation.

### Branches, pull requests and quality gates

Branch from `master` using `feature/<short-description>`, `fix/<short-description>`,
`chore/<short-description>` or `docs/<short-description>` and use Conventional Commits,
for example `feat(inventory): reserve stock for an order`. Open a PR targeting `master`,
complete the repository template, document migration and API compatibility impacts, resolve
conversations, and merge only after required checks pass.

CI checks include Maven wrapper validation, Java compilation, Spotless, Checkstyle, PMD,
SpotBugs, unit and PostgreSQL Testcontainers integration tests, JaCoCo, Maven Enforcer,
CodeQL, Gitleaks, dependency review and OWASP Dependency-Check. The current JaCoCo bundle
minimum is 60% line and 50% branch coverage; increase it as meaningful coverage grows,
without excluding business logic. Dependency-Check defaults to CVSS 7.0 and fails on scan
errors. Review and narrowly justify any suppression; service outages are not clean results.
Check the current workflow and `CONTRIBUTING.md` for exact commands, reports and operational
prerequisites. When the frontend exists, add ESLint, Prettier, TypeScript type checking,
unit tests and production build checks using its actual lockfile and tooling.

### Testing and Definition of Done

Each feature must meet all applicable items:

- [ ] Business rules, API contracts, permissions and failure behavior are documented and
      reviewed; acceptance criteria are demonstrable.
- [ ] Unit tests cover positive, negative, validation and boundary cases; integration tests
      exercise real PostgreSQL and Flyway migrations through isolated Testcontainers, never
      a developer's local database.
- [ ] Cross-tenant and unauthorized access, direct object references, state transitions,
      retries and concurrency are tested where relevant; failures are explicit.
- [ ] Migration upgrades, constraints and recovery considerations are verified; existing
      deployed migration history is preserved.
- [ ] Quality, security and coverage gates pass; findings are resolved or narrowly justified
      through review. No secrets or customer data appear in code, fixtures or logs.
- [ ] API and operational documentation, audit events, observability and relevant UI
      accessibility are updated. AI or integration output is validated before use.
- [ ] PR self-review is complete and all required checks and review conversations are resolved.

### Customer discovery throughout delivery

Before each phase, interview representative distributors and map current workflows, roles,
exception handling and local tax/document requirements. Validate prototypes and terminology
with users; collect consent before using data and anonymize samples. Record hypotheses,
decision owners, findings and measurable success criteria in reviewed issues. During the
pilot, measure onboarding completion, order processing time, inventory accuracy, invoice
reconciliation effort and user-reported errors against an agreed baseline; investigate
regressions rather than treating AI output volume as success.

## Phase 1 - Foundation and Identity

### Sprint 0 - Project foundation

**Objective:** Establish a reproducible repository, build, database and modular architecture.

**Business value:** Make subsequent delivery reliable, reviewable and recoverable.

**Functional requirements:** Provide application startup and health visibility; establish
repository and delivery workflows and record initial domain and deployment assumptions.

**Technical implementation:** Preserve Java 25, Spring Boot 4.2.0, Maven wrapper and the
modular-monolith structure. Configure PostgreSQL, Flyway and the documented CI/security
gates; identify module ownership and environment-specific configuration without secrets.

**Database entities and migrations:** Review existing `businesses`, `users` and V1
migration; validate clean and upgrade paths and document future migration conventions.

**API endpoints:** Existing health endpoint; verify its actual contract and avoid exposing
private operational details publicly.

**Design patterns and SOLID:** Separate configuration, health and domain responsibilities;
no pattern is required merely to establish a skeleton.

**Security requirements:** Secret-free configuration, least-privilege database credentials,
dependency and secret scanning, and restricted operational endpoints.

**Unit and integration testing:** Test startup and health success/failure; run migrations,
constraints and database connectivity against isolated PostgreSQL Testcontainers.

**Acceptance criteria:** A new developer can build and verify with the wrapper; migrations
apply on an empty database; CI produces actionable quality and security results.

**Dependencies:** None.

### Sprint 1 - Identity and authentication

**Objective:** Enable secure business registration and user authentication.

**Business value:** Give each business owner controlled access to their own workspace.

**Functional requirements:** Register a business and owner, log in, issue short-lived JWT
access tokens, rotate refresh tokens, and log out or revoke sessions.

**Technical implementation:** Use Spring Security, BCrypt password hashes and validated
DTOs. Define token expiry, signing-key rotation, refresh-token storage and atomic rotation;
reject reuse and revoke the affected session family. Registration and owner creation must
be atomic. Specify an unambiguous business context for login because V1 email uniqueness
is per business, not global.

**Database entities and migrations:** Extend `businesses` and `users` only as needed; add
hashed refresh-token/session records with expiry, revocation and rotation linkage through
forward-only Flyway migrations.

**API endpoints:** Proposed public `POST /api/v1/auth/register`, `/login` and `/refresh`;
authenticated `POST /api/v1/auth/logout`. Define response and error contracts during design.

**Design patterns and SOLID:** Separate credential verification, token issuance and session
persistence behind cohesive interfaces; use no unnecessary authentication framework.

**Security requirements:** Generic authentication errors, rate limits, secure transport,
strong password policy, secure token handling, no raw refresh tokens in storage or logs,
and protected signing keys. Audit login, rotation failures and logout without secrets.

**Unit and integration testing:** Cover duplicate registration, invalid input and credentials,
expiry, disabled users, refresh reuse, concurrent rotation, logout and database rollback.

**Acceptance criteria:** A registered owner can log in, refresh once and log out; expired,
reused or revoked tokens fail; failed registration creates no partial business.

**Dependencies:** Sprint 0.

### Sprint 2 - Multi-tenancy and access control

**Objective:** Enforce tenant boundaries and manage business employees and permissions.

**Business value:** Let organizations collaborate without exposing another tenant's data.

**Functional requirements:** Manage business details and employees, membership status and
roles; define owner, administrator and employee permissions and safe deactivation behavior.

**Technical implementation:** Resolve tenant and active membership from verified identity;
enforce authorization in services and persistence, not just controllers. Review whether V1's
one-business-per-user model suffices before introducing separate memberships. Establish
tenant-aware foreign keys and consistent audit/context propagation.

**Database entities and migrations:** Evolve `businesses`, `users`, roles and, only if
needed, membership/permission tables; add tenant-aware constraints and indexes with
forward migrations and a plan for existing rows.

**API endpoints:** Proposed `/api/v1/business`, `/api/v1/employees` and role assignment
operations; protect all with explicit permissions.

**Design patterns and SOLID:** Centralize authorization policy and tenant resolution in
cohesive services; domain modules remain independent of HTTP details.

**Security requirements:** Deny by default, prevent tenant switching by forged headers or
IDs, prevent privilege escalation, protect the last owner and audit administrative changes.

**Unit and integration testing:** Exercise permitted and denied roles, inactive membership,
last-owner protection, tenant spoofing, cross-tenant reads/writes and database constraints.

**Acceptance criteria:** Authorized employees operate only within their business; attempts
to access or modify another tenant's records fail without revealing their existence.

**Dependencies:** Sprints 0-1.

## Phase 2 - Core Distribution Management

### Sprint 3 - Product and category management

**Objective:** Establish a tenant-scoped catalog with SKU, tax and pricing information.

**Business value:** Give teams a consistent source of product and selling data.

**Functional requirements:** Create, update, search and deactivate categories and products;
manage unique tenant SKUs, GST attributes and prices; preview and import CSV rows.

**Technical implementation:** Define units, decimal precision, tax and price validation;
stream bounded CSV uploads, report row-level errors, and define duplicate and atomicity
behavior before import. Keep historical transaction values as snapshots.

**Database entities and migrations:** Add tenant-scoped categories, products, prices and
import batches/errors as needed; enforce business-scoped SKU uniqueness and references.

**API endpoints:** Proposed `/api/v1/categories`, `/api/v1/products` and
`/api/v1/products/imports` with preview and results.

**Design patterns and SOLID:** Separate import parsing, validation and catalog services;
extract pricing policy only when differing rules warrant it.

**Security requirements:** Restrict catalog/import permissions; validate file type and
size, neutralize spreadsheet formula injection in exports, and isolate import data.

**Unit and integration testing:** Test SKU duplicates, tax/price boundaries, malformed CSV,
partial failure policy, pagination and cross-tenant references.

**Acceptance criteria:** Users can maintain a catalog and import valid rows with clear errors;
duplicate SKUs cannot be created within a tenant or access another tenant's categories.

**Dependencies:** Sprints 0-2.

### Sprint 4 - Inventory and warehouses

**Objective:** Track stock by warehouse and prevent conflicting allocations.

**Business value:** Reduce stockouts, overselling and unexplained adjustments.

**Functional requirements:** Manage warehouses, stock movements and reservations; show
available versus reserved stock and configure low-stock alerts.

**Technical implementation:** Model stock movements as auditable changes; update balances
and reservations atomically using tested locking or versioning. Define negative stock,
release, expiry, transfer and retry policies explicitly before implementation.

**Database entities and migrations:** Add warehouses, tenant-scoped stock balances,
movements, reservations and alert thresholds; use constraints, indexes and tenant-aware keys.

**API endpoints:** Proposed `/api/v1/warehouses`, `/api/v1/inventory`,
`/api/v1/stock-movements` and `/api/v1/reservations`.

**Design patterns and SOLID:** Use a cohesive inventory service and explicit transaction
boundary; use a ledger-style movement record for traceability, not a generic event system.

**Security requirements:** Separate viewing and adjustment permissions; audit reason,
actor and reference for stock changes; prevent cross-tenant stock movement.

**Unit and integration testing:** Cover insufficient stock, duplicate requests, releases,
threshold edges, concurrent reservations and transaction rollback with PostgreSQL.

**Acceptance criteria:** Concurrent requests cannot oversell under the selected policy;
balances reconcile with movements; low-stock conditions are visible to permitted users.

**Dependencies:** Sprints 0-3.

### Sprint 5 - Customer and supplier management

**Objective:** Maintain reliable customer and supplier master data.

**Business value:** Reduce duplicate records and accelerate sales and purchasing.

**Functional requirements:** Create, update, search and deactivate customers and suppliers;
maintain contacts, billing/shipping addresses, GST identifiers and payment terms.

**Technical implementation:** Validate and normalize contact data; define duplicate
detection and archival behavior while retaining historical transaction references.

**Database entities and migrations:** Add tenant-scoped customer, supplier, contact and
address records, relevant indexes and uniqueness constraints where business rules require.

**API endpoints:** Proposed `/api/v1/customers` and `/api/v1/suppliers`, with contact and
address subresources where useful.

**Design patterns and SOLID:** Reuse common validation where appropriate without forcing
customers and suppliers into one overly generic domain model.

**Security requirements:** Limit access to contact and tax data by role and tenant; audit
changes and apply retention rules.

**Unit and integration testing:** Test validation, duplicates, inactive partners, search,
tenant isolation and preservation of historical references.

**Acceptance criteria:** Authorized users maintain and find partners; deactivation does not
silently rewrite historical records; tenant data cannot be accessed across businesses.

**Dependencies:** Sprints 0-2.

### Sprint 6 - Quotations and sales orders

**Objective:** Manage the sales lifecycle from quotation to approved order.

**Business value:** Improve order accuracy and make approvals traceable.

**Functional requirements:** Draft quotations and orders, convert accepted quotations,
price items, request approval, approve/reject, cancel and track allowed transitions.

**Technical implementation:** Define explicit state transitions, actor permissions,
pricing/tax snapshots, idempotency and inventory reservation/release rules. Coordinate
stock and order changes within explicit transactions.

**Database entities and migrations:** Add tenant-scoped quotations, quotation lines, sales
orders, order lines, approvals and state history, with unique business document numbers.

**API endpoints:** Proposed `/api/v1/quotations`, `/api/v1/sales-orders` and explicit
submit, approve, reject and cancel actions.

**Design patterns and SOLID:** Implement an explicit state-transition policy; use a state
pattern only if lifecycle complexity actually warrants it.

**Security requirements:** Enforce sales and approver permissions, prevent self-approval
when policy requires separation, audit decisions and scope all partner/product references.

**Unit and integration testing:** Cover valid and invalid transitions, price snapshots,
approval denial, duplicate submissions, concurrent updates, stock failure and tenant isolation.

**Acceptance criteria:** A permitted user can move a quotation to an approved order with
an auditable history; invalid transitions and insufficient stock are rejected consistently.

**Dependencies:** Sprints 0-5.

### Sprint 7 - Procurement

**Objective:** Manage purchasing, goods receipts and supplier returns.

**Business value:** Replenish inventory accurately and maintain a purchasing audit trail.

**Functional requirements:** Draft and approve purchase orders; record partial or complete
goods receipts and purchase returns; track outstanding quantities and status.

**Technical implementation:** Define transition and approval rules; atomically post receipts
and returns to inventory with idempotent references and quantity validation.

**Database entities and migrations:** Add purchase orders/lines, receipt/lines and purchase
return/lines linked to tenant-scoped suppliers, products and stock movements.

**API endpoints:** Proposed `/api/v1/purchase-orders`, `/api/v1/goods-receipts` and
`/api/v1/purchase-returns`, including explicit approval and posting actions.

**Design patterns and SOLID:** Keep purchasing and inventory responsibilities separate
behind narrow module interfaces; use transactional application services.

**Security requirements:** Restrict approval, receipt and return actions, validate ownership
of linked records, and audit changes.

**Unit and integration testing:** Cover partial receipts, over-receipt policy, duplicate
posting, return limits, concurrency, rollback and cross-tenant requests.

**Acceptance criteria:** Approved purchases can be received and returned without duplicate
stock effects; quantities and history remain consistent.

**Dependencies:** Sprints 0-5; Sprint 6 supplies shared approval conventions where useful.

## Phase 3 - Finance and Business Intelligence

### Sprint 8 - Invoices and payments

**Objective:** Record invoices, payments, receivables, payables and reconciliation.

**Business value:** Improve cash-flow visibility and reduce manual settlement errors.

**Functional requirements:** Issue and track sales invoices, record supplier liabilities and
payments, allocate partial payments, show outstanding balances and reconcile transactions.
Validate GST and document-number requirements with domain experts.

**Technical implementation:** Define invoice/payment lifecycles, decimal currency and
rounding rules, settlement allocation, idempotency, reversals and immutable financial
snapshots; do not silently edit posted financial records.

**Database entities and migrations:** Add invoices/lines, payable records, payments,
allocations and reconciliation entries with tenant-scoped references and constraints.

**API endpoints:** Proposed `/api/v1/invoices`, `/api/v1/payables`, `/api/v1/payments`,
`/api/v1/receivables` and `/api/v1/reconciliations`.

**Design patterns and SOLID:** Keep financial posting rules in cohesive domain services;
use an explicit ledger or strategy only where justified by the accounting model.

**Security requirements:** Separate posting and approval permissions where appropriate,
protect payment information, audit corrections and require authorized human action.

**Unit and integration testing:** Test tax and rounding boundaries, partial/overpayment,
duplicate references, reversal, concurrent allocation and tenant isolation.

**Acceptance criteria:** Authorized users can issue invoices and reconcile payments;
outstanding balances are reproducible and posted entries have an auditable correction path.

**Dependencies:** Sprints 0-7.

### Sprint 9 - Dashboards and reporting

**Objective:** Provide useful operational and financial visibility.

**Business value:** Help owners identify sales, stock and cash-flow trends.

**Functional requirements:** Display agreed KPIs, sales and inventory summaries, receivables
and payables aging, date filters and bounded exportable reports.

**Technical implementation:** Define KPI formulas, currencies, time zones and data
freshness with customers; implement indexed tenant-scoped queries and pagination.
Introduce derived views or scheduled aggregation only when measurement justifies them.

**Database entities and migrations:** Add indexes and, if required, tenant-scoped reporting
views or aggregation tables; document refresh and reconciliation behavior.

**API endpoints:** Proposed `/api/v1/dashboard`, `/api/v1/reports/sales`,
`/api/v1/reports/inventory` and `/api/v1/reports/aging`.

**Design patterns and SOLID:** Separate query/reporting services from transactional
commands; avoid introducing CQRS infrastructure solely for dashboard requirements.

**Security requirements:** Apply reporting permissions and tenant filters to queries and
exports; restrict sensitive financial details and protect download links.

**Unit and integration testing:** Verify KPI formulas, empty datasets, dates/time zones,
decimal rounding, large-page limits and cross-tenant aggregation.

**Acceptance criteria:** Reports reproduce agreed totals from source transactions and
cannot aggregate or export another tenant's data.

**Dependencies:** Sprints 0-8.

## Phase 4 - AI and Automation

### Sprint 10 - AI business assistant

**Objective:** Answer authorized natural-language business questions using Spring AI.

**Business value:** Make operational information easier to discover and interpret.

**Functional requirements:** Provide a conversational interface for scoped business
queries, show source context and uncertainty, and handle unsupported requests safely.

**Technical implementation:** Select a compatible Spring AI/provider integration, define
read-only, allowlisted typed tools, and enforce tenant and user permissions at tool execution.
Bound context, response time and usage; provide explicit provider failure behavior.

**Database entities and migrations:** Add tenant-scoped conversation metadata and audit
records only if retention, privacy and deletion requirements are approved.

**API endpoints:** Proposed `POST /api/v1/assistant/queries` and, if persistence is approved,
conversation retrieval/deletion endpoints.

**Design patterns and SOLID:** Isolate provider and tool interfaces for testability; avoid
an agent framework unless the use case requires it.

**Security requirements:** Treat prompts and retrieved data as untrusted; defend against
prompt injection, restrict tools, redact sensitive data, audit tool access and prohibit
unapproved business mutations.

**Unit and integration testing:** Test authorization and tenant scoping for every tool,
prompt injection attempts, invalid tool arguments, provider timeout and misleading output.

**Acceptance criteria:** Answers use only authorized tenant data; tool calls cannot bypass
permissions; failures are visible and no business transaction is executed by the assistant.

**Dependencies:** Sprints 0-2 and Sprint 9 for reporting-backed queries.

### Sprint 11 - Assisted order extraction

**Objective:** Convert WhatsApp messages and PDF orders into reviewable draft sales orders.

**Business value:** Reduce manual order entry while keeping staff accountable for accuracy.

**Functional requirements:** Ingest approved message/PDF sources, extract customer and
line-item candidates, show confidence and unresolved fields, and allow correction before
an authorized human submits or approves the order.

**Technical implementation:** Use an isolated ingestion pipeline with file limits,
deduplication and typed output validation; resolve catalog and customer candidates within
the tenant. Recheck prices, permissions, availability and order rules at approval.
WhatsApp ingestion must use approved provider contracts and consent.

**Database entities and migrations:** Add tenant-scoped ingestion jobs, source references,
extraction results, draft linkage and approval history with defined retention.

**API endpoints:** Proposed `/api/v1/order-imports`, import status/review endpoints and
an explicit authorized approval action linked to sales orders.

**Design patterns and SOLID:** Separate ingestion, extraction and order creation through
small interfaces; a provider adapter is justified for external message/document formats.

**Security requirements:** Validate attachments, MIME and size, scan files as appropriate,
protect document access, restrict model data sharing and prevent prompt injection or
cross-tenant entity resolution. Never auto-commit extracted transactions.

**Unit and integration testing:** Cover malformed PDFs, ambiguous products, invalid
quantities, duplicate messages, provider failures, tenant spoofing and approval races.

**Acceptance criteria:** Extraction creates only a tenant-scoped draft; an authorized user
can inspect and correct it before approval; no order is posted on model output alone.

**Dependencies:** Sprints 0-6 and 10; production WhatsApp integration and consent
hardening are completed in Sprint 13.

### Sprint 12 - Agentic operational workflows

**Objective:** Generate actionable inventory, procurement, finance and notification proposals.

**Business value:** Help staff prioritize operational work without relinquishing control.

**Functional requirements:** Detect configured conditions, produce recommendations and
draft actions, explain supporting evidence, and route proposals for human review.

**Technical implementation:** Define bounded workflows with explicit typed tools, policies,
timeouts and idempotent execution; reauthorize and revalidate current state after approval.
Track failures, retries and audit events rather than silently proceeding.

**Database entities and migrations:** Add tenant-scoped workflow runs, proposal records,
approval decisions and execution history with retention and deduplication constraints.

**API endpoints:** Proposed `/api/v1/automation/proposals`, proposal review/approval
actions and `/api/v1/automation/runs`.

**Design patterns and SOLID:** Use a simple workflow/state model when it solves sequencing
and recovery; do not introduce a general-purpose orchestration platform prematurely.

**Security requirements:** Least-privilege tools, prompt-injection defenses, approval by
an authorized person for every business transaction, immutable audit and tenant isolation.

**Unit and integration testing:** Test unsafe proposals, stale approvals, denied roles,
replay, duplicate execution, failed external tools and tenant isolation.

**Acceptance criteria:** Recommendations are explainable and reviewable; no inventory,
procurement, finance or notification action executes without required human authorization.

**Dependencies:** Sprints 0-10; use Sprint 11 review conventions where applicable.

## Phase 5 - Production and Launch

### Sprint 13 - Notifications and integrations

**Objective:** Deliver reliable, controlled email and WhatsApp Business communications.

**Business value:** Keep employees and trading partners informed through familiar channels.

**Functional requirements:** Configure notification preferences and templates, deliver
authorized business notifications, track delivery status and support approved external
integration flows.

**Technical implementation:** Define provider adapters and webhook contracts; use durable
delivery records, idempotency, bounded retries and dead-letter/recovery procedures.
Implement verified webhooks, provider consent and opt-out handling.

**Database entities and migrations:** Add tenant-scoped preferences, templates, outbound
messages, delivery attempts, webhook deduplication and provider configuration references.

**API endpoints:** Proposed `/api/v1/notifications`, `/api/v1/notification-preferences`
and provider-specific webhook endpoints with verified authentication/signatures.

**Design patterns and SOLID:** Use adapters at provider boundaries and a transactional
outbox only if needed to guarantee consistency between business changes and delivery.

**Security requirements:** Verify webhook signatures and replay protections, protect
provider credentials, enforce recipient consent, minimize message data and audit sends.

**Unit and integration testing:** Test retries, duplicate/out-of-order callbacks, consent
withdrawal, invalid signatures, provider outage and tenant separation.

**Acceptance criteria:** Authorized notifications are traceable and retry safely; invalid
webhooks are rejected; delivery failures are visible and recoverable.

**Dependencies:** Sprints 0-2 and the originating business modules; Sprints 11-12 for
related AI-assisted flows where enabled.

### Sprint 14 - Production hardening and pilot launch

**Objective:** Prepare the platform for a monitored, controlled pilot.

**Business value:** Reduce operational risk and validate the product with real distributors.

**Functional requirements:** Complete onboarding, support and operational runbooks; agree
pilot scope, feedback channels, rollout criteria and rollback/incident procedures.

**Technical implementation:** Establish deployment environments, migrations, backup and
restore drills, monitoring, alerts and capacity targets; load-test critical flows and verify
release and rollback procedures. Remediate findings rather than disabling quality gates.

**Database entities and migrations:** Review all existing migrations, indexes and retention
policies; add only changes required by measured performance or operations, and rehearse
forward migration and recovery on representative data.

**API endpoints:** Review existing endpoints and restrict health/metrics administration;
add operational endpoints only when justified and authenticated.

**Design patterns and SOLID:** Harden existing module boundaries; prioritize measured
bottlenecks and simple deployment over speculative architectural changes.

**Security requirements:** Review threat models, dependencies, tenant isolation, access
controls, secrets, data handling, backups and incident response; verify secure production
configuration and external-provider contracts.

**Unit and integration testing:** Run full regression, migration upgrade, backup/restore,
security and isolation tests; perform load and failure-recovery tests against agreed targets.

**Acceptance criteria:** Required checks pass; recovery is demonstrated; pilot users can
complete agreed workflows; monitoring, support ownership and launch/rollback criteria are
approved. Known risks and unresolved findings have explicit owners.

**Dependencies:** Sprints 0-9 and 13; Sprints 10-12 must also meet their criteria if included
in the pilot.

## Future enhancements - outside the committed roadmap

Prioritize only after customer validation and a reviewed scope change:

- Native mobile apps, offline-first workflows and barcode/scanner integrations.
- Additional tax jurisdictions, currencies and statutory integrations, subject to expert review.
- Marketplace, shipping, banking and payment-gateway integrations beyond the agreed pilot.
- Advanced forecasting and optimization with measured accuracy and data-governance controls.
- Independent service extraction only if operating and team boundaries demonstrate a need.

Any future AI automation remains subject to tenant isolation, authorization and explicit
human approval of business transactions unless a separately reviewed product and security
decision changes that policy.
