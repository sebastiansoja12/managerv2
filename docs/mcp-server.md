# MCP Server

`McpServer` exposes a stateless MCP endpoint (Spring AI MCP Server, streamable HTTP) at `/v1/api/mcp`.
Requests are authenticated only with a dedicated MCP key sent as `Authorization: Bearer <mcp-key>`. MCP keys start
with `mcp_`, are managed independently of user API keys and are accepted only on the MCP endpoint; REST endpoints
reject them, and the MCP endpoint rejects API keys and JWTs. Keys are managed under `/v1/api/auth/me/mcp-keys`:

| Method | Path | Notes |
| --- | --- | --- |
| `POST` | `/auth/me/mcp-keys` | Body `{"name": "...", "expiresAt": "2027-01-01T00:00:00Z"}` (`expiresAt` optional). Returns the generated key. Authentication uses a SHA-256 hash; an AES-GCM encrypted copy supports owner-only revealing. Generating a new key revokes the previous one, because a user holds one active MCP key (`users.mcp_key_id`). |
| `GET` | `/auth/me/mcp-keys` | Lists the caller's keys with prefix, status, creation, last use, expiry and revocation dates; never the secret. |
| `DELETE` | `/auth/me/mcp-keys/{mcpKeyId}` | Revokes the key immediately. |
| `POST` | `/auth/me/mcp-keys/{mcpKeyId}/reveal` | Reveals only the caller's active key; response uses `Cache-Control: no-store`. |

MCP keys can also be managed in the GUI under **User profile → MCP key**. Keys are masked by default. The eye button reveals the key for five seconds; leaving the window hides it immediately. In **Users → MCP access**,
ADMIN/SUPERADMIN users can manage users within their existing tenant, department and role scope: revoke keys,
block MCP entirely, or choose `NONE`, `READ` or `WRITE` (read and write) for each system area. Disabling MCP
revokes all dedicated keys and prevents new keys; re-enabling access does not restore revoked keys.

| Method | Path | Purpose |
| --- | --- | --- |
| `GET` | `/auth/me/mcp-keys/access` | Current user's MCP policy. |
| `GET`, `PUT` | `/users/{userId}/mcp-access` | Read or replace a managed user's policy: `{"enabled":true,"modules":{"SHIPMENTS":"READ","CONFIGURATION":"NONE"}}`. Omitted modules are denied. |
| `DELETE` | `/users/{userId}/mcp-keys` | Revoke a managed user's dedicated MCP keys without changing their policy. |

Areas are `PROFILE`, `SHIPMENTS`, `PROCESSES`, `DEVICES`, `DEPARTMENTS`, `DELIVERIES`, `COURIERS` and
`CONFIGURATION`. Policies are stored in `mcp_access_policies` and `mcp_module_permissions` by Liquibase.
Users without a saved policy retain their existing MCP access. Role requirements and `MCP_WRITE_ENABLED`
remain upper limits. Each `tools/list` request returns only allowed tools; execution checks the current policy again.
Connected MCP clients see changed permissions after refreshing their tool list.

The API key field uses the same five-second reveal mechanism via `POST /auth/me/api-key/reveal`.
Encrypted copies use the existing `CREDENTIALS_ENCRYPTION_KEY`; migrations add `mcp_keys.encrypted_secret` and
`users.encrypted_api_key`. Normal metadata responses never include secrets. Revocation removes the encrypted copy.
Older hash-only keys cannot be recovered; only keys generated after this change can be revealed or copied.

Missing, unknown, revoked or expired keys return `401`; a principal without MCP access returns `403`. Tenant
blocking and session revocation also invalidate MCP keys issued earlier.

Migration from API keys: an MCP key replaces the API key in the MCP client configuration. During a
transition period, `API_EXPOSURE_MCP_LEGACY_API_KEY_ENABLED=true` (`api.exposure.mcp-legacy-api-key-enabled`)
still accepts API keys on the MCP endpoint and logs a warning on each use; it is `false` by default.

