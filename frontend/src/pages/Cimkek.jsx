import { useState } from 'react'
import { api } from '../api.js'
import { useErtesites } from '../components/Kornyezet.jsx'
import { Betoltes, Hiba, OldalFej, SorGombok, Ures, UjGomb } from '../components/Elemek.jsx'
import UrlapModal from '../components/UrlapModal.jsx'
import { cimkeMezok } from './urlapok.js'
import { useAdat } from '../seged.js'

/** Címkék kezelése – a menüpont csak adminnak látszik, a backend is csak adminnak engedi a módosítást. */
export default function Cimkek() {
  const { jelez, megerosit } = useErtesites()
  const cimkek = useAdat('/api/cimkek')
  const allatok = useAdat('/api/allatok')
  const [szerkesztett, setSzerkesztett] = useState(null)

  const darab = {}
  for (const a of allatok.adat ?? []) for (const c of a.cimkek) darab[c.id] = (darab[c.id] ?? 0) + 1

  async function mentes(ertekek) {
    if (szerkesztett.id) {
      await api.put('/api/cimkek/' + szerkesztett.id, ertekek)
      jelez('Címke módosítva.')
    } else {
      await api.post('/api/cimkek', ertekek)
      jelez('Új címke létrehozva.')
    }
    setSzerkesztett(null)
    cimkek.ujratolt()
  }

  async function torles(c) {
    const n = darab[c.id] ?? 0
    const szoveg = n > 0
      ? `A(z) „${c.nev}” címke ${n} állaton szerepel – törléskor róluk is lekerül. Folytatod?`
      : `Biztosan törlöd a(z) „${c.nev}” címkét?`
    if (!await megerosit('Címke törlése', szoveg)) return
    try {
      await api.del('/api/cimkek/' + c.id)
      jelez('Címke törölve.')
      cimkek.ujratolt()
      allatok.ujratolt()
    } catch (e) {
      jelez(e.message, 'hiba')
    }
  }

  return (
    <>
      <OldalFej cim="Címkék" leiras="Az állatok csoportosítására szolgáló színes címkék">
        <UjGomb onClick={() => setSzerkesztett({ szin: '#2f5d43' })}>Új címke</UjGomb>
      </OldalFej>

      {cimkek.tolt ? <Betoltes /> : cimkek.hiba ? <Hiba uzenet={cimkek.hiba} /> : cimkek.adat.length === 0 ? (
        <Ures szoveg="Még nincs címke." />
      ) : (
        <div className="cimke-racs">
          {cimkek.adat.map((c) => (
            <article key={c.id} className="cimke-kartya" style={{ '--cimke-szin': c.szin }}>
              <span className="cimke-minta" />
              <div>
                <h3>{c.nev}</h3>
                <p className="halvany kicsi">{darab[c.id] ?? 0} állaton · {c.szin}</p>
              </div>
              <SorGombok onSzerkeszt={() => setSzerkesztett(c)} onTorol={() => torles(c)} />
            </article>
          ))}
        </div>
      )}

      {szerkesztett && (
        <UrlapModal
          cim={szerkesztett.id ? 'Címke szerkesztése' : 'Új címke'}
          mezok={cimkeMezok}
          kezdo={szerkesztett}
          onMentes={mentes}
          onBezar={() => setSzerkesztett(null)}
        />
      )}
    </>
  )
}
