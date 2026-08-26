# Database Design

## Community Structure
### Community

A community represents a residential society or colony that uses ColonyConnect.

A community can contain multiple buildings.

**Fields:**

- id
- name
- address
- created_at

### Building

A building represents a block or building within a community.

Each building belongs to one community.

**Fields:**

- id
- name
- community_id
- created_at

### User

A user represents a person who can access ColonyConnect.

Each user belongs to a community and may be associated with a building.

**Fields:**

- id
- name
- email
- password_hash
- role
- community_id
- building_id
- created_at

### Relationships

- One community can have many buildings.
- One community can have many users.
- One building can have many users.
- Each building belongs to one community.

## Incident Management Structure

### Report

A report represents an issue submitted by a user.

For example:

> "There has been no electricity in Block A since 2 PM."

Multiple reports may describe the same underlying infrastructure problem.

**Fields:**

- id
- title
- description
- issue_type
- location
- reported_by_id
- incident_id
- created_at

The `reported_by_id` field identifies the user who created the report.

The `incident_id` field connects the report to an incident.

A report may initially have no incident assigned while the system or an administrator determines whether it belongs to an existing incident.

### Incident

An incident represents the actual infrastructure problem being managed by the community.

For example:

> Power Outage — Block A

Multiple reports can belong to the same incident.

**Fields:**

- id
- title
- description
- issue_type
- location
- status
- priority
- community_id
- assigned_staff_id
- created_at
- resolved_at

### Incident Status

An incident can move through the following states:

- REPORTED
- INVESTIGATING
- IN_PROGRESS
- RESOLVED
- CLOSED

### Priority

An incident can have one of the following priorities:

- LOW
- MEDIUM
- HIGH
- CRITICAL

### Relationships

- One user can create many reports.
- Each report is created by one user.
- One incident can contain many reports.
- Each report can belong to one incident.
- One maintenance staff member can be assigned to multiple incidents.
- Each incident belongs to one community.

## Incident Update Structure

### Incident Update

An incident update represents a progress update made by a maintenance staff member or administrator.

Each incident can have multiple updates.

For example:

> Maintenance team has identified a fault in the main electrical panel.

**Fields:**

- id
- incident_id
- author_id
- message
- created_at

### Relationships

- One incident can have many incident updates.
- Each incident update belongs to one incident.
- One user can create many incident updates.
- Each incident update is created by one user.

---

## Notification Structure

### Notification

A notification represents an important event or update delivered to a user.

For example:

> The power outage in Block A has been resolved.

**Fields:**

- id
- user_id
- incident_id
- message
- is_read
- created_at

### Relationships

- One user can receive many notifications.
- Each notification belongs to one user.
- A notification may be related to an incident.
- One incident can generate many notifications.