| Tool | Parameters | Notes |
| --- | --- | --- |
| `whoami` | none | Current user, role, department and tenant. |
| `find_shipment` | `trackingNumber` | Status, dates, masked sender/recipient (initials, city, postal code) and the 10 newest events. |
| `get_process` | `processId` (UUID) | Process status, fault, device and communication steps without request payloads. |
| `list_devices` | optional `status`, `departmentCode` | Up to 50 devices with assignment mode, heartbeat and signed-in operator; requires MANAGER or higher. |
| `get_shipment_route` | `trackingNumber` | Departments the shipment passes from origin to destination, in order, with the total distance in km. |
| `list_departments` | optional `status`, `type` | Up to 100 departments with code, type and status. |
| `get_department` | `departmentCode` | Department address and coordinates. |
| `list_deliveries` | optional `departmentCode`, `courierCode`, `limit` | Newest deliveries (25 by default, at most 100) with route, courier, conditions and steps. |
| `get_delivery` | `deliveryId` or `trackingNumber` | One delivery with all steps. |
| `list_couriers` | none | Couriers of the caller's department; requires MANAGER or higher. |
| `get_configuration` | `section` | One tenant configuration section: `SHIPMENT`, `DEPARTMENTS`, `FLEET`, `COMMUNICATION`, `REGIONAL`, `SORTING` or `PICKUP_POINTS`. |

Tools that change data require MANAGER or higher (`change_department_status` requires ADMIN). Every tool method is annotated
with `@Mcp(minimumLevel = ...)` (enforced by `McpServerArchitectureTest`); `McpAccessAspect` rejects calls that were not
authenticated with an MCP key or whose user role is below the required level. Optional fields that are
left out keep their current values.

| Tool | Parameters | Notes |
| --- | --- | --- |
| `assign_delivery_courier` / `unassign_delivery_courier` | `deliveryId`, `courierCode`, optional `vehicleId` | Assigns or removes the courier of a delivery. |
| `change_delivery_route` | `deliveryId`, optional origin/destination department codes, pickup method and pickup points | Changes the delivery route. |
| `change_delivery_conditions` | `deliveryId`, optional `method`, `signatureRequired`, `instructions`, `plannedAt` | Changes delivery conditions. |
| `comment_delivery_step` / `correct_delivery_step_status` | `deliveryId`, `stepNumber`, `comment` or `deliveryStatus` | Comments a step or corrects its status. |
| `cancel_delivery` | `deliveryId` | Cancels a delivery. |
| `create_shipment` | sender, recipient, dimensions (cm), weight (kg), price, optional service fields | Creates a shipment and returns its tracking number. |
| `change_shipment_party` | `trackingNumber`, `party` (`SENDER`/`RECIPIENT`), fields to change | Changes sender or recipient data. |
| `change_department_address`, `change_department_type`, `change_department_email`, `change_department_status`, `set_department_active` | `departmentCode` and the new value | Edit a department. |
| `create_courier` | `firstName`, `lastName`, `telephoneNumber`, `email`, optional `departmentCode`, `courierCode` | Adds a courier and the courier's user account. |
| `update_courier` / `set_courier_active` | `courierCode` and the fields to change / `active` | Edit, activate or deactivate a courier. |
| `update_configuration` | `section`, `changes` (JSON object) | Changes only the given fields of a configuration section; unknown fields are rejected. |

Both configuration tools name the settings that are stored but have no effect yet. The list lives in
`ConfigurationToolDescriptions`; remove a setting from it in the change that makes the system enforce it.

All tools run in the tenant context of the MCP key owner. `MCP_SERVER_ENABLED=false` disables the endpoint
and `MCP_WRITE_ENABLED=false` disables only the tools that change data. Example for Claude Code:

```bash
claude mcp add --transport http manager https://manager.example.com/v1/api/mcp --header "Authorization: Bearer <mcp-key>"
```

