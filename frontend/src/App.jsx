import { useEffect, useState } from 'react'
import { api, onMunkamenetLejart } from './api.js'
import { ErtesitesProvider, FelhasznaloProvider, useErtesites } from './components/Kornyezet.jsx'
import Ikon from './components/Ikon.jsx'
import { JogJelveny, Monogram } from './components/Elemek.jsx'
import LoginPage from './pages/LoginPage.jsx'
import Attekintes from './pages/Attekintes.jsx'
import Allatok from './pages/Allatok.jsx'
import Fajok from './pages/Fajok.jsx'
import Kifutok from './pages/Kifutok.jsx'
import Etetesek from './pages/Etetesek.jsx'
import Egeszsegugy from './pages/Egeszsegugy.jsx'
import Cimkek from './pages/Cimkek.jsx'
import Felhasznalok from './pages/Felhasznalok.jsx'

// A menüpontok; a "jog" mezővel rendelkezőket csak az adott jogosultsággal látja a felhasználó.
// (A valódi védelem a backendben van – ez csak a felületet igazítja a szerepkörhöz.)
const OLDALAK = [
  { kulcs: 'attekintes', cim: 'Áttekintés', ikon: 'attekintes', Komponens: Attekintes },
  { kulcs: 'allatok', cim: 'Állatok', ikon: 'mancs', Komponens: Allatok },
  { kulcs: 'fajok', cim: 'Fajok', ikon: 'konyv', Komponens: Fajok },
  { kulcs: 'kifutok', cim: 'Kifutók', ikon: 'terkep', Komponens: Kifutok },
  { kulcs: 'etetesek', cim: 'Etetési napló', ikon: 'evoeszkoz', Komponens: Etetesek },
  { kulcs: 'egeszsegugy', cim: 'Egészségügy', ikon: 'pulzus', Komponens: Egeszsegugy },
  { kulcs: 'cimkek', cim: 'Címkék', ikon: 'cimke', Komponens: Cimkek, jog: 'ADMIN' },
  { kulcs: 'felhasznalok', cim: 'Felhasználók', ikon: 'emberek', Komponens: Felhasznalok, jog: 'ADMIN' },
]

function hashOldal() {
  return window.location.hash.replace('#/', '') || 'attekintes'
}

function betoltottFelhasznalo() {
  try {
    return JSON.parse(localStorage.getItem('felhasznalo'))
  } catch {
    return null
  }
}

export default function App() {
  return (
    <ErtesitesProvider>
      <Alkalmazas />
    </ErtesitesProvider>
  )
}

function Alkalmazas() {
  const [felhasznalo, setFelhasznalo] = useState(() =>
    localStorage.getItem('token') ? betoltottFelhasznalo() : null,
  )
  const { jelez } = useErtesites()

  function belepes({ token, felhasznalo: f }) {
    localStorage.setItem('token', token)
    localStorage.setItem('felhasznalo', JSON.stringify(f))
    setFelhasznalo(f)
  }

  function kilepes() {
    localStorage.removeItem('token')
    localStorage.removeItem('felhasznalo')
    setFelhasznalo(null)
    window.location.hash = ''
  }

  // Lejárt token esetén automatikus kijelentkeztetés
  useEffect(() => {
    onMunkamenetLejart(() => {
      kilepes()
      jelez('Lejárt a munkamenet, kérlek jelentkezz be újra.', 'hiba')
    })
  }, [jelez])

  // Induláskor ellenőrizzük, hogy a tárolt token még érvényes-e (és frissítjük a felhasználó adatait)
  useEffect(() => {
    if (!localStorage.getItem('token')) return
    api.get('/api/en')
      .then((f) => {
        localStorage.setItem('felhasznalo', JSON.stringify(f))
        setFelhasznalo(f)
      })
      .catch(() => {})
  }, [])

  if (!felhasznalo) {
    return <LoginPage onSikeresBelepes={belepes} />
  }

  return (
    <FelhasznaloProvider felhasznalo={felhasznalo}>
      <Elrendezes felhasznalo={felhasznalo} onKilepes={kilepes} />
    </FelhasznaloProvider>
  )
}

function Elrendezes({ felhasznalo, onKilepes }) {
  const [oldal, setOldal] = useState(hashOldal)
  const [menuNyitva, setMenuNyitva] = useState(false)

  useEffect(() => {
    const valtozas = () => {
      setOldal(hashOldal())
      setMenuNyitva(false)
    }
    window.addEventListener('hashchange', valtozas)
    return () => window.removeEventListener('hashchange', valtozas)
  }, [])

  const lathato = OLDALAK.filter((o) => !o.jog || felhasznalo.jogosultsagok.includes(o.jog))
  const aktualis = lathato.find((o) => o.kulcs === oldal) ?? lathato[0]
  const navigal = (kulcs) => {
    window.location.hash = '#/' + kulcs
  }

  return (
    <div className={'keret' + (menuNyitva ? ' menu-nyitva' : '')}>
      <aside className="oldalsav">
        <div className="logo">
          <span className="logo-jel"><Ikon nev="mancs" meret={22} /></span>
          <div>
            <strong>Vadon</strong>
            <small>állatkerti nyilvántartó</small>
          </div>
        </div>

        <nav className="menu">
          {lathato.map((o) => (
            <a
              key={o.kulcs}
              href={'#/' + o.kulcs}
              className={'menu-elem' + (o.kulcs === aktualis.kulcs ? ' aktiv' : '')}
              aria-current={o.kulcs === aktualis.kulcs ? 'page' : undefined}
            >
              <Ikon nev={o.ikon} />
              <span>{o.cim}</span>
              {o.jog && <Ikon nev="lakat" meret={13} className="menu-lakat" />}
            </a>
          ))}
        </nav>

        <div className="profil">
          <Monogram nev={felhasznalo.nev} szin="#f2c879" meret={38} />
          <div className="profil-adatok">
            <strong>{felhasznalo.nev}</strong>
            <div className="profil-jogok">
              {felhasznalo.jogosultsagok.map((j) => <JogJelveny key={j} jog={j} />)}
            </div>
          </div>
          <button className="ikon-gomb profil-kilepes" onClick={onKilepes} title="Kijelentkezés" aria-label="Kijelentkezés">
            <Ikon nev="kilepes" />
          </button>
        </div>
      </aside>

      <button className="menu-kapcsolo" onClick={() => setMenuNyitva((m) => !m)} aria-label="Menü">
        <Ikon nev="menu" />
      </button>

      <main className="tartalom" key={aktualis.kulcs}>
        <aktualis.Komponens navigal={navigal} />
      </main>
    </div>
  )
}
