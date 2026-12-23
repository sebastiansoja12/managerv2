# Impersonation

A platform owner can work in a tenant application on behalf of the tenant's superadmin, for example to help
with configuration. It always requires the tenant's consent:

1. The platform owner requests consent with `POST /tenants/{tenantId}/impersonation-consents` (optional reason,
   up to 500 characters, visible to the tenant). A request is valid for 24 hours; while one is open, a new request
   returns the existing one. `GET /tenants/{tenantId}/impersonation-consents/latest` returns its status.
2. The tenant's superadmins receive the request over WebSocket (`/user/queue/impersonation-consents`) and decide
   under `/impersonation-consents` (`/pending`, `/active`, `/{consentId}/approve`, `/reject`, `/revoke`). Access is
   granted for 30, 60, 120, 240 or 480 minutes and can be revoked at any time. These decisions cannot be made from an
   impersonation session.
3. With an approved consent, `POST /platform/auth/impersonations` signs the platform owner in as the tenant's active
   superadmin. Only an access cookie is issued and the refresh cookie is cleared, so the session cannot be refreshed.
   The JWT carries `impersonatedBy`, `impersonatedByUsername` and `impersonationConsentId` and expires after at most
   30 minutes, never later than the granted access.
4. Every request checks the consent and the platform owner account again, so revocation or expiry ends the session
   immediately. `GET /auth/me/impersonation` returns the impersonating platform owner, or `204` outside impersonation.

Impersonation also works for tenants with an inactive status. Maintenance mode cannot be changed from an
impersonation session. Every write request (`POST`, `PUT`, `PATCH`, `DELETE`) made during impersonation is recorded
in the platform audit log with the platform owner, the tenant and the impersonated user. Consents are stored in
`impersonation_consents`.

