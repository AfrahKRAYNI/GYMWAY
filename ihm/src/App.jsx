import { NavLink, Route, Routes } from 'react-router-dom'
import keycloak, { hasAnyRole } from './keycloak'
import RequireAuth from './RequireAuth'
import Accueil from './usager/Accueil'
import PortailPro from './pro/PortailPro'

const ROLES_PRO = ['coach', 'trainer', 'physio']

export default function App() {
  return (
    <>
      <header>
        <span className="marque">GYMWAY</span>
        <nav>
          <NavLink to="/" end>Accueil</NavLink>
          {hasAnyRole(...ROLES_PRO) && <NavLink to="/pro">Portail pro</NavLink>}
        </nav>
        <div className="compte">
          {keycloak.authenticated ? (
            <>
              <span>{keycloak.tokenParsed?.given_name}</span>
              <button onClick={() => keycloak.logout({ redirectUri: window.location.origin })}>Déconnexion</button>
            </>
          ) : (
            <button onClick={() => keycloak.login()}>Se connecter</button>
          )}
        </div>
      </header>
      <main>
        <Routes>
          <Route path="/" element={<Accueil />} />
          <Route
            path="/pro/*"
            element={
              <RequireAuth roles={ROLES_PRO}>
                <PortailPro />
              </RequireAuth>
            }
          />
          <Route path="*" element={<Accueil />} />
        </Routes>
      </main>
    </>
  )
}
