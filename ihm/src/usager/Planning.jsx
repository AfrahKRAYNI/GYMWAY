import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../api'
import { SALLE_ID, nomsDesServices } from './salle'

function formaterDate(date) {
  return new Date(date).toLocaleString('fr-FR', {
    weekday: 'long',
    day: 'numeric',
    month: 'long',
    hour: '2-digit',
    minute: '2-digit',
  })
}

export default function Planning() {
  const [seances, setSeances] = useState([])
  const [message, setMessage] = useState('')
  const [erreur, setErreur] = useState('')
  const [codeErreur, setCodeErreur] = useState('')
  const [enCours, setEnCours] = useState(false)

  async function charger() {
    try {
      const liste = await api('/api/usager/sessions?gymId=' + SALLE_ID)
      setSeances(liste)
    } catch (e) {
      setErreur(e.message)
    }
  }

  useEffect(() => {
    charger()
  }, [])

  async function reserver(seance) {
    setMessage('')
    setErreur('')
    setCodeErreur('')
    setEnCours(true)
    try {
      await api('/api/usager/bookings', {
        method: 'POST',
        body: JSON.stringify({ sessionId: seance.id, gymId: SALLE_ID }),
      })
      setMessage('Inscription confirmée : ' + seance.title + ', ' + formaterDate(seance.startAt))
    } catch (e) {
      setErreur(e.message)
      setCodeErreur(e.code)
    }
    await charger()
    setEnCours(false)
  }

  return (
    <section className="carte">
      <h1>Planning de la semaine</h1>

      {message && <p className="succes">{message}</p>}
      {erreur && (
        <p className="erreur">
          {erreur}
          {codeErreur === 'NO_ACTIVE_SUBSCRIPTION' && (
            <>
              {' '}
              <Link to="/abonnement">Choisir une formule</Link>
            </>
          )}
        </p>
      )}

      {seances.length === 0 && <p>Aucune séance prévue cette semaine</p>}

      {seances.map((seance) => (
        <div key={seance.id} className="formule">
          <div>
            <strong>{seance.title}</strong> - {nomsDesServices([seance.type])}
            <br />
            <small>{formaterDate(seance.startAt)}</small>
            <br />
            <small>{seance.remainingPlaces} place(s) restante(s) sur {seance.capacity}</small>
          </div>
          {seance.remainingPlaces > 0 ? (
            <button disabled={enCours} onClick={() => reserver(seance)}>Réserver</button>
          ) : (
            <span className="erreur">Complet</span>
          )}
        </div>
      ))}
    </section>
  )
}