import { useState } from 'react'
import { api } from '../api.js'
import { useErtesites, useFelhasznalo } from '../components/Kornyezet.jsx'
import { Betoltes, Cimke, Ures } from '../components/Elemek.jsx'
import Ikon from '../components/Ikon.jsx'
import Modal from '../components/Modal.jsx'
import UrlapModal from '../components/UrlapModal.jsx'
import { bejegyzesMezok, etetesMezok } from './urlapok.js'
import { datum, idopont, kor, maiDatum, useAdat, zonaSzin } from '../seged.js'

export default function AllatReszletek({ allat, sajatKifuto, onBezar, onSzerkeszt, onTorolve }) {
  const { vanJoga } = useFelhasznalo()
  const { jelez, megerosit } = useErtesites()
  const [ful, setFul] = useState('etetes')
  const [urlap, setUrlap] = useState(null) // 'etetes' | 'bejegyzes'
  const etetesek = useAdat('/api/etetesek?allatId=' + allat.id)
  const bejegyzesek = useAdat('/api/egeszsegugy?allatId=' + allat.id)

  const admin = vanJoga('ADMIN')
  const etethet = admin || (vanJoga('GONDOZO') && sajatKifuto)
  const vizsgalhat = admin || vanJoga('ALLATORVOS')

  async function torles() {
    const igen = await megerosit(
      `${allat.nev} törlése`,
      `Biztosan törlöd ${allat.nev} adatait? Az állathoz tartozó etetések és egészségügyi bejegyzések is törlődnek.`,
    )
    if (!igen) return
    try {
      await api.del('/api/allatok/' + allat.id)
      jelez(`${allat.nev} törölve.`)
      onTorolve()
    } catch (e) {
      jelez(e.message, 'hiba')
    }
  }

  async function etetesMentes(ertekek) {
    await api.post('/api/etetesek', ertekek)
    jelez('Etetés rögzítve.')
    setUrlap(null)
    setFul('etetes')
    etetesek.ujratolt()
  }

  async function bejegyzesMentes(ertekek) {
    await api.post('/api/egeszsegugy', ertekek)
    jelez('Egészségügyi bejegyzés rögzítve.')
    setUrlap(null)
    setFul('egeszseg')
    bejegyzesek.ujratolt()
  }

  return (
    <>
      <Modal cim={allat.nev} alcim={`${allat.fajNev} · ${allat.kifutoNev} (${allat.zona})`} onBezar={onBezar} szeles>
        <div className="reszletek-fej" style={{ '--zona': zonaSzin(allat.zona) }}>
          <dl className="reszletek-adatok">
            <div><dt>Nem</dt><dd>{allat.nem ?? '–'}</dd></div>
            <div><dt>Kor</dt><dd>{kor(allat.szuletesiDatum)}</dd></div>
            <div><dt>Született</dt><dd>{datum(allat.szuletesiDatum)}</dd></div>
            <div><dt>Érkezett</dt><dd>{datum(allat.erkezesDatum)}</dd></div>
          </dl>
          {allat.cimkek.length > 0 && (
            <div className="cimke-sor">{allat.cimkek.map((c) => <Cimke key={c.id} cimke={c} />)}</div>
          )}
          {allat.megjegyzes && <p className="megjegyzes">{allat.megjegyzes}</p>}
        </div>

        <div className="reszletek-gombok">
          {etethet && (
            <button className="gomb gomb-fo" onClick={() => setUrlap('etetes')}>
              <Ikon nev="evoeszkoz" meret={16} /> Etetés rögzítése
            </button>
          )}
          {vizsgalhat && (
            <button className="gomb gomb-masod" onClick={() => setUrlap('bejegyzes')}>
              <Ikon nev="pulzus" meret={16} /> Új egészségügyi bejegyzés
            </button>
          )}
          {admin && (
            <>
              <span className="tolto" />
              <button className="gomb gomb-szellem" onClick={onSzerkeszt}><Ikon nev="ceruza" meret={16} /> Szerkesztés</button>
              <button className="gomb gomb-szellem gomb-szellem-veszely" onClick={torles}><Ikon nev="kuka" meret={16} /> Törlés</button>
            </>
          )}
        </div>
        {!etethet && vanJoga('GONDOZO') && (
          <p className="halvany kicsi">
            <Ikon nev="lakat" meret={13} /> Ez az állat nem a te kifutódban él, ezért nem rögzíthetsz neki etetést.
          </p>
        )}

        <div className="fulek" role="tablist">
          <button role="tab" aria-selected={ful === 'etetes'} className={ful === 'etetes' ? 'aktiv' : ''} onClick={() => setFul('etetes')}>
            Etetések {etetesek.adat && <span className="szamlalo">{etetesek.adat.length}</span>}
          </button>
          <button role="tab" aria-selected={ful === 'egeszseg'} className={ful === 'egeszseg' ? 'aktiv' : ''} onClick={() => setFul('egeszseg')}>
            Egészségügy {bejegyzesek.adat && <span className="szamlalo">{bejegyzesek.adat.length}</span>}
          </button>
        </div>

        {ful === 'etetes' && (
          etetesek.tolt ? <Betoltes /> : !etetesek.adat?.length ? <Ures szoveg="Még nincs rögzített etetés." /> : (
            <ul className="idovonal">
              {etetesek.adat.map((e) => (
                <li key={e.id}>
                  <span className="idovonal-ido">{idopont(e.idopont)}</span>
                  <div>
                    <strong>{e.takarmany}</strong> – {e.mennyisegKg} kg
                    <span className="halvany"> · {e.gondozoNev}</span>
                    {e.megjegyzes && <p className="halvany kicsi">{e.megjegyzes}</p>}
                  </div>
                </li>
              ))}
            </ul>
          )
        )}

        {ful === 'egeszseg' && (
          bejegyzesek.tolt ? <Betoltes /> : !bejegyzesek.adat?.length ? <Ures szoveg="Nincs egészségügyi bejegyzés." /> : (
            <ul className="idovonal">
              {bejegyzesek.adat.map((b) => (
                <li key={b.id}>
                  <span className="idovonal-ido">{datum(b.datum)}</span>
                  <div>
                    <strong>{b.diagnozis}</strong>
                    <span className="halvany"> · {b.allatorvosNev}</span>
                    {b.kezeles && <p className="kicsi">{b.kezeles}</p>}
                    {b.kovetkezoVizsgalat && (
                      <p className="halvany kicsi">Következő vizsgálat: {datum(b.kovetkezoVizsgalat)}</p>
                    )}
                  </div>
                </li>
              ))}
            </ul>
          )
        )}
      </Modal>

      {urlap === 'etetes' && (
        <UrlapModal
          cim="Etetés rögzítése"
          alcim={allat.nev}
          mezok={etetesMezok([allat])}
          kezdo={{ allatId: allat.id }}
          onMentes={etetesMentes}
          onBezar={() => setUrlap(null)}
        />
      )}
      {urlap === 'bejegyzes' && (
        <UrlapModal
          cim="Új egészségügyi bejegyzés"
          alcim={allat.nev}
          mezok={bejegyzesMezok([allat])}
          kezdo={{ allatId: allat.id, datum: maiDatum() }}
          onMentes={bejegyzesMentes}
          onBezar={() => setUrlap(null)}
        />
      )}
    </>
  )
}
