import { useState } from 'react'
import { api } from '../api.js'
import { useErtesites, useFelhasznalo } from '../components/Kornyezet.jsx'
import { Betoltes, Hiba, Kereso, OldalFej, SorGombok, StatuszJelveny, Ures, UjGomb } from '../components/Elemek.jsx'
import UrlapModal from '../components/UrlapModal.jsx'
import { fajMezok } from './urlapok.js'
import { egyezik, useAdat } from '../seged.js'

export default function Fajok() {
  const { vanJoga } = useFelhasznalo()
  const { jelez, megerosit } = useErtesites()
  const fajok = useAdat('/api/fajok')
  const allatok = useAdat('/api/allatok')
  const [kereses, setKereses] = useState('')
  const [szerkesztett, setSzerkesztett] = useState(null)

  const admin = vanJoga('ADMIN')

  const darab = {}
  for (const a of allatok.adat ?? []) darab[a.fajId] = (darab[a.fajId] ?? 0) + 1

  const szurt = (fajok.adat ?? []).filter((f) => egyezik(f.nev, kereses) || egyezik(f.latinNev, kereses))

  async function mentes(ertekek) {
    if (szerkesztett.id) {
      await api.put('/api/fajok/' + szerkesztett.id, ertekek)
      jelez('Faj módosítva.')
    } else {
      await api.post('/api/fajok', ertekek)
      jelez('Új faj felvéve.')
    }
    setSzerkesztett(null)
    fajok.ujratolt()
  }

  async function torles(f) {
    if (!await megerosit('Faj törlése', `Biztosan törlöd a(z) „${f.nev}” fajt?`)) return
    try {
      await api.del('/api/fajok/' + f.id)
      jelez('Faj törölve.')
      fajok.ujratolt()
    } catch (e) {
      jelez(e.message, 'hiba')
    }
  }

  return (
    <>
      <OldalFej cim="Fajok" leiras="Az állatkertben tartott fajok és természetvédelmi státuszuk">
        {admin && <UjGomb onClick={() => setSzerkesztett({})}>Új faj</UjGomb>}
      </OldalFej>

      <div className="szurosor">
        <Kereso ertek={kereses} onValtozik={setKereses} placeholder="Magyar vagy latin név…" />
      </div>

      {fajok.tolt ? <Betoltes /> : fajok.hiba ? <Hiba uzenet={fajok.hiba} /> : szurt.length === 0 ? (
        <Ures szoveg="Nincs találat." />
      ) : (
        <div className="tabla-keret">
          <table className="tabla">
            <thead>
              <tr>
                <th>Faj</th>
                <th>Státusz (IUCN)</th>
                <th>Táplálkozás</th>
                <th className="szam">Egyedek</th>
                <th>Leírás</th>
                {admin && <th />}
              </tr>
            </thead>
            <tbody>
              {szurt.map((f) => (
                <tr key={f.id}>
                  <td>
                    <strong>{f.nev}</strong>
                    {f.latinNev && <div className="latin">{f.latinNev}</div>}
                  </td>
                  <td><StatuszJelveny statusz={f.statusz} /></td>
                  <td>{f.taplalkozas}</td>
                  <td className="szam">{darab[f.id] ?? 0}</td>
                  <td className="leiras-cella">{f.leiras}</td>
                  {admin && (
                    <td><SorGombok onSzerkeszt={() => setSzerkesztett(f)} onTorol={() => torles(f)} /></td>
                  )}
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {szerkesztett && (
        <UrlapModal
          cim={szerkesztett.id ? `${szerkesztett.nev} szerkesztése` : 'Új faj'}
          mezok={fajMezok}
          kezdo={szerkesztett}
          onMentes={mentes}
          onBezar={() => setSzerkesztett(null)}
        />
      )}
    </>
  )
}
