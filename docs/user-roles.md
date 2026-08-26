# User Roles and Permissions

ColonyConnect supports three primary user roles:

- Resident
- Maintenance Staff
- Administrator

Each role has different permissions and responsibilities within the system.

---

## 1. Resident

Residents are the primary users who experience and report infrastructure issues within their community.

### Residents can:

- Register and log in to the platform
- View their profile and community information
- Report an infrastructure issue
- View active incidents within their community
- Confirm that they are affected by an existing incident
- View incident updates and status
- Receive notifications about incidents they are following
- View their own report history

### Residents cannot:

- Assign incidents to maintenance staff
- Change the official status of an incident
- Manage other users
- Access administrative analytics

---

## 2. Maintenance Staff

Maintenance staff are responsible for investigating and resolving incidents assigned to them.

### Maintenance Staff can:

- Log in to the platform
- View incidents assigned to them
- View incident details and related reports
- Update the progress of assigned incidents
- Change the status of assigned incidents
- Add updates for residents and administrators
- Mark an incident as resolved

### Maintenance Staff cannot:

- Manage users
- Create or delete communities
- Access incidents outside their assigned community
- Assign incidents to other staff members

---

## 3. Administrator

Administrators manage the community and oversee incidents.

### Administrators can:

- Manage residents and maintenance staff
- View all incidents within their community
- Review incoming reports
- Create or merge incidents
- Assign incidents to maintenance staff
- Update incident priority
- Override incident status when necessary
- View community analytics
- Manage community and building information

### Administrators cannot:

- Access or manage data from other communities

---

## Permission Summary

| Action | Resident | Maintenance Staff | Administrator |
|---|---|---|---|
| Report an issue | Yes | No | Yes |
| View community incidents | Yes | Assigned only | Yes |
| Confirm an incident | Yes | No | Yes |
| Update incident progress | No | Assigned only | Yes |
| Resolve incident | No | Assigned only | Yes |
| Assign maintenance staff | No | No | Yes |
| Manage users | No | No | Yes |
| View analytics | No | No | Yes |
| Manage community information | No | No | Yes |