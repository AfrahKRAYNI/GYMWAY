import { useCallback, useEffect, useRef, useState } from 'react'
import { QRCodeSVG } from 'qrcode.react'
import { api } from '../api'

const RENOUVELER_AVANT_MS = 30_000

export default function QrCodePage() {
  const [qrCode, setQrCode] = useState(null)
  const [maintenant, setMaintenant] = useState(Date.now())
  const [erreur, setErreur] = useState('')
  const [enCours, setEnCours] = useState(true)
  const requeteEnCours = useRef(false)
  const chargementInitialEffectue = useRef(false)

  const renouveler = useCallback(async () => {
    if (requeteEnCours.current) return

    requeteEnCours.current = true
    setEnCours(true)
    setErreur('')
    try {
      const nouveauQrCode = await api('/api/usager/qrcode')
      const expiration = Date.parse(nouveauQrCode?.expiresAt)
      if (typeof nouveauQrCode?.token !== 'string' || !Number.isFinite(expiration)) {
        throw new Error('Réponse QR-Code invalide du serveur.')
      }
      setQrCode({ token: nouveauQrCode.token, expiration })
    } catch (e) {
      setErreur(e.message)
    } finally {
      requeteEnCours.current = false
      setEnCours(false)
    }
  }, [])

  useEffect(() => {
    if (chargementInitialEffectue.current) return
    chargementInitialEffectue.current = true
    renouveler()
  }, [renouveler])

  useEffect(() => {
    if (!qrCode) return undefined
    const delai = Math.max(0, qrCode.expiration - Date.now() - RENOUVELER_AVANT_MS)
    const timeout = window.setTimeout(renouveler, delai)
    return () => window.clearTimeout(timeout)
  }, [qrCode, renouveler])

  useEffect(() => {
    const interval = window.setInterval(() => setMaintenant(Date.now()), 1000)
    return () => window.clearInterval(interval)
  }, [])

  const tempsRestant = qrCode ? Math.max(0, qrCode.expiration - maintenant) : 0
  const minutes = Math.floor(tempsRestant / 60_000)
  const secondes = Math.floor((tempsRestant % 60_000) / 1000)

  return (
    <section className="carte">
      <h1>Mon QR-Code d’accès</h1>
      {erreur && <p className="erreur" role="alert">{erreur}</p>}
      {qrCode ? (
        <>
          <QRCodeSVG
            value={qrCode.token}
            size={240}
            title="QR-Code d’accès à la salle"
          />
          <p aria-live="polite">
            {tempsRestant > 0
              ? `Valable encore ${minutes}:${String(secondes).padStart(2, '0')}`
              : 'QR-Code expiré'}
          </p>
        </>
      ) : enCours ? (
        <p>Chargement du QR-Code…</p>
      ) : null}
      <button type="button" onClick={renouveler} disabled={enCours}>
        {enCours ? 'Renouvellement en cours…' : 'Renouveler'}
      </button>
    </section>
  )
}
