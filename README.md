# SLA Multi-Tenant

A multi-tenant SLA ticketing system built with Spring Boot. One backend serves many companies (tenants). Each tenant runs its own support desk with its own tickets, SLA rules and branding, and never sees another tenant's data.

> Work in progress. This is a personal project I'm building to go deeper into Spring Boot and multi-tenant design.

## The idea

Support teams promise customers a response and resolution time (an SLA). Most small companies track this by hand or with tools that are too heavy for them. This project is a SaaS backend where a company signs up as a tenant and gets:

- **Its own workspace.** Data is isolated per tenant, so one company can never read or change another company's tickets.
- **Ticket management.** Customers or staff open tickets with a priority, status and assignee, and the team works them through a clear lifecycle.
- **SLA policies.** Each tenant defines response and resolution targets per priority (for example, urgent tickets get a first reply within 1 hour).
- **SLA tracking.** The system measures every ticket against its policy, flags tickets close to breaching, and records the ones that breached.
- **Tenant branding.** Each tenant has its own logo, favicon and colors. Branding is versioned (draft, active, archived), so changes can be prepared and rolled back.
- **Tenant lifecycle.** A tenant can be pending, active, suspended or inactive, so the platform owner controls who has access.
- **Roles and permissions.** Platform admins, tenant admins and agents each get the access they need.

## Design goals

- Strict tenant isolation on every request.
- Clean layered structure: controller, service, repository, model.
- A simple REST API that a frontend or another service can use.
- Easy to run locally: one MySQL server, a central database and a separate database per tenant.

## How it works, and why

For anyone reading the code: what each decision is, and what it was chosen over.

### One database per tenant

The central database (`tenantflow_central`) holds only the tenant registry: the tenant record, the owner registration, and branding versions. Each tenant gets its own MySQL database, created when the tenant is approved and named from its UUID (`tenant_<uuid>_sla`).

Isolation is enforced by the connection, not by a `WHERE tenant_id = ?` on every query. A query that forgets its filter cannot return another company's rows, because it is not connected to another company's database. The cost moves to operations: a schema change runs once per tenant instead of once, which is what the migration command is for, and anything that looks across tenants has to go through the central database.

The request's host decides which tenant it is. `TenantFilter` takes the subdomain, looks the slug up in the central database, rejects a tenant that is not `ACTIVE`, and puts the database name in `TenantContext`. The context is a `ThreadLocal`, cleared in a `finally` block so a pooled request thread never carries one tenant's database into the next request.

Routing happens at the JDBC level. `TenantRoutingDataSource` is the datasource of the tenant persistence unit, and for every connection it asks `TenantDataSourceManager` for the pool of the database in `TenantContext`. One `EntityManagerFactory` serves every tenant; there is no session factory per tenant.

### Two persistence units, kept apart

The registry and the tenant data have separate entity manager factories, transaction managers and repository packages. Services that touch tenant data name `tenantTransactionManager`; the registry uses the primary `transactionManager`. The split is by package, so a repository cannot quietly run against the wrong database.

Hibernate is given the MySQL dialect and version explicitly and JDBC metadata access is turned off, because at startup there is no tenant and therefore no connection to inspect. Tenant schemas belong to Flyway (`db/migration/tenant`) and Hibernate is set to `none`. Flyway's own auto-run is disabled globally because migrations are run in code, per tenant, not at application boot.

### Pools per tenant

Each tenant database gets a Hikari pool created on first use, with `minIdle` at 0 and a maximum of 5 connections. Every pool entry counts the operations in flight, and the connections handed out are wrapped so that `close()` decrements that count. That is what makes closing a pool safe while requests are running: the count says when nothing is using it.

### Approval, and the transaction boundary around provisioning

A new tenant starts `PENDING`. Approving it takes a row lock on the tenant, re-checks that it is still `PENDING`, derives the database name, sets `PROVISIONING` and publishes an event. The lock is what stops two admins approving at once: the second blocks on the row, then sees `PROVISIONING` and gets a 409 instead of starting a second provisioning run.

Provisioning is slow: create the database, run Flyway, seed the owner, mint a set-password token, activate the tenant, send the invitation. None of that belongs in the approval request, so it runs in an async listener. The listener is a `@TransactionalEventListener(AFTER_COMMIT)` rather than a plain handler because the async thread reads the tenant row and has to see the committed `PROVISIONING` status.

