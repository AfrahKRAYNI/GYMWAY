import useCoachNotifications from './useCoachNotifications'

const LIBELLES = {
  NEW_BOOKING: 'Nouvelle inscription',
  EMPTY_SESSION: 'Séance sans inscrit',
}

function dateHeure(instant) {
  return new Date(instant).toLocaleString('fr-FR', {
    day: '2-digit',
    month: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
  })
}

export default function PortailPro() {
  const { notifications, connected, clear } = useCoachNotifications()

  return (
    <section className="carte">
      <h1>Portail professionnels</h1>
      <p className={connected ? 'succes' : 'erreur'}>
        {connected ? 'Notifications en direct activées' : 'Connexion aux notifications…'}
      </p>

      {notifications.length === 0 ? (
        <p>Aucune notification pour le moment</p>
      ) : (
        <ul className="notifications">
          {notifications.map((n) => (
            <li key={n.eventId} className={n.kind === 'EMPTY_SESSION' ? 'notification alerte' : 'notification'}>
              <div>
                <strong>{LIBELLES[n.kind] ?? n.kind}</strong>
                <time>{dateHeure(n.occurredAt)}</time>
              </div>
              <p>{n.message}</p>
            </li>
          ))}
        </ul>
      )}

      {notifications.length > 0 && (
        <p>
          <button onClick={clear}>Effacer l'historique</button>
        </p>
      )}
    </section>
  )
}
