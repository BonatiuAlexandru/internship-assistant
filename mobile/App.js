import { useEffect, useState } from 'react'
import {
  Alert,
  FlatList,
  Pressable,
  RefreshControl,
  StyleSheet,
  Text,
  View,
} from 'react-native'
import { SafeAreaProvider, useSafeAreaInsets } from 'react-native-safe-area-context'

// ATENȚIE: pe telefon "localhost" nu merge. Pune adresa IPv4 a calculatorului (din ipconfig).
const HOST = '192.168.1.208'
const API = `http://${HOST}:8080/api`
const WS_URL = `ws://${HOST}:8080/ws/notifications?userId=1`

const STAGE_LABELS = {
  SAVED: 'Salvat',
  APPLIED: 'Aplicat',
  INTERVIEW: 'Interviu',
  OFFER: 'Ofertă',
  REJECTED: 'Respins',
}

// O funcție mică pentru toate cererile către backend
async function api(path, options) {
  const response = await fetch(API + path, {
    headers: { 'Content-Type': 'application/json' },
    ...options,
  })
  const body = await response.json()
  if (!response.ok) {
    throw new Error(body.error || 'Ceva nu a mers')
  }
  return body
}

// ---------- Ecranul 1: joburi cu potrivire + buton Salvează ----------
function JobsScreen() {
  const [matches, setMatches] = useState([])
  const [refreshing, setRefreshing] = useState(false)

  async function load() {
    setRefreshing(true)
    try {
      setMatches(await api('/users/1/matches'))
    } catch (e) {
      Alert.alert('Eroare', e.message)
    } finally {
      setRefreshing(false)
    }
  }

  useEffect(() => {
    load()
  }, [])

  async function save(jobId) {
    try {
      await api('/users/1/applications', {
        method: 'POST',
        body: JSON.stringify({ jobId }),
      })
      Alert.alert('Salvat', 'Jobul a fost adăugat în aplicațiile tale.')
    } catch (e) {
      Alert.alert('Nu s-a putut salva', e.message)
    }
  }

  return (
    <FlatList
      data={matches}
      keyExtractor={(item) => String(item.job.id)}
      contentContainerStyle={styles.list}
      refreshControl={<RefreshControl refreshing={refreshing} onRefresh={load} />}
      renderItem={({ item }) => (
        <View style={styles.card}>
          <View style={styles.row}>
            <Text style={styles.cardTitle}>{item.job.title}</Text>
            <Text style={styles.badge}>{Math.round(item.matchPercent)}%</Text>
          </View>
          <Text style={styles.muted}>
            {item.job.companyName}
            {item.job.location ? ` · ${item.job.location}` : ''}
            {item.job.remote ? ' · Remote' : ''}
          </Text>
          <Pressable style={styles.button} onPress={() => save(item.job.id)}>
            <Text style={styles.buttonText}>Salvează</Text>
          </Pressable>
        </View>
      )}
    />
  )
}

// ---------- Ecranul 2: aplicațiile mele ----------
function ApplicationsScreen() {
  const [applications, setApplications] = useState([])
  const [refreshing, setRefreshing] = useState(false)

  async function load() {
    setRefreshing(true)
    try {
      setApplications(await api('/users/1/applications'))
    } catch (e) {
      Alert.alert('Eroare', e.message)
    } finally {
      setRefreshing(false)
    }
  }

  useEffect(() => {
    load()
  }, [])

  return (
    <FlatList
      data={applications}
      keyExtractor={(item) => String(item.id)}
      contentContainerStyle={styles.list}
      refreshControl={<RefreshControl refreshing={refreshing} onRefresh={load} />}
      renderItem={({ item }) => (
        <View style={styles.card}>
          <View style={styles.row}>
            <Text style={styles.cardTitle}>{item.jobTitle}</Text>
            <Text style={styles.stage}>{STAGE_LABELS[item.stage]}</Text>
          </View>
          <Text style={styles.muted}>{item.companyName}</Text>
          {item.matchScore != null && (
            <Text style={styles.score}>Scor AI: {item.matchScore}</Text>
          )}
        </View>
      )}
    />
  )
}

