import { useEffect, useState } from 'react'
import { api } from '../api'
import { SALLE_ID, nomsDesServices } from './salle'

function formaterPrix(priceCents) {
  const euros = (priceCents / 100).toFixed(2).replace('.', ',')
  return euros + ' € / mois'
}

function formaterDate(date) {
  return new Date(date).toLocaleDateString('fr-FR')
}

export default function Abonnement() {
  const [abonnement, setAbonnement] = useState(null)
  const [formules, setFormules] = useState([])
  const [message, setMessage] = useState('')
  const [erreur, setErreur] = useState('')
  const [enCours, setEnCours] = useState(false)

  async function charger() {
    try {
      const monAbonnement = await api('/api/usager/subscriptions/me?gymId=' + SALLE_ID)
      setAbonnement(monAbonnement)
    } catch (e) {
      if (e.status === 404) {
        setAbonnement(null)
      } else {
        setErreur(e.message)
      }
    }

    try {
      const liste = await api('/api/usager/plans?gymId=' + SALLE_ID)
      setFormules(liste)
    } catch (e) {
      setErreur(e.message)
    }
  }

  useEffect(() => {
    charger()
  }, [])

  async function souscrire(planId) {
    setMessage('')
    setErreur('')
    setEnCours(true)
    try {
      await api('/api/usager/subscriptions', {
        method: 'POST',
        body: JSON.stringify({ gymId: SALLE_ID, planId: planId }),
      })
      setMessage('Votre abonnement est activé')
      await charger()
    } catch (e) {
      setErreur(e.message)
    }
    setEnCours(false)
  }

  return (
    <section className="carte">
      <h1>Mon abonnement</h1>

      {abonnement && (
        <dl>
          <dt>Formule</dt>
          <dd>{abonnement.planName}</dd>
          <dt>Comprend</dt>
          <dd>{nomsDesServices(abonnement.services)}</dd>
          <dt>Valable</dt>
          <dd>du {formaterDate(abonnement.startDate)} au {formaterDate(abonnement.endDate)}</dd>
        </dl>
      )}

      {!abonnement && (
        <>
          <p>Vous n'avez pas encore d'abonnement dans cette salle. Choisissez une formule :</p>
          {formules.map((formule) => (
            <div key={formule.id} className="formule">
              <div>
                <strong>{formule.name}</strong> - {formaterPrix(formule.priceCents)}
                <br />
                <small>{nomsDesServices(formule.services)}</small>
              </div>
              <button disabled={enCours} onClick={() => souscrire(formule.id)}>Souscrire</button>
            </div>
          ))}
        </>
      )}

      {message && <p className="succes">{message}</p>}
      {erreur && <p className="erreur">{erreur}</p>}
    </section>
  )
}