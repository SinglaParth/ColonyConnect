# Features

This document defines the core features of ColonyConnect 2.0.

The first version will focus on a small set of features that work together as a complete system. Additional features will be added only after the core platform is functional.

---

# 1. Authentication and Authorization

Users must be able to securely access ColonyConnect based on their assigned role.

## Features

- User registration
- User login
- User logout
- Password hashing
- JWT-based authentication
- Role-based authorization
- Protected API endpoints

## Supported Roles

- Resident
- Maintenance Staff
- Administrator

Each role will only be able to access the features and data permitted to them.

---

# 2. Issue Reporting

Residents can report infrastructure-related issues within their community.

## Supported Issue Types

- Power outage
- Water supply issue
- Internet or network issue
- Elevator failure
- Other infrastructure issue

## A Report Will Include

- Issue type
- Title
- Description
- Location
- Date and time of occurrence

Each report will be associated with the resident who created it.

---

# 3. Incident Aggregation

Incident aggregation is the core feature that differentiates ColonyConnect from a traditional complaint management system.

Multiple reports related to the same underlying issue can be associated with a single incident.

For example:

Resident A reports:

> Power outage in Block A.

Resident B reports:

> No electricity in Block A.

Resident C reports:

> Electricity has been unavailable since 2 PM.

These reports may be associated with a single incident:

> Power Outage — Block A

The incident will maintain information such as:

- Incident type
- Location
- Status
- Priority
- Number of related reports
- Assigned maintenance staff
- Creation time
- Resolution time

Initially, incident matching can be handled using simple rules such as matching the issue type and location.

More advanced matching can be added later.

---

# 4. Incident Management

Administrators and maintenance staff will manage the lifecycle of incidents.

## Incident Status

An incident can move through the following states:

- Reported
- Investigating
- In Progress
- Resolved
- Closed

## Administrator Features

Administrators can:

- Review incoming reports
- Create incidents
- Associate reports with incidents
- Merge duplicate incidents
- Assign maintenance staff
- Change incident priority
- Update incident status

## Maintenance Staff Features

Maintenance staff can:

- View assigned incidents
- Investigate incidents
- Add progress updates
- Update the incident status
- Mark an incident as resolved

---

# 5. Incident Updates

Maintenance staff and administrators can post updates about an incident.

For example:

> Maintenance team has identified a fault in the main electrical panel.

Residents following the incident will be able to view these updates.

Each update will contain:

- Message
- Author
- Timestamp
- Related incident

---

# 6. Notifications

The system will notify users when important events occur.

Examples include:

- An incident they reported is updated
- An incident is assigned for maintenance
- An incident is resolved
- A new update is posted on an incident they are following

The first version can store notifications in the database.

Real-time notifications using WebSockets can be added later.

---

# 7. Community Incident Dashboard

Residents will be able to view active incidents within their community.

The dashboard will display:

- Active incidents
- Incident type
- Current status
- Priority
- Location
- Number of related reports
- Latest update

Users will be able to select an incident and view its complete details and update history.

---

# Future Features

The following features are outside the initial MVP and may be added after the core platform is complete:

- Real-time updates using WebSockets
- Email notifications
- Image attachments
- Redis caching
- Incident analytics
- SLA tracking
- Automated incident prioritization
- Advanced duplicate detection
- Map-based incident visualization
- Docker deployment
- CI/CD pipeline