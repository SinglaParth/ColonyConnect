# Project Overview

ColonyConnect is a residential community operations platform. It connects
communities, buildings, residents, administrators, and security staff through
one secured web application.

The current MVP covers:

- JWT authentication and role-based access
- Community, building, and resident management
- Complaints and announcements
- Visitor registration and gate workflow
- Maintenance request tracking
- Role-aware dashboard statistics

The primary domain hierarchy is:

```text
Community -> Building -> User
```

Residents are represented by `User` records with the `RESIDENT` role and
community/building assignments.
