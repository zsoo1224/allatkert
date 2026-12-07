import { useState } from 'react'
import { api } from '../api.js'
import { useErtesites, useFelhasznalo } from '../components/Kornyezet.jsx'
import { Betoltes, Hiba, Kereso, OldalFej, SorGombok, Ures, UjGomb } from '../components/Elemek.jsx'
import UrlapModal from '../components/UrlapModal.jsx'
import { bejegyzesMezok } from './urlapok.js'
import { datum, egyezik, maiDatum, napokIg, useAdat } from '../seged.js'

function KovetkezoVizsgalat({ d }) {
  if (!d) return <span className="halvany">–</span>
  const nap = napokIg(d)
  let osztaly = 'napjelzo'
  let szoveg = `${nap} nap múlva`
  if (nap < 0) {
    osztaly += ' lejart'
    szoveg = `${-nap} napja esedékes`
  } else if (nap <= 3) {
    osztaly += ' surgos'
    szoveg = nap === 0 ? 'ma' : nap === 1 ? 'holnap' : szoveg
  } else if (nap > 14) {
    osztaly += ' nyugodt'
  }
  return (
    <span className={osztaly}>
      {szoveg}
      <small>{datum(d)}</small>
    </span>
  )
}

export default function Egeszsegugy() {
  const { felhasznalo, vanJoga } = useFelhasznalo()
  const { jelez, megerosit } = useErtesites()
  const admin = vanJoga('ADMIN')
  const rogzithet = admin || vanJoga('ALLATORVOS')

  const bejegyzesek = useAdat('/api/egeszsegugy')
  const allatok = useAdat(rogzithet ? '/api/allatok' : null)
  const [kereses, setKereses] = useState('')
  const [szerkesztett, setSzerkesztett] = useState(null)

  const szurt = (bejegyzesek.adat ?? []).filter((b) =>
    egyezik(b.allatNev, kereses) || egyezik(b.diagnozis, kereses) || egyezik(b.allatorvosNev, kereses),
  )

  async function mentes(ertekek) {
    if (szerkesztett.id) {
      await api.put('/api/egeszsegugy/' + szerkesztett.id, ertekek)
      jelez('Bejegyzés módosítva.')
    } else {
      await api.post('/api/egeszsegugy', ertekek)
      jelez('Bejegyzés rögzítve.')
    }
    setSzerkesztett(null)
    bejegyzesek.ujratolt()
  }

  async function torles(b) {
    if (!await megerosit('Bejegyzés törlése', `Biztosan törlöd ${b.allatNev} bejegyzését (${b.diagnozis})?`)) return
    try {
      await api.del('/api/egeszsegugy/' + b.id)
      jelez('Bejegyzés törölve.')
      bejegyzesek.ujratolt()
    } catch (e) {
      jelez(e.message, 'hiba')
    }
  }

  return (
    <>
      <OldalFej cim="Egészségügyi napló" leiras="Állatorvosi vizsgálatok, kezelések és kontrollok">
        {rogzithet && <UjGomb onClick={() => setSzerkesztett({ datum: maiDatum() })}>Új bejegyzés</UjGomb>}
      </OldalFej>

      <div className="szurosor">
        <Kereso ertek={kereses} onValtozik={setKereses} placeholder="Állat, diagnózis vagy állatorvos…" />
      </div>

      {bejegyzesek.tolt ? <Betoltes /> : bejegyzesek.hiba ? <Hiba uzenet={bejegyzesek.hiba} /> : szurt.length === 0 ? (
        <Ures szoveg="Nincs egészségügyi bejegyzés." />
      ) : (
        <div className="tabla-keret">
          <table className="tabla">
            <thead>
              <tr>
                <th>Dátum</th>
                <th>Állat</th>
                <th>Diagnózis</th>
                <th>Kezelés</th>
                <th>Következő vizsgálat</th>
                <th>Állatorvos</th>
                {rogzithet && <th />}
              </tr>
            </thead>
            <tbody>
              {szurt.map((b) => (
                <tr key={b.id}>
                  <td className="nowrap">{datum(b.datum)}</td>
                  <td><strong>{b.allatNev}</strong></td>
                  <td>{b.diagnozis}</td>
                  <td className="leiras-cella">{b.kezeles}</td>
                  <td><KovetkezoVizsgalat d={b.kovetkezoVizsgalat} /></td>
                  <td className={b.allatorvosId === felhasznalo.id ? 'en-cella' : ''}>{b.allatorvosNev}</td>
                  {rogzithet && (
                    <td>
                      {(admin || b.allatorvosId === felhasznalo.id) && (
                        <SorGombok onSzerkeszt={() => setSzerkesztett(b)} onTorol={() => torles(b)} />
                      )}
                    </td>
                  )}
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {szerkesztett && (
        <UrlapModal
          cim={szerkesztett.id ? 'Bejegyzés módosítása' : 'Új egészségügyi bejegyzés'}
          mezok={bejegyzesMezok(allatok.adat ?? [])}
          kezdo={szerkesztett}
          onMentes={mentes}
          onBezar={() => setSzerkesztett(null)}
        />
      )}
    </>
  )
}
