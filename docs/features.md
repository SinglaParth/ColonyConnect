# Implemented Features

This document describes the current MVP, not future ideas.

## Authentication

Registration, login, JWT validation, BCrypt password hashing, protected
endpoints, current-user lookup, and role-based authorization are implemented.

## Community hierarchy

Communities and buildings have CRUD operations. Buildings reference a
community, and relationship validation prevents invalid assignments. Residents
reuse the `User` entity and are assigned to a community and building.

## Complaints

Residents can create and view their complaints. Authorized administrators can
view scoped complaints, update status, and delete complaints where permitted.

## Announcements

Authorized administrators can publish community-wide or building-specific
announcements. Residents and security guards receive scoped results.

## Visitors

Authorized staff can register visitors with community, building, and optional
resident-host validation. The supported lifecycle is:

```text
EXPECTED -> CHECKED_IN -> CHECKED_OUT
EXPECTED -> REJECTED
```

## Maintenance requests

Residents can create and manage their requests. Administrators can manage
status and assignment workflows. Supported statuses are `OPEN`, `ASSIGNED`,
`IN_PROGRESS`, `COMPLETED`, and `CANCELLED`.

## Dashboard

Dashboard statistics are filtered according to the authenticated user's role
and available community/building scope.
