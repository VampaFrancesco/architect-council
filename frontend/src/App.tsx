import { useEffect, useState } from 'react'

type BackendStatus = 'controllo…' | 'raggiungibile' | 'non raggiungibile'

// Pagina provvisoria dello scheletro (issue #5): verifica solo che il frontend
// raggiunga il backend. Le pagine vere arrivano con US27 (sessione) e US29 (live).
function App() {
  const [status, setStatus] = useState<BackendStatus>('controllo…')

  useEffect(() => {
    fetch('/actuator/health')
      .then((res) => res.json())
      .then((body: { status?: string }) =>
        setStatus(body.status === 'UP' ? 'raggiungibile' : 'non raggiungibile'),
      )
      .catch(() => setStatus('non raggiungibile'))
  }, [])

  return (
    <main>
      <h1>Architect Council</h1>
      <p>Un consiglio di agenti LLM che discute, trova un accordo e propone decisioni architetturali.</p>
      <p className={`status status-${status === 'raggiungibile' ? 'ok' : status === 'controllo…' ? 'wait' : 'ko'}`}>
        Backend: <strong>{status}</strong>
      </p>
    </main>
  )
}

export default App
