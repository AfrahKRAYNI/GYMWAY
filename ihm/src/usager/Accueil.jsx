import keycloak from '../keycloak'

export default function Accueil() {
  const prenom = keycloak.tokenParsed?.given_name

  return (
    <section className="carte">
      <h1>GYMWAY</h1>
      {prenom ? <p>Bonjour {prenom} !</p> : <p>Bienvenue sur le portail des salles GYMWAY</p>}
    </section>
  )
}
