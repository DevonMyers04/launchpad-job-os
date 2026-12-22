import { Link, NavLink, Route, Routes } from 'react-router-dom'
import BoardPage from './pages/BoardPage'
import LoginPage from './pages/LoginPage'
import RegisterPage from './pages/RegisterPage'

export default function App() {
  return (
    <div>
      <header>
        <Link to="/">Launchpad</Link>
        <nav>
          <NavLink to="/">Board</NavLink>{' '}
          <NavLink to="/login">Log in</NavLink>{' '}
          <NavLink to="/register">Register</NavLink>
        </nav>
      </header>
      <Routes>
        <Route path="/" element={<BoardPage />} />
        <Route path="/login" element={<LoginPage />} />
        <Route path="/register" element={<RegisterPage />} />
      </Routes>
    </div>
  )
}