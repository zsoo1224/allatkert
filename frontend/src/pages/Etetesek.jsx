import { useState } from 'react'
import { api } from '../api.js'
import { useErtesites, useFelhasznalo } from '../components/Kornyezet.jsx'
import { Betoltes, Hiba, Kereso, OldalFej, SorGombok, Ures, UjGomb } from '../components/Elemek.jsx'
import UrlapModal from '../components/UrlapModal.jsx'
import { etetesMezok } from './urlapok.js'
import { egyezik, idopont, useAdat } from '../seged.js'

export default function Etetesek() {
  const { felhasznalo, vanJoga } = useFelhasznalo()
  const { jelez, megerosit } = useErtesites()
  const admin = vanJoga('ADMIN')
  const rogzithet = admin || vanJoga('GONDOZO')

  const etetesek = useAdat('/api/etetesek')
  // Gondozó csak a saját kifutóiban élő állatokat választhatja ki (a backend is ellenőrzi!)
  const valaszthatoAllatok = useAdat(rogzithet ? (admin ? '/api/allatok' : '/api/allatok?sajat=true') : null)
  const [kereses, setKereses] = useState('')
  const [csakSajat, setCsakSajat] = useState(false)
  const [szerkesztett, setSzerkesztett] = useState(null)

  const szurt = (etetesek.adat ?? []).filter((e) =>
    (egyezik(e.allatNev, kereses) || egyezik(e.takarmany, kereses) || egyezik(e.gondozoNev, kereses))
    && (!csakSajat || e.gondozoId === felhasznalo.id),
  )

  const sajatE = (e) => admin || e.gondozoId === felhasznalo.id

  async function mentes(ertekek) {
    if (szerkesztett.id) {
      await api.put('/api/etetesek/' + szerkesztett.id, ertekek)
      jelez('Etetés módosítva.')
    } else {
      await api.post('/api/etetesek', ertekek)
      jelez('Etetés rögzítve.')
    }
    setSzerkesztett(null)
    etetesek.ujratolt()
  }

  async function torles(e) {
    if (!await megerosit('Etetés törlése', `Biztosan törlöd ${e.allatNev} etetését (${idopont(e.idopont)})?`)) return
    try {
      await api.del('/api/etetesek/' + e.id)
      jelez('Etetés törölve.')
      etetesek.ujratolt()
    } catch (err) {
      jelez(err.message, 'hiba')
    }
  }

  return (
    <>
      <OldalFej cim="Etetési napló" leiras="Ki, mikor, mit és mennyit etetett">
        {rogzithet && <UjGomb onClick={() => setSzerkesztett({})}>Etetés rögzítése</UjGomb>}
      </OldalFej>

      <div className="szurosor">
        <Kereso ertek={kereses} onValtozik={setKereses} placeholder="Állat, takarmány vagy gondozó…" />
        {vanJoga('GONDOZO') && (
          <label className="kapcsolo">
            <input type="checkbox" checked={csakSajat} onChange={(e) => setCsakSajat(e.target.checked)} />
            Csak az általam rögzítettek
          </label>
        )}
      </div>

      {etetesek.tolt ? <Betoltes /> : etetesek.hiba ? <Hiba uzenet={etetesek.hiba} /> : szurt.length === 0 ? (
        <Ures szoveg="Nincs rögzített etetés." />
      ) : (
        <div className="tabla-keret">
          <table className="tabla">
            <thead>
              <tr>
                <th>Időpont</th>
                <th>Állat</th>
                <th>Takarmány</th>
                <th className="szam">Mennyiség</th>
                <th>Gondozó</th>
                <th>Megjegyzés</th>
                {rogzithet && <th />}
              </tr>
            </thead>
            <tbody>
              {szurt.map((e) => (
                <tr key={e.id}>
                  <td className="nowrap">{idopont(e.idopont)}</td>
                  <td><strong>{e.allatNev}</strong><div className="halvany kicsi">{e.fajNev}</div></td>
                  <td>{e.takarmany}</td>
                  <td className="szam nowrap">{e.mennyisegKg} kg</td>
                  <td className={e.gondozoId === felhasznalo.id ? 'en-cella' : ''}>{e.gondozoNev}</td>
                  <td className="leiras-cella">{e.megjegyzes}</td>
                  {rogzithet && (
                    <td>
                      {sajatE(e) && (
                        <SorGombok
                          onSzerkeszt={() => setSzerkesztett({ ...e, idopont: e.idopont?.slice(0, 16) })}
                          onTorol={() => torles(e)}
                        />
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
          cim={szerkesztett.id ? 'Etetés módosítása' : 'Etetés rögzítése'}
          mezok={etetesMezok(valaszthatoAllatok.adat ?? [])}
          kezdo={szerkesztett}
          onMentes={mentes}
          onBezar={() => setSzerkesztett(null)}
        />
      )}
    </>
  )
}
