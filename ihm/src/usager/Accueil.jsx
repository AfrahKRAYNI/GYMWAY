import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import keycloak from '../keycloak'
import { api } from '../api'
import { nomsDesServices } from './salle'

function formaterDate(date) {
  return new Date(date).toLocaleString('fr-FR', {
    weekday: 'long',
    day: 'numeric',
    month: 'long',
    hour: '2-digit',
    minute: '2-digit',
  })
}

function MesSeances() {
  const [seances, setSeances] = useState(null)
  const [erreur, setErreur] = useState('')

  useEffect(() => {
    api('/api/usager/bookings')
      .then(setSeances)
      .catch((e) => setErreur(e.message))
  }, [])

  if (erreur) {
    return <p className="erreur">{erreur}</p>
  }
  if (seances === null) {
    return <p>Chargement…</p>
  }
  if (seances.length === 0) {
    return (
      <p>
        Aucune séance réservée. <Link to="/planning">Voir le planning</Link>
      </p>
    )
  }

  return seances.map((seance) => (
    <div key={seance.bookingId} className="formule">
      <div>
        <strong>{seance.title}</strong> - {nomsDesServices([seance.type])}
        <br />
        <small>{formaterDate(seance.startAt)}</small>
      </div>
    </div>
  ))
}

export default function Accueil() {
  const prenom = keycloak.tokenParsed?.given_name

  if (!keycloak.authenticated) {
    return (
      <section className="carte">
        <h1>GYMWAY</h1>
        <p>Bienvenue sur le portail des salles GYMWAY</p>
      </section>
    )
  }

  return (
    <section className="carte">
      <h1>Bonjour {prenom} !</h1>
      <h2>Mes prochaines séances</h2>
      <MesSeances />
    </section>
  )
}
