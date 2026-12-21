import { useState } from 'react'
import { Navigate } from 'react-router-dom'
import keycloak from '../keycloak'
import { api } from '../api'

const VIDE = { firstName: '', lastName: '', email: '', password: '' }

export default function Inscription() {
  const [form, setForm] = useState(VIDE)
  const [envoi, setEnvoi] = useState(false)
  const [erreur, setErreur] = useState(null)
  const [cree, setCree] = useState(null)

  if (keycloak.authenticated) {
    return <Navigate to="/" replace />
  }

  const modifier = (champ) => (e) => setForm({ ...form, [champ]: e.target.value })

  async function envoyer(e) {
    e.preventDefault()
    setEnvoi(true)
    setErreur(null)
    try {
      const reponse = await api('/api/usager/public/accounts', {
        method: 'POST',
        body: JSON.stringify(form),
      })
      setCree(reponse.profile)
      setForm(VIDE)
    } catch (err) {
      setErreur(err.code === 'EMAIL_ALREADY_USED' ? 'Un compte existe déjà avec cet e-mail' : err.message)
    } finally {
      setEnvoi(false)
    }
  }

  if (cree) {
    return (
      <section className="carte">
        <h1>Compte créé</h1>
        <p className="succes">Bienvenue {cree.firstName}, votre compte est prêt !</p>
        <button onClick={() => keycloak.login({ loginHint: cree.email })}>Se connecter</button>
      </section>
    )
  }

  return (
      <section className="carte">
        <h1>Créer un compte</h1>
        <form onSubmit={envoyer}>
          <label>
            Prénom
            <input value={form.firstName} onChange={modifier('firstName')} required maxLength={100} />
          </label>
          <label>
            Nom
            <input value={form.lastName} onChange={modifier('lastName')} required maxLength={100} />
          </label>
          <label>
            E-mail
            <input type="email" value={form.email} onChange={modifier('email')} required />
          </label>
          <label>
            Mot de passe (8 caractères minimum)
            <input type="password" value={form.password} onChange={modifier('password')} required minLength={8} maxLength={128} />
          </label>
          {erreur && <p className="erreur">{erreur}</p>}
          <button type="submit" disabled={envoi}>{envoi ? 'Création…' : 'Créer mon compte'}</button>
        </form>
      </section>
  )
}
