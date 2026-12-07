import { useState } from 'react'
import { api } from '../api.js'
import { useErtesites, useFelhasznalo } from '../components/Kornyezet.jsx'
import { Betoltes, Hiba, JogJelveny, Monogram, OldalFej, SorGombok, Ures, UjGomb } from '../components/Elemek.jsx'
import UrlapModal from '../components/UrlapModal.jsx'
import { felhasznaloMezok } from './urlapok.js'
import { useAdat } from '../seged.js'

/** Felhasználókezelés – kizárólag adminisztrátoroknak. Nyilvános regisztráció nincs. */
export default function Felhasznalok() {
  const { felhasznalo: en } = useFelhasznalo()
  const { jelez, megerosit } = useErtesites()
  const felhasznalok = useAdat('/api/felhasznalok')
  const [szerkesztett, setSzerkesztett] = useState(null)

  async function mentes(ertekek) {
    if (szerkesztett.id) {
      await api.put('/api/felhasznalok/' + szerkesztett.id, ertekek)
      jelez('Felhasználó módosítva.')
    } else {
      await api.post('/api/felhasznalok', ertekek)
      jelez('Felhasználó létrehozva.')
    }
    setSzerkesztett(null)
    felhasznalok.ujratolt()
  }

  async function torles(f) {
    if (!await megerosit('Felhasználó törlése', `Biztosan törlöd ${f.nev} fiókját?`)) return
    try {
      await api.del('/api/felhasznalok/' + f.id)
      jelez('Felhasználó törölve.')
      felhasznalok.ujratolt()
    } catch (e) {
      jelez(e.message, 'hiba')
    }
  }

  return (
    <>
      <OldalFej cim="Felhasználók" leiras="Munkatársi fiókok és jogosultságok">
        <UjGomb onClick={() => setSzerkesztett({ jogosultsagok: ['GONDOZO'] })}>Új felhasználó</UjGomb>
      </OldalFej>

      {felhasznalok.tolt ? <Betoltes /> : felhasznalok.hiba ? <Hiba uzenet={felhasznalok.hiba} /> : felhasznalok.adat.length === 0 ? (
        <Ures szoveg="Nincs felhasználó." />
      ) : (
        <div className="tabla-keret">
          <table className="tabla">
            <thead>
              <tr>
                <th>Név</th>
                <th>Felhasználónév</th>
                <th>E-mail</th>
                <th>Jogosultságok</th>
                <th />
              </tr>
            </thead>
            <tbody>
              {felhasznalok.adat.map((f) => (
                <tr key={f.id}>
                  <td>
                    <div className="nev-cella">
                      <Monogram nev={f.nev} szin="#2f5d43" meret={32} />
                      <strong>{f.nev}</strong>
                      {f.id === en.id && <span className="sajat-jel">te</span>}
                    </div>
                  </td>
                  <td className="mono">{f.felhasznalonev}</td>
                  <td>{f.email}</td>
                  <td><div className="jelveny-sor">{f.jogosultsagok.map((j) => <JogJelveny key={j} jog={j} />)}</div></td>
                  <td>
                    <SorGombok
                      onSzerkeszt={() => setSzerkesztett({ ...f, jelszo: '' })}
                      onTorol={f.id === en.id ? undefined : () => torles(f)}
                    />
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {szerkesztett && (
        <UrlapModal
          cim={szerkesztett.id ? `${szerkesztett.nev} szerkesztése` : 'Új felhasználó'}
          mezok={felhasznaloMezok(!szerkesztett.id)}
          kezdo={szerkesztett}
          onMentes={mentes}
          onBezar={() => setSzerkesztett(null)}
        />
      )}
    </>
  )
}
