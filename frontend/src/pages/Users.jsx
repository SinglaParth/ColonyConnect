import React, { useEffect, useState } from 'react'
import { fetchUsers } from '../services/api'

export default function Users(){
  const [users, setUsers] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)

  useEffect(() => {
    setLoading(true)
    fetchUsers()
      .then(data => {
        setUsers(data)
        setError(null)
      })
      .catch(err => {
        setError(err.message || 'Failed to fetch')
      })
      .finally(() => setLoading(false))
  }, [])

  return (
    <div className="users-page">
      <h2>Users</h2>
      {loading && <p>Loading users...</p>}
      {error && <p className="error">Error: {error}</p>}
      {!loading && !error && (
        <table className="users-table">
          <thead>
            <tr>
              <th>ID</th>
              <th>Name</th>
              <th>Email</th>
              <th>Role</th>
              <th>Community</th>
              <th>Building</th>
            </tr>
          </thead>
          <tbody>
            {users.map(u => (
              <tr key={u.id}>
                <td>{u.id}</td>
                <td>{u.name}</td>
                <td>{u.email}</td>
                <td>{u.role}</td>
                <td>{u.communityId ?? '-'}</td>
                <td>{u.buildingId ?? '-'}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  )
}
