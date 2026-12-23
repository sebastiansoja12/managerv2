# Naming: tenant and operator

| Term | Meaning |
|---|---|
| Tenant | The company that uses the system. Its data is isolated from other tenants. |
| Operator | The person using a terminal, scanner or other device. |

Do not use "operator" for the company in new code. Older code still does; the rename is tracked in FFT-344.

## Target names

| Area | Old name | New name |
|---|---|---|
| Identifier type | `OperatorId`, `OperatorSubscriptionId` | `TenantId`, `TenantSubscriptionId` |
| Entity base class | `BelongsToOperator` | `BelongsToTenant` |
| Context | `OperatorContext`, `OperatorContextProvider`, `OperatorDetails` | `TenantContext`, `TenantContextProvider`, `TenantDetails` |
| Repositories | `OperatorFilteredRepository`, `NoOperatorContextRepository` | `TenantFilteredRepository`, `NoTenantContextRepository` |
| Integration events | `OperatorAwareEvent`, `OperatorAwareContext` | `TenantAwareEvent`, `TenantAwareContext` |
| Fields and methods | `operatorId`, `currentOperatorId()` | `tenantId`, `currentTenantId()` |
| Packages | `organisationstructure.operator`, `organisationstructure.operatorconfiguration` | `organisationstructure.tenant`, `organisationstructure.tenantconfiguration` |
| JWT claim, Kafka header, JSON field | `operatorId`, `operator_id` | `tenantId` |
| Columns | `operator_id` | `tenant_id` |
| Tables | `operators`, `operator_configurations`, `operator_subscriptions` | `tenants`, `tenant_configurations`, `tenant_subscriptions` |
| REST paths | `/operators`, `/operator-configurations`, `/platform/operator-jobs` | `/tenants`, `/tenant-configurations`, `/platform/tenant-jobs` |
| Permission | `operator:create` | `tenant:create` |
| Log label and MDC key | `OPERATOR=`, `operator` | `TENANT=`, `tenant` |
| GUI texts (PL, EN, DE) | Operator | Tenant |

JSON, claim, header, table, column and path names are contracts. Change them only in the stories that cover them
(FFT-353, FFT-354 and FFT-355), not together with Java types.

## Names that stay

These describe the person using a device:

- `DeviceUserType.OPERATOR` and the `OPERATOR` value in its copies and `DeviceUserTypeDto`
- `operatorUserId`, `operator_user_id`
- `operatorSessionExpiresAt`, `operator_session_expires_at`
- `DeviceOperatorSessionCommand`, `DeviceOperatorSessionResult`, `DeviceOperatorSessionResponseDto`
- `startOperatorSession`, `extendOperatorSession`, `endOperatorSession`
- `device.operator-session.validity`, `DEVICE_OPERATOR_SESSION_VALIDITY`
- the terminal application's session names, for example `finishOperatorDay`

`OperatorSessionRevocationEntity` in Authorization is not on this list: it revokes the sessions of a whole company.
Java's own `IntUnaryOperator`, `BinaryOperator` and similar types are unrelated.
