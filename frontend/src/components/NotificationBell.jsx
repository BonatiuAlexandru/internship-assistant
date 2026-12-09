import { useEffect, useState } from 'react'

const API = 'http://localhost:8080/api'
const WS_URL = 'ws://localhost:8080/ws/notifications?userId=1'

export default function NotificationBell() {
  const [notifications, setNotifications] = useState([])
  const [open, setOpen] = useState(false)

  useEffect(() => {
    // 1. Notificările vechi, aduse o singură dată prin HTTP
    fetch(`${API}/users/1/notifications`)
      .then((response) => response.json())
      .then((data) => setNotifications(data))

    // 2. Conexiunea WebSocket: serverul ne trimite singur notificările noi
    const socket = new WebSocket(WS_URL)
    socket.onmessage = (event) => {
      const notification = JSON.parse(event.data)
      setNotifications((current) => [notification, ...current])
    }

    // 3. Când componenta dispare, închidem conexiunea
    return () => socket.close()
  }, [])

  const unread = notifications.filter((n) => !n.read).length

  async function markRead(id) {
    await fetch(`${API}/notifications/${id}/read`, { method: 'PATCH' })
    setNotifications((current) =>
      current.map((n) => (n.id === id ? { ...n, read: true } : n))
    )
  }

  return (
    <div className="relative">
      <button
        onClick={() => setOpen(!open)}
        className="relative rounded-lg px-3 py-2 text-xl hover:bg-slate-100"
      >
        🔔
        {unread > 0 && (
          <span className="absolute -right-1 -top-1 rounded-full bg-red-500 px-1.5 text-xs font-bold text-white">
            {unread}
          </span>
        )}
      </button>

      {open && (
        <div className="absolute right-0 z-10 mt-2 w-80 rounded-xl bg-white p-2 shadow-lg">
          {notifications.length === 0 && (
            <p className="p-3 text-sm text-slate-500">Nicio notificare încă.</p>
          )}
          {notifications.map((n) => (
            <button
              key={n.id}
              onClick={() => markRead(n.id)}
              className={
                'block w-full rounded-lg p-3 text-left text-sm hover:bg-slate-50 ' +
                (n.read ? 'text-slate-500' : 'font-medium text-slate-900')
              }
            >
              {n.message}
            </button>
          ))}
        </div>
      )}
    </div>
  )
}