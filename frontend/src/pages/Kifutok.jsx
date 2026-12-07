import { useState } from 'react'
import { api } from '../api.js'
import { useErtesites, useFelhasznalo } from '../components/Kornyezet.jsx'
import { Betoltes, Hiba, OldalFej, SorGombok, Ures, UjGomb } from '../components/Elemek.jsx'
import UrlapModal from '../components/UrlapModal.jsx'
import { kifutoMezok } from './urlapok.js'
import { useAdat, zonaSzin } from '../seged.js'

export default function Kifutok() {
  const { felhasznalo, vanJoga } = useFelhasznalo()
  const { jelez, megerosit } = useErtesites()
  const admin = vanJoga('ADMIN')

  const kifutok = useAdat('/api/kifutok')
  const allatok = useAdat('/api/allatok')
  // a gondozók listáját csak admin kérheti le (és csak ő szerkeszthet)
  const gondozok = useAdat(admin ? '/api/felhasznalok/gondozok' : null)
  const [szerkesztett, setSzerkesztett] = useState(null)

  const lakok = {}
  for (const a of allatok.adat ?? []) (lakok[a.kifutoId] ??= []).push(a)

  const zonak = {}
  for (const k of kifutok.adat ?? []) (zonak[k.zona] ??= []).push(k)

  async function mentes(ertekek) {
    if (szerkesztett.id) {
      await api.put('/api/kifutok/' + szerkesztett.id, ertekek)
      jelez('Kifutó módosítva.')
    } else {
      await api.post('/api/kifutok', ertekek)
      jelez('Új kifutó létrehozva.')
    }
    setSzerkesztett(null)
    kifutok.ujratolt()
  }

  async function torles(k) {
    if (!await megerosit('Kifutó törlése', `Biztosan törlöd a(z) „${k.nev}” kifutót?`)) return
    try {
      await api.del('/api/kifutok/' + k.id)
      jelez('Kifutó törölve.')
      kifutok.ujratolt()
    } catch (e) {
      jelez(e.message, 'hiba')
    }
  }

  return (
    <>
      <OldalFej cim="Kifutók" leiras="Kifutók zónánként, telítettség és gondozói beosztás">
        {admin && <UjGomb onClick={() => setSzerkesztett({ gondozoIdk: [] })}>Új kifutó</UjGomb>}
      </OldalFej>

      {kifutok.tolt ? <Betoltes /> : kifutok.hiba ? <Hiba uzenet={kifutok.hiba} /> : Object.keys(zonak).length === 0 ? (
        <Ures szoveg="Még nincs kifutó." />
      ) : (
        Object.entries(zonak).map(([zona, lista]) => (
          <section key={zona} className="zona-szekcio">
            <h2 className="zona-cim" style={{ '--zona': zonaSzin(zona) }}>{zona}</h2>
            <div className="kifuto-racs">
              {lista.map((k) => {
                const benne = lakok[k.id] ?? []
                const telitettseg = Math.min(100, (benne.length / k.kapacitas) * 100)
                const sajat = k.gondozok.some((g) => g.id === felhasznalo.id)
                return (
                  <article key={k.id} className={'kifuto-kartya' + (sajat ? ' sajat' : '')} style={{ '--zona': zonaSzin(zona) }}>
                    <header>
                      <div>
                        <h3>{k.nev}</h3>
                        <p className="halvany">{k.eghajlat ?? 'éghajlat nincs megadva'}</p>
                      </div>
                      {admin && (
                        <SorGombok
                          onSzerkeszt={() => setSzerkesztett({ ...k, gondozoIdk: k.gondozok.map((g) => g.id) })}
                          onTorol={() => torles(k)}
                        />
                      )}
                    </header>

                    <div className="kapacitas">
                      <div className="kapacitas-szoveg">
                        <span>{benne.length} / {k.kapacitas} állat</span>
                        {telitettseg >= 100 && <span className="megtelt">megtelt</span>}
                      </div>
                      <div className="kapacitas-sin">
                        <span style={{ width: telitettseg + '%' }} className={telitettseg >= 100 ? 'tele' : ''} />
                      </div>
                    </div>

                    <div className="kifuto-lakok">
                      {benne.length === 0 ? <span className="halvany kicsi">üres</span>
                        : benne.map((a) => <span key={a.id} className="lako">{a.nev}</span>)}
                    </div>

                    <footer>
                      <span className="halvany kicsi">Gondozók:</span>{' '}
                      {k.gondozok.length === 0 ? <span className="halvany kicsi">nincs beosztva</span>
                        : k.gondozok.map((g) => (
                          <span key={g.id} className={'gondozo-chip' + (g.id === felhasznalo.id ? ' en' : '')}>{g.nev}</span>
                        ))}
                    </footer>
                  </article>
                )
              })}
            </div>
          </section>
        ))
      )}

      {szerkesztett && (
        <UrlapModal
          cim={szerkesztett.id ? `${szerkesztett.nev} szerkesztése` : 'Új kifutó'}
          mezok={kifutoMezok(gondozok.adat ?? [])}
          kezdo={szerkesztett}
          onMentes={mentes}
          onBezar={() => setSzerkesztett(null)}
        />
      )}
    </>
  )
}
