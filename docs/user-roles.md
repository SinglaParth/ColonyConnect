# User Roles

ColonyConnect supports five roles. Endpoint authorization and service-level
scope checks determine the data and actions available to each role.

| Role | Primary responsibility |
|---|---|
| `SUPER_ADMIN` | Platform-wide administration |
| `COMMUNITY_ADMIN` | Manage operations within assigned communities |
| `BUILDING_ADMIN` | Manage operations within assigned buildings |
| `RESIDENT` | Use personal complaints, announcements, visitors, and maintenance workflows |
| `SECURITY_GUARD` | Operate visitor check-in, check-out, and rejection workflows |

Administrative operations are restricted by the backend security configuration;
the frontend hides controls that the authenticated role cannot use.
