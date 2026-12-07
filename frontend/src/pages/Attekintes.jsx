import { useFelhasznalo } from '../components/Kornyezet.jsx'
import { Betoltes, Hiba, Ures } from '../components/Elemek.jsx'
import Ikon from '../components/Ikon.jsx'
import { datum, idopont, napokIg, useAdat, zonaSzin } from '../seged.js'

function napszak() {
  const ora = new Date().getHours()
  if (ora < 10) return 'Jó reggelt'
  if (ora < 18) return 'Jó napot'
  return 'Jó estét'
}

export default function Attekintes({ navigal }) {
  const { felhasznalo, vanJoga } = useFelhasznalo()
  const stat = useAdat('/api/statisztika')
  const kifutok = useAdat('/api/kifutok')

  if (stat.tolt) return <Betoltes />
  if (stat.hiba) return <Hiba uzenet={stat.hiba} />

  const s = stat.adat
  const maxZona = Math.max(1, ...s.zonak.map((z) => z.allatok))
  const sajatKifutok = (kifutok.adat ?? []).filter((k) => k.gondozok.some((g) => g.id === felhasznalo.id))
  const keresztnev = felhasznalo.nev.split(' ').filter((r) => !r.endsWith('.')).slice(-1)[0]

  return (
    <div className="attekintes">
      <header className="udvozles">
        <p className="udvozles-datum">
          {new Date().toLocaleDateString('hu-HU', { weekday: 'long', year: 'numeric', month: 'long', day: 'numeric' })}
        </p>
        <h1>{napszak()}, {keresztnev}!</h1>
      </header>

      <div className="stat-racs">
        <StatKartya cim="Állatok" ertek={s.allatokSzama} ikon="mancs" onClick={() => navigal('allatok')} />
        <StatKartya cim="Fajok" ertek={s.fajokSzama} ikon="konyv" onClick={() => navigal('fajok')} />
        <StatKartya cim="Kifutók" ertek={s.kifutokSzama} ikon="terkep" onClick={() => navigal('kifutok')} />
        <StatKartya cim="Mai etetések" ertek={s.maiEtetesek} ikon="evoeszkoz" kiemelt onClick={() => navigal('etetesek')} />
      </div>

      {vanJoga('GONDOZO') && (
        <section className="panel sajat-panel">
          <h2>A te kifutóid</h2>
          {sajatKifutok.length === 0 ? (
            <p className="halvany">Jelenleg nem vagy beosztva egyik kifutóhoz sem.</p>
          ) : (
            <div className="sajat-kifutok">
              {sajatKifutok.map((k) => (
                <span key={k.id} className="sajat-kifuto" style={{ '--zona': zonaSzin(k.zona) }}>
                  {k.nev} <small>{k.zona}</small>
                </span>
              ))}
            </div>
          )}
          <p className="halvany kicsi">Etetést csak ezekben a kifutókban élő állatoknak rögzíthetsz.</p>
        </section>
      )}

      <div className="attekintes-racs">
        <section className="panel">
          <h2>Állatok zónánként</h2>
          {s.zonak.length === 0 ? <Ures szoveg="Még nincsenek állatok." /> : (
            <ul className="savdiagram">
              {s.zonak.map((z) => (
                <li key={z.zona}>
                  <span className="sav-cimke">{z.zona}</span>
                  <span className="sav-sin">
                    <span
                      className="sav"
                      style={{ width: `${(z.allatok / maxZona) * 100}%`, background: zonaSzin(z.zona) }}
                    />
                  </span>
                  <span className="sav-ertek">{z.allatok}</span>
                </li>
              ))}
            </ul>
          )}
        </section>

        <section className="panel">
          <h2>Közelgő kontrollvizsgálatok <small>14 napon belül</small></h2>
          {s.kozelgoVizsgalatok.length === 0 ? <Ures szoveg="Nincs közelgő vizsgálat." /> : (
            <ul className="lista">
              {s.kozelgoVizsgalatok.map((b) => {
                const nap = napokIg(b.kovetkezoVizsgalat)
                return (
                  <li key={b.id}>
                    <div>
                      <strong>{b.allatNev}</strong>
                      <span className="halvany">{b.diagnozis}</span>
                    </div>
                    <span className={'napjelzo' + (nap <= 3 ? ' surgos' : '')}>
                      <Ikon nev="naptar" meret={14} />
                      {nap === 0 ? 'ma' : nap === 1 ? 'holnap' : `${nap} nap`}
                      <small>{datum(b.kovetkezoVizsgalat)}</small>
                    </span>
                  </li>
                )
              })}
            </ul>
          )}
        </section>

        <section className="panel panel-szeles">
          <h2>Legutóbbi etetések</h2>
          {s.legutobbiEtetesek.length === 0 ? <Ures szoveg="Még nincs rögzített etetés." /> : (
            <ul className="lista">
              {s.legutobbiEtetesek.map((e) => (
                <li key={e.id}>
                  <div>
                    <strong>{e.allatNev}</strong>
                    <span className="halvany">{e.fajNev} · {e.takarmany}, {e.mennyisegKg} kg</span>
                  </div>
                  <div className="jobbra">
                    <span>{idopont(e.idopont)}</span>
                    <small className="halvany">{e.gondozoNev}</small>
                  </div>
                </li>
              ))}
            </ul>
          )}
        </section>
      </div>
    </div>
  )
}

function StatKartya({ cim, ertek, ikon, kiemelt, onClick }) {
  return (
    <button className={'stat-kartya' + (kiemelt ? ' kiemelt' : '')} onClick={onClick}>
      <span className="stat-ikon"><Ikon nev={ikon} meret={20} /></span>
      <span className="stat-ertek">{ertek}</span>
      <span className="stat-cim">{cim}</span>
    </button>
  )
}
