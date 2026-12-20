import keycloak, { hasAnyRole } from './keycloak'

export default function RequireAuth({ roles = [], children }) {
  if (!keycloak.authenticated) {
    return (
      <section className="carte">
        <p>Vous devez être connecté pour voir cette page</p>
        <button onClick={() => keycloak.login()}>Se connecter</button>
      </section>
    )
  }
  if (roles.length > 0 && !hasAnyRole(...roles)) {
    return (
      <section className="carte">
        <p>Cette page est réservée aux professionnels</p>
      </section>
    )
  }
  return children
}
