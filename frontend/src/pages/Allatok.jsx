import { useMemo, useState } from 'react'
import { api } from '../api.js'
import { useErtesites, useFelhasznalo } from '../components/Kornyezet.jsx'
import { Betoltes, Cimke, Hiba, Kereso, Monogram, OldalFej, Ures, UjGomb } from '../components/Elemek.jsx'
import UrlapModal from '../components/UrlapModal.jsx'
import AllatReszletek from './AllatReszletek.jsx'
import { allatKezdo, allatMezok } from './urlapok.js'
import { egyezik, kor, useAdat, zonaSzin } from '../seged.js'

export default function Allatok() {
  const { felhasznalo, vanJoga } = useFelhasznalo()
  const { jelez } = useErtesites()
  const allatok = useAdat('/api/allatok')
  const fajok = useAdat('/api/fajok')
  const kifutok = useAdat('/api/kifutok')
  const cimkek = useAdat('/api/cimkek')

  const [kereses, setKereses] = useState('')
  const [fajSzuro, setFajSzuro] = useState('')
  const [zonaSzuro, setZonaSzuro] = useState('')
  const [cimkeSzuro, setCimkeSzuro] = useState('')
  const [csakSajat, setCsakSajat] = useState(false)
  const [szerkesztett, setSzerkesztett] = useState(null) // null | {} (új) | állat
  const [kivalasztottId, setKivalasztottId] = useState(null)

  const admin = vanJoga('ADMIN')
  const gondozo = vanJoga('GONDOZO')

  const sajatKifutoIdk = useMemo(
    () => new Set((kifutok.adat ?? []).filter((k) => k.gondozok.some((g) => g.id === felhasznalo.id)).map((k) => k.id)),
    [kifutok.adat, felhasznalo.id],
  )
  const zonak = [...new Set((kifutok.adat ?? []).map((k) => k.zona))]

  const szurt = (allatok.adat ?? []).filter((a) =>
    (egyezik(a.nev, kereses) || egyezik(a.fajNev, kereses) || egyezik(a.kifutoNev, kereses))
    && (!fajSzuro || a.fajId === Number(fajSzuro))
    && (!zonaSzuro || a.zona === zonaSzuro)
    && (!cimkeSzuro || a.cimkek.some((c) => c.id === Number(cimkeSzuro)))
    && (!csakSajat || sajatKifutoIdk.has(a.kifutoId)),
  )

  async function mentes(ertekek) {
    const adat = {
      nev: ertekek.nev,
      nem: ertekek.nem,
      szuletesiDatum: ertekek.szuletesiDatum,
      erkezesDatum: ertekek.erkezesDatum,
      megjegyzes: ertekek.megjegyzes,
      fajId: ertekek.fajId,
      kifutoId: ertekek.kifutoId,
      cimkeIdk: ertekek.cimkeIdk,
    }
    if (szerkesztett.id) {
      await api.put('/api/allatok/' + szerkesztett.id, adat)
      jelez(`${adat.nev} adatai frissítve.`)
    } else {
      await api.post('/api/allatok', adat)
      jelez(`${adat.nev} felvéve a nyilvántartásba.`)
    }
    setSzerkesztett(null)
    allatok.ujratolt()
  }

  const tolt = allatok.tolt || fajok.tolt || kifutok.tolt || cimkek.tolt
  const hiba = allatok.hiba || fajok.hiba || kifutok.hiba || cimkek.hiba
  const kivalasztott = (allatok.adat ?? []).find((a) => a.id === kivalasztottId)

  return (
    <>
      <OldalFej cim="Állatok" leiras={`${allatok.adat?.length ?? 0} állat a nyilvántartásban`}>
        {admin && <UjGomb onClick={() => setSzerkesztett({})}>Új állat</UjGomb>}
      </OldalFej>

      <div className="szurosor">
        <Kereso ertek={kereses} onValtozik={setKereses} placeholder="Név, faj vagy kifutó…" />
        <select value={fajSzuro} onChange={(e) => setFajSzuro(e.target.value)} aria-label="Faj">
          <option value="">Minden faj</option>
          {(fajok.adat ?? []).map((f) => <option key={f.id} value={f.id}>{f.nev}</option>)}
        </select>
        <select value={zonaSzuro} onChange={(e) => setZonaSzuro(e.target.value)} aria-label="Zóna">
          <option value="">Minden zóna</option>
          {zonak.map((z) => <option key={z} value={z}>{z}</option>)}
        </select>
        <select value={cimkeSzuro} onChange={(e) => setCimkeSzuro(e.target.value)} aria-label="Címke">
          <option value="">Minden címke</option>
          {(cimkek.adat ?? []).map((c) => <option key={c.id} value={c.id}>{c.nev}</option>)}
        </select>
        {gondozo && (
          <label className="kapcsolo">
            <input type="checkbox" checked={csakSajat} onChange={(e) => setCsakSajat(e.target.checked)} />
            Csak a saját kifutóim
          </label>
        )}
      </div>

      {tolt ? <Betoltes /> : hiba ? <Hiba uzenet={hiba} /> : szurt.length === 0 ? (
        <Ures szoveg="Nincs a szűrésnek megfelelő állat." />
      ) : (
        <div className="allat-racs">
          {szurt.map((a) => (
            <button key={a.id} className="allat-kartya" onClick={() => setKivalasztottId(a.id)}>
              <div className="allat-kartya-fej">
                <Monogram nev={a.nev} szin={zonaSzin(a.zona)} meret={46} />
                <div>
                  <h3>{a.nev}</h3>
                  <p>{a.fajNev}</p>
                </div>
                {sajatKifutoIdk.has(a.kifutoId) && <span className="sajat-jel" title="A te kifutódban él">saját</span>}
              </div>
              <dl className="allat-adatok">
                <div><dt>Kifutó</dt><dd>{a.kifutoNev}</dd></div>
                <div><dt>Kor</dt><dd>{kor(a.szuletesiDatum)}</dd></div>
                <div><dt>Nem</dt><dd>{a.nem ?? '–'}</dd></div>
              </dl>
              {a.cimkek.length > 0 && (
                <div className="cimke-sor">
                  {a.cimkek.map((c) => <Cimke key={c.id} cimke={c} />)}
                </div>
              )}
            </button>
          ))}
        </div>
      )}

      {szerkesztett && (
        <UrlapModal
          cim={szerkesztett.id ? `${szerkesztett.nev} szerkesztése` : 'Új állat felvétele'}
          mezok={allatMezok(fajok.adat ?? [], kifutok.adat ?? [], cimkek.adat ?? [])}
          kezdo={allatKezdo(szerkesztett.id ? szerkesztett : null)}
          onMentes={mentes}
          onBezar={() => setSzerkesztett(null)}
        />
      )}

      {kivalasztott && !szerkesztett && (
        <AllatReszletek
          allat={kivalasztott}
          sajatKifuto={sajatKifutoIdk.has(kivalasztott.kifutoId)}
          onBezar={() => setKivalasztottId(null)}
          onSzerkeszt={() => setSzerkesztett(kivalasztott)}
          onTorolve={() => {
            setKivalasztottId(null)
            allatok.ujratolt()
          }}
        />
      )}
    </>
  )
}
