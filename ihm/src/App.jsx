import { NavLink, Route, Routes } from 'react-router-dom'
import keycloak, { hasAnyRole } from './keycloak'
import RequireAuth from './RequireAuth'
import Accueil from './usager/Accueil'
import Inscription from './usager/Inscription'
import Profil from './usager/Profil'
import Abonnement from './usager/Abonnement'
import Planning from './usager/Planning'
import QrCodePage from './usager/QrCodePage'
import PortailPro from './pro/PortailPro'

const ROLES_PRO = ['coach', 'trainer', 'physio']

export default function App() {
  return (
    <>
      <header>
        <span className="marque">GYMWAY</span>
        <nav>
          <NavLink to="/" end>Accueil</NavLink>
          {keycloak.authenticated && <NavLink to="/profil">Mon profil</NavLink>}
          {keycloak.authenticated && <NavLink to="/abonnement">Mon abonnement</NavLink>}
          {keycloak.authenticated && <NavLink to="/planning">Planning</NavLink>}
          {keycloak.authenticated && <NavLink to="/qrcode">Mon QR-Code</NavLink>}
          {hasAnyRole(...ROLES_PRO) && <NavLink to="/pro">Portail pro</NavLink>}
        </nav>
        <div className="compte">
          {keycloak.authenticated ? (
            <>
              <span>{keycloak.tokenParsed?.given_name}</span>
              <button onClick={() => keycloak.logout({ redirectUri: window.location.origin })}>Déconnexion</button>
            </>
          ) : (
            <>
              <NavLink to="/inscription">Créer un compte</NavLink>
              <button onClick={() => keycloak.login()}>Se connecter</button>
            </>
          )}
        </div>
      </header>
      <main>
        <Routes>
          <Route path="/" element={<Accueil />} />
          <Route path="/inscription" element={<Inscription />} />
          <Route
            path="/profil"
            element={
              <RequireAuth>
                <Profil />
              </RequireAuth>
            }
          />
          <Route
            path="/abonnement"
            element={
              <RequireAuth>
                <Abonnement />
              </RequireAuth>
            }
          />
          <Route
            path="/planning"
            element={
              <RequireAuth>
                <Planning />
              </RequireAuth>
            }
          />
          <Route
            path="/qrcode"
            element={
              <RequireAuth>
                <QrCodePage />
              </RequireAuth>
            }
          />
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
