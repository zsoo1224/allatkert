// Apró, újrahasznosítható megjelenítő elemek
import Ikon from './Ikon.jsx'
import { JOG_NEVEK } from '../seged.js'

export function OldalFej({ cim, leiras, children }) {
  return (
    <header className="oldal-fej">
      <div>
        <h1>{cim}</h1>
        {leiras && <p className="oldal-leiras">{leiras}</p>}
      </div>
      {children && <div className="oldal-fej-gombok">{children}</div>}
    </header>
  )
}

export function Cimke({ cimke }) {
  return (
    <span className="cimke" style={{ '--cimke-szin': cimke.szin }}>
      <span className="pottyocska" style={{ background: cimke.szin }} />
      {cimke.nev}
    </span>
  )
}

export function JogJelveny({ jog }) {
  return <span className={'jelveny jog-' + jog.toLowerCase()}>{JOG_NEVEK[jog] ?? jog}</span>
}

const STATUSZ_SZINEK = {
  'Nem fenyegetett': 'statusz-0',
  'Mérsékelten fenyegetett': 'statusz-1',
  'Sebezhető': 'statusz-2',
  'Veszélyeztetett': 'statusz-3',
  'Súlyosan veszélyeztetett': 'statusz-4',
}

export function StatuszJelveny({ statusz }) {
  return <span className={'jelveny ' + (STATUSZ_SZINEK[statusz] ?? '')}>{statusz}</span>
}

export function Kereso({ ertek, onValtozik, placeholder = 'Keresés…' }) {
  return (
    <label className="kereso">
      <Ikon nev="kereses" meret={16} />
      <input value={ertek} onChange={(e) => onValtozik(e.target.value)} placeholder={placeholder} />
    </label>
  )
}

export function Betoltes() {
  return (
    <div className="betoltes">
      <span className="porgo" /> Betöltés…
    </div>
  )
}

export function Hiba({ uzenet }) {
  return <div className="riasztas riasztas-hiba">{uzenet}</div>
}

export function Ures({ szoveg }) {
  return <div className="ures">{szoveg}</div>
}

export function SorGombok({ onSzerkeszt, onTorol }) {
  return (
    <div className="sor-gombok">
      {onSzerkeszt && (
        <button className="ikon-gomb" onClick={onSzerkeszt} title="Szerkesztés" aria-label="Szerkesztés">
          <Ikon nev="ceruza" meret={16} />
        </button>
      )}
      {onTorol && (
        <button className="ikon-gomb ikon-gomb-veszely" onClick={onTorol} title="Törlés" aria-label="Törlés">
          <Ikon nev="kuka" meret={16} />
        </button>
      )}
    </div>
  )
}

export function UjGomb({ onClick, children }) {
  return (
    <button className="gomb gomb-fo" onClick={onClick}>
      <Ikon nev="plusz" meret={16} /> {children}
    </button>
  )
}

/** Monogram-kör az állatoknak / felhasználóknak */
export function Monogram({ nev, szin, meret = 40 }) {
  const betuk = (nev ?? '?')
    .split(' ')
    .filter((s) => !s.endsWith('.'))
    .map((s) => s[0])
    .slice(0, 2)
    .join('')
  return (
    <span className="monogram" style={{ width: meret, height: meret, background: szin, fontSize: meret * 0.38 }}>
      {betuk}
    </span>
  )
}
