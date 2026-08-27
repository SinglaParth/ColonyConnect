# Database Design

PostgreSQL stores the ColonyConnect domain model. Hibernate manages the local
development schema with `spring.jpa.hibernate.ddl-auto=update`.

## Core relationships

```text
Community 1 ─── * Building
Community 1 ─── * User
Building  1 ─── * User
```

Users store `community_id` and optional `building_id` assignments. A resident
is a user whose role is `RESIDENT`.

## Operational entities

- **Complaint**: title, description, category, status, resident, community,
  building, and timestamps.
- **Announcement**: title, message, creator, community, optional building, and
  timestamps.
- **Visitor**: name, phone, purpose, community, building, optional resident
  host, lifecycle status, check-in/out times, and creation timestamp.
- **MaintenanceRequest**: title, description, category, priority, status,
  creator, assignee, scope, and timestamps.

All API responses use DTOs rather than serializing JPA entities directly.
Services validate community/building and resident relationships before
persisting records.
