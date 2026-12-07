import { useState } from 'react'
import { bejelentkezes } from '../api.js'
import Ikon from '../components/Ikon.jsx'

export default function LoginPage({ onSikeresBelepes }) {
  const [felhasznalonev, setFelhasznalonev] = useState('')
  const [jelszo, setJelszo] = useState('')
  const [hiba, setHiba] = useState('')
  const [tolt, setTolt] = useState(false)

  async function kuldes(esemeny) {
    esemeny.preventDefault()
    setHiba('')
    setTolt(true)
    try {
      const valasz = await bejelentkezes(felhasznalonev, jelszo)
      onSikeresBelepes(valasz)
    } catch (e) {
      setHiba(e.message)
      setTolt(false)
    }
  }

  return (
    <div className="belepes-oldal">
      <section className="belepes-kep">
        <div className="belepes-logo">
          <span className="logo-jel nagy"><Ikon nev="mancs" meret={30} /></span>
          <span>Vadon</span>
        </div>
        <div className="belepes-szlogen">
          <h1>Minden állat,<br />minden kifutó,<br /><em>egy helyen.</em></h1>
          <p>Fajok, kifutók, etetések és állatorvosi bejegyzések nyilvántartása – szerepkör alapú hozzáféréssel.</p>
        </div>
        <div className="belepes-levelek" aria-hidden="true">
          <span /><span /><span /><span />
        </div>
      </section>

      <section className="belepes-urlap-resz">
        <form className="belepes-urlap" onSubmit={kuldes}>
          <h2>Bejelentkezés</h2>
          <p className="halvany">Lépj be a munkatársi fiókoddal.</p>

          <div className="mezo">
            <label htmlFor="felhnev">Felhasználónév</label>
            <input
              id="felhnev"
              value={felhasznalonev}
              onChange={(e) => setFelhasznalonev(e.target.value)}
              autoComplete="username"
              required
              autoFocus
            />
          </div>

          <div className="mezo">
            <label htmlFor="jelszo">Jelszó</label>
            <input
              id="jelszo"
              type="password"
              value={jelszo}
              onChange={(e) => setJelszo(e.target.value)}
              autoComplete="current-password"
              required
            />
          </div>

          {hiba && <div className="riasztas riasztas-hiba">{hiba}</div>}

          <button type="submit" className="gomb gomb-fo gomb-teljes" disabled={tolt}>
            {tolt ? 'Belépés…' : 'Belépés'}
          </button>
        </form>
      </section>
    </div>
  )
}
