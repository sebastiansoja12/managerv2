# Tenant Subscription

The subscription bounded context lives in `OrganisationStructureImpl` under
`com.warehouse.organisationstructure.subscription` and owns the subscription plan assigned to a Tenant. It is
separate from the `tenant` context of the same module: it does not import its packages and checks tenant existence
only through `TenantApiService`.

## Model

- Plans: `MINI`, `BASIC`, `ENTERPRISE`.
- One subscription per tenant (`tenant_subscriptions`, primary key `subscription_id` as
  `TenantSubscriptionId`, unique `tenant_id` mapped through `BelongsToTenant`,
  foreign key to `tenants` with `ON DELETE CASCADE`). Changing the plan or its period
  overwrites the current assignment. `PlatformAuditInterceptor` records only the request (method, path, status), so
  the previous and new plan with their periods are written to the application log on every change. There is no
  history table.
- `start_date` and `end_date` are calendar dates (`DATE`) and both are inclusive.
- Status for a given day: before `start_date` → `NOT_STARTED`, from `start_date` to `end_date` → `ACTIVE`,
  after `end_date` → `EXPIRED`.

## Time zone

"Today" is resolved in a single business time zone, configured by `manager.subscription.time-zone`
(default `Europe/Warsaw`). A plan ending on 2026-10-31 is active until 23:59:59 Warsaw time on that day, regardless of
the server or browser time zone. The API exchanges dates as ISO `yyyy-MM-dd` strings without time or offset, and the
frontend formats them without converting through UTC.

## API

| Endpoint | Audience | Purpose |
|---|---|---|
| `GET /tenants/{tenantId}/subscription` | platform owner | Current assignment, `204` when none |
| `PUT /tenants/{tenantId}/subscription` | platform owner (not impersonating) | Assign or change plan and period |
| `GET /subscription` | organization user | Plan state of the signed-in tenant |

## Enforcement

`SubscriptionAccessInterceptor` runs on every MVC request after authentication. When the current tenant has no plan
(`NOT_ASSIGNED`) or its plan is `NOT_STARTED` or `EXPIRED` it answers `402 Payment Required` with
`{"subscriptionInactive": true, "status", "plan", "startDate", "endDate", "message"}`. This applies to user sessions and device API keys alike.

Always available: `/auth/login`, `/auth/logout`, `/auth/refresh`, `/auth/csrf`, `/auth/signup`,
`/auth/refresh-tokens`, `/auth/me`, `/auth/me/impersonation`, `/auth/me/language`, `/auth/me/password`,
`/subscription/**`, `/maintenance/**`, `OPTIONS` requests, unauthenticated requests and requests of platform owners
(including impersonation, so support can investigate an expired tenant). Generating device API keys and changing
the profile name are blocked.

The organization chat WebSocket handshake (`/chat/ws`) is rejected with `402` through `TenantSubscriptionApiService`.
A chat session opened before the plan became inactive stays connected until it reconnects.

The subscription is cached per tenant for 5 seconds (at most 10 000 entries per instance), so a renewal takes effect
within that time on every instance. Platform owner requests are recognised from the authentication without a
database lookup.

## Decisions on ambiguous requirements

- **Tenants without an assigned plan are blocked.** There is no data migration: after deployment every existing
  tenant stays blocked until a platform owner assigns a plan in the tenant workspace.
- **New tenants get a starter plan.** `TenantSubscriptionKafkaEventListener` consumes
  `TenantCreatedIntegrationEvent` (consumer group `manager.kafka.consumer-groups.tenant-subscription-create`) and
  assigns `manager.subscription.starter.plan` (default `MINI`) for `manager.subscription.starter.duration-days`
  (default 30, inclusive) starting on the tenant creation day in the business time zone, recorded as `system`.
  A tenant that already has a plan keeps it. Until the event is processed the new tenant is blocked as
  `NOT_ASSIGNED`.
- **A plan that has not started yet blocks access** the same way as an expired plan, but the tenant is told the
  start date instead of being asked to renew.
- Kafka listeners, scheduled jobs and other background processing are not blocked; the restriction targets access by the
  tenant, not background processing of data already in the system.