Every state change inside provisioning is its own short transaction that locks the tenant and moves it only from the status it expects. Activation accepts only `PROVISIONING`, a failure overwrites only `PROVISIONING`, and a retry accepts only `PROVISIONING_FAILED`. A tenant that fails therefore sits in `PROVISIONING_FAILED` instead of a half-built state that looks active, and retry sets it back to `PROVISIONING` and republishes the event, so the same code path runs again.

The database name is built from the tenant UUID and re-checked against `^[a-zA-Z0-9_]{1,64}$` everywhere it is used. `CREATE DATABASE` cannot take a bind parameter, so the name has to be part of the statement; deriving it from a UUID instead of from a request field, and validating it again before each use, is what keeps that safe.

### Ticket numbers

Ticket numbers are per tenant and readable (`TKT-000123`), allocated from a `number_sequences` row in the tenant database. The row is read with `PESSIMISTIC_WRITE` and incremented inside the ticket's own transaction, which the sequence service requires (`Propagation.MANDATORY`) so it cannot be called outside one. Because the increment is part of the insert's transaction, a create that rolls back does not burn a number. The cost is that creates in one tenant queue on that row briefly.

`AUTO_INCREMENT` was not used because this number is a business identifier: it has to be per tenant, it has to be readable, and it has to commit or roll back with the ticket. A unique constraint on `ticket_number` backs the lock in case anything ever writes a ticket without going through the service.

### Who can see which ticket

Permissions live in the tenant database as role and permission rows and reach Spring Security as authorities on the principal, so endpoints check `hasAuthority('tickets.create')` and roles stay data. There are two view permissions: `tickets.view` for the whole tenant, and `tickets.view.scoped` for a user's own requests, the teams they belong to and the departments they manage.

The scope is written once, as a JPA `Specification` (`TicketSpecification.visibleTo`). The list endpoint adds it as a predicate and the detail endpoint uses it as a check, so the two cannot drift apart. A filter from the request can only narrow what the caller may already see, because the filter and the scope are combined with `and`.

A scoped user who asks for a ticket outside their scope gets 404, not 403: whether that ticket exists is not something they are entitled to learn. 403 is kept for a caller with no ticket-view permission at all. Sorting passes through an allowlist before it becomes a property path, and page size is capped, so neither can be used to probe fields an endpoint did not mean to expose.

### Tokens and tenants

Login only works on a tenant host, because the service refuses to run without a resolved tenant. Access tokens are JWTs carrying `tenant_id`, and the converter compares that claim with the tenant resolved from the host before it loads the user. A token issued for company A is rejected on company B's subdomain, even though both are signed with the same key.

Authorities are read from the tenant database on each request instead of being copied into the token, so a permission change takes effect on the next call. Suspension is handled by comparing the user's `lastSuspendedAt` with the token's `issuedAt`: a token minted before the suspension is rejected, without keeping a revocation list of access tokens.

Refresh tokens are opaque random strings, stored only as a SHA-256 hash, and rotated on every use: the old row is revoked in the same transaction that writes the new one. The user row is locked before the token row, so two refreshes of the same token serialize in a consistent order instead of deadlocking each other.

### Schema as code

The tenant schema is the migration history in `db/migration/tenant`, V1 onwards; entities never create tables. Every tenant gets the same ordered history, and the batch command (`tenant.command=migrate`) brings existing tenants to the latest version. It walks tenants by keyset (`id` greater than the last one, 100 at a time) rather than by offset, so it does not slow down as tenants are added, and it fails at the end if any tenant failed to migrate, so a deploy step notices instead of reporting success.

Roles, permissions and the ticket sequence are seeded by migrations too, so a freshly created tenant database is complete after `migrate` and every tenant gets the same seed.

## Tech stack

- Java, Spring Boot (Web MVC, Data JPA, Bean Validation)
- MySQL
- Lombok
- Maven

## Run locally

Requirements: JDK and MySQL 8+.

1. Create the database:
   ```sql
   CREATE DATABASE tenantflow_central;
   ```
2. Set your MySQL username and password in `src/main/resources/application.properties`.
3. Start the app:
   ```bash
   ./mvnw spring-boot:run
   ```

## Author

Usman Ahmed, [GitHub](https://github.com/USmanFathy)
