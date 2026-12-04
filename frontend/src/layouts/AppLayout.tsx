import { NavLink, Outlet } from 'react-router'
import styles from './AppLayout.module.css'

const navItems = [
  { to: '/', label: 'Dashboard' },
  { to: '/inventory', label: 'Stocks' },
  { to: '/orders', label: 'Commandes' },
  { to: '/shipments', label: 'Expéditions' },
  { to: '/quality', label: 'Qualité' },
  { to: '/masterdata', label: 'Référentiels' },
  { to: '/users', label: 'Utilisateurs' },
]

function AppLayout() {
  return (
    <div className={styles.shell}>
      <nav className={styles.sidebar}>
        <p className={styles.brand}>Solvana Pharma</p>
        {navItems.map((item) => (
          <NavLink
            key={item.to}
            to={item.to}
            end={item.to === '/'}
            className={({ isActive }) =>
              isActive ? `${styles.link} ${styles.active}` : styles.link
            }
          >
            {item.label}
          </NavLink>
        ))}
      </nav>
      <main className={styles.content}>
        <Outlet />
      </main>
    </div>
  )
}

export default AppLayout
