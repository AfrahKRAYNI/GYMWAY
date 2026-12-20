import { useEffect, useState } from 'react'
import keycloak from '../keycloak'

const MAX_NOTIFICATIONS = 50
const RECONNECT_DELAY_MS = 5000

export default function useCoachNotifications() {
  const [notifications, setNotifications] = useState([])
  const [connected, setConnected] = useState(false)

  useEffect(() => {
    let socket
    let retry
    let stopped = false

    async function connect() {
      try {
        await keycloak.updateToken(30)
      } catch {
        keycloak.login()
        return
      }
      if (stopped) return

      const protocol = window.location.protocol === 'https:' ? 'wss' : 'ws'
      const token = encodeURIComponent(keycloak.token)
      socket = new WebSocket(`${protocol}://${window.location.host}/ws/notifications?access_token=${token}`)

      socket.onopen = () => setConnected(true)
      socket.onmessage = (event) => {
        const notification = JSON.parse(event.data)
        setNotifications((list) => [notification, ...list].slice(0, MAX_NOTIFICATIONS))
      }
      socket.onclose = () => {
        setConnected(false)
        if (!stopped) retry = setTimeout(connect, RECONNECT_DELAY_MS)
      }
    }

    connect()
    return () => {
      stopped = true
      clearTimeout(retry)
      socket?.close()
    }
  }, [])

  return { notifications, connected }
}
