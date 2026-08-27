import React from 'react'
import { Outlet } from 'react-router-dom'
import Navbar from '../components/Navbar'
import Sidebar from '../components/Sidebar'

export default function MainLayout() {
  return <div className="app-shell"><Sidebar /><section className="main-panel"><Navbar /><main className="content"><Outlet /></main></section></div>
}
