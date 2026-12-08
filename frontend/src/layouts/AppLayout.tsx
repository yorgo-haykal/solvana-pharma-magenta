import { NavLink, Outlet } from 'react-router'
import { ROLE_LABELS } from '../features/identity/roleLabels'
import { useAuth } from '../features/identity/useAuth'
import { navItems } from '../routes/navigation'
import styles from './AppLayout.module.css'

function AppLayout() {
    const { user, logout } = useAuth()
    const visibleItems = navItems.filter((item) => user && item.roles.includes(user.role))

    return (
        <div className={styles.shell}>
            <nav className={styles.sidebar}>
                <p className={styles.brand}>Solvana Pharma</p>
                {visibleItems.map((item) => (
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
                {user && (
                    <div className={styles.userBox}>
                        <p className={styles.userName}>
                            {user.firstName} {user.lastName}
                        </p>
                        <p className={styles.userRole}>{ROLE_LABELS[user.role]}</p>
                        <button type="button" className={styles.logout} onClick={() => void logout()}>
                            Se déconnecter
                        </button>
                    </div>
                )}
            </nav>
            <main className={styles.content}>
                <Outlet />
            </main>
        </div>
    )
}

export default AppLayout