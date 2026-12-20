import { useEffect, useState } from 'react'
import { api } from '../api'

export default function Profil() {
  const [profil, setProfil] = useState(null)
  const [erreur, setErreur] = useState(null)

  useEffect(() => {
    api('/api/usager/me')
      .then(setProfil)
      .catch((err) => setErreur(err.status === 404 ? 'Aucun profil GYMWAY pour ce compte.' : err.message))
  }, [])

  if (erreur) {
    return <section className="carte"><p className="erreur">{erreur}</p></section>
  }
  if (!profil) {
    return <section className="carte"><p>Chargement…</p></section>
  }

  return (
    <section className="carte">
      <h1>Mon profil</h1>
      <dl>
        <dt>Prénom</dt>
        <dd>{profil.firstName}</dd>
        <dt>Nom</dt>
        <dd>{profil.lastName}</dd>
        <dt>E-mail</dt>
        <dd>{profil.email}</dd>
        <dt>Membre depuis</dt>
        <dd>{new Date(profil.createdAt).toLocaleDateString('fr-FR')}</dd>
      </dl>
    </section>
  )
}