// ---------- Ecranul 3: notificări ----------
function NotificationsScreen({ notifications, onRead }) {
  return (
    <FlatList
      data={notifications}
      keyExtractor={(item) => String(item.id)}
      contentContainerStyle={styles.list}
      ListEmptyComponent={<Text style={styles.muted}>Nicio notificare încă.</Text>}
      renderItem={({ item }) => (
        <Pressable style={styles.card} onPress={() => onRead(item.id)}>
          <Text style={item.read ? styles.muted : styles.unread}>{item.message}</Text>
        </Pressable>
      )}
    />
  )
}

// ---------- Aplicația: meniul de jos + notificările live ----------
function Main() {
  // insets = spațiul ocupat de bara de stare (sus) și de butoanele telefonului (jos)
  const insets = useSafeAreaInsets()
  const [tab, setTab] = useState('jobs')
  const [notifications, setNotifications] = useState([])

  useEffect(() => {
    api('/users/1/notifications')
      .then((data) => setNotifications(data))
      .catch(() => {})

    // WebSocket: serverul ne trimite singur notificările noi
    const socket = new WebSocket(WS_URL)
    socket.onmessage = (event) => {
      const notification = JSON.parse(event.data)
      setNotifications((current) => [notification, ...current])
    }
    return () => socket.close()
  }, [])

  async function markRead(id) {
    try {
      await fetch(`${API}/notifications/${id}/read`, { method: 'PATCH' })
      setNotifications((current) =>
        current.map((n) => (n.id === id ? { ...n, read: true } : n))
      )
    } catch (e) {
      Alert.alert('Eroare', e.message)
    }
  }

  const unread = notifications.filter((n) => !n.read).length

  const tabs = [
    { key: 'jobs', label: 'Joburi' },
    { key: 'applications', label: 'Aplicații' },
    { key: 'notifications', label: unread > 0 ? `Notificări (${unread})` : 'Notificări' },
  ]

  return (
    <View style={[styles.screen, { paddingTop: insets.top + 8 }]}>
      <Text style={styles.title}>Internship Assistant</Text>

      <View style={styles.content}>
        {tab === 'jobs' && <JobsScreen />}
        {tab === 'applications' && <ApplicationsScreen />}
        {tab === 'notifications' && (
          <NotificationsScreen notifications={notifications} onRead={markRead} />
        )}
      </View>

      <View style={[styles.tabBar, { paddingBottom: insets.bottom + 8 }]}>
        {tabs.map((t) => (
          <Pressable key={t.key} style={styles.tab} onPress={() => setTab(t.key)}>
            <Text style={tab === t.key ? styles.tabActive : styles.tabText}>{t.label}</Text>
          </Pressable>
        ))}
      </View>
    </View>
  )
}

// Componenta de la rădăcină: oferă insets-urile tuturor ecranelor
export default function App() {
  return (
    <SafeAreaProvider>
      <Main />
    </SafeAreaProvider>
  )
}

const styles = StyleSheet.create({
  screen: { flex: 1, backgroundColor: '#f8fafc' },
  title: { fontSize: 22, fontWeight: 'bold', color: '#0f172a', paddingHorizontal: 16, paddingBottom: 8 },
  content: { flex: 1 },
  list: { padding: 16, gap: 12 },
  card: { backgroundColor: 'white', borderRadius: 12, padding: 16, elevation: 2 },
  row: { flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center' },
  cardTitle: { fontSize: 17, fontWeight: '600', color: '#0f172a', flexShrink: 1 },
  muted: { color: '#64748b', marginTop: 4 },
  unread: { color: '#0f172a', fontWeight: '600' },
  badge: { backgroundColor: '#d1fae5', color: '#047857', fontWeight: '600', paddingHorizontal: 10, paddingVertical: 2, borderRadius: 999 },
  stage: { backgroundColor: '#e0e7ff', color: '#4338ca', fontWeight: '600', paddingHorizontal: 10, paddingVertical: 2, borderRadius: 999 },
  score: { color: '#047857', marginTop: 8, fontWeight: '600' },
  button: { backgroundColor: '#4f46e5', borderRadius: 8, paddingVertical: 10, alignItems: 'center', marginTop: 12 },
  buttonText: { color: 'white', fontWeight: '600' },
  tabBar: { flexDirection: 'row', backgroundColor: 'white', borderTopWidth: 1, borderTopColor: '#e2e8f0' },
  tab: { flex: 1, alignItems: 'center', paddingVertical: 14 },
  tabText: { color: '#64748b' },
  tabActive: { color: '#4f46e5', fontWeight: 'bold' },
})
