// Általános űrlap ablak: a mezőket konfigurációból rajzolja ki,
// és a backend validációs hibáit a megfelelő mező alatt jeleníti meg.
import { useState } from 'react'
import Modal from './Modal.jsx'

function opcioLista(opciok = []) {
  return opciok.map((o) => (typeof o === 'object' ? o : { ertek: o, cimke: o }))
}

export default function UrlapModal({ cim, alcim, mezok, kezdo, onMentes, onBezar, gombSzoveg = 'Mentés' }) {
  const [ertekek, setErtekek] = useState(() => {
    const k = {}
    for (const m of mezok) {
      const v = kezdo?.[m.nev]
      k[m.nev] = v ?? (m.tipus === 'tobbes' ? [] : '')
    }
    return k
  })
  const [hiba, setHiba] = useState('')
  const [mezoHibak, setMezoHibak] = useState({})
  const [ment, setMent] = useState(false)

  function beallit(nev, ertek) {
    setErtekek((e) => ({ ...e, [nev]: ertek }))
    setMezoHibak((h) => ({ ...h, [nev]: undefined }))
  }

  async function kuldes(esemeny) {
    esemeny.preventDefault()
    setHiba('')
    setMezoHibak({})
    setMent(true)

    const ki = { ...ertekek }
    for (const m of mezok) {
      if (m.tipus === 'number') ki[m.nev] = ki[m.nev] === '' ? null : Number(ki[m.nev])
      else if (ki[m.nev] === '') ki[m.nev] = null
    }

    try {
      await onMentes(ki)
    } catch (e) {
      setHiba(e.message)
      const h = {}
      for (const mh of e.mezok ?? []) h[mh.mezo] = mh.uzenet
      setMezoHibak(h)
      setMent(false)
    }
  }

  function mezoRajzolas(m) {
    const v = ertekek[m.nev]
    const kozos = {
      id: 'mezo-' + m.nev,
      required: m.kotelezo,
      disabled: m.letiltva,
      placeholder: m.placeholder,
    }

    switch (m.tipus) {
      case 'textarea':
        return <textarea {...kozos} rows={3} value={v} onChange={(e) => beallit(m.nev, e.target.value)} />

      case 'select': {
        const opciok = opcioLista(m.opciok)
        return (
          <select
            {...kozos}
            value={v === null || v === undefined ? '' : String(v)}
            onChange={(e) => {
              const o = opciok.find((x) => String(x.ertek) === e.target.value)
              beallit(m.nev, o ? o.ertek : '')
            }}
          >
            <option value="">– válassz –</option>
            {opciok.map((o) => (
              <option key={String(o.ertek)} value={String(o.ertek)}>{o.cimke}</option>
            ))}
          </select>
        )
      }

      case 'tobbes': {
        const opciok = opcioLista(m.opciok)
        if (opciok.length === 0) return <p className="halvany kicsi">{m.uresSzoveg ?? 'Nincs választható elem.'}</p>
        return (
          <div className="valaszto-csoport">
            {opciok.map((o) => {
              const kivalasztva = v.includes(o.ertek)
              return (
                <button
                  type="button"
                  key={String(o.ertek)}
                  className={'valaszto' + (kivalasztva ? ' valaszto-be' : '')}
                  style={o.szin && kivalasztva ? { background: o.szin, borderColor: o.szin } : undefined}
                  onClick={() => beallit(m.nev, kivalasztva ? v.filter((x) => x !== o.ertek) : [...v, o.ertek])}
                  aria-pressed={kivalasztva}
                >
                  {o.szin && !kivalasztva && <span className="pottyocska" style={{ background: o.szin }} />}
                  {o.cimke}
                </button>
              )
            })}
          </div>
        )
      }

      case 'szin':
        return (
          <div className="szin-mezo">
            <input type="color" value={v || '#2f5d43'} onChange={(e) => beallit(m.nev, e.target.value)} />
            <input {...kozos} value={v} onChange={(e) => beallit(m.nev, e.target.value)} placeholder="#2f5d43" />
          </div>
        )

      default:
        return (
          <input
            {...kozos}
            type={m.tipus || 'text'}
            min={m.min}
            max={m.max}
            step={m.step}
            autoComplete={m.tipus === 'password' ? 'new-password' : 'off'}
            value={v}
            onChange={(e) => beallit(m.nev, e.target.value)}
          />
        )
    }
  }

  return (
    <Modal cim={cim} alcim={alcim} onBezar={onBezar}>
      <form className="urlap" onSubmit={kuldes} noValidate={false}>
        <div className="urlap-racs">
          {mezok.map((m) => (
            <div key={m.nev} className={'mezo' + (m.szeles ? ' mezo-szeles' : '')}>
              <label htmlFor={'mezo-' + m.nev}>
                {m.cimke}
                {m.kotelezo && <span className="kotelezo"> *</span>}
              </label>
              {mezoRajzolas(m)}
              {m.sugo && !mezoHibak[m.nev] && <small className="sugo">{m.sugo}</small>}
              {mezoHibak[m.nev] && <small className="mezo-hiba">{mezoHibak[m.nev]}</small>}
            </div>
          ))}
        </div>

        {hiba && <div className="riasztas riasztas-hiba">{hiba}</div>}

        <div className="modal-gombok">
          <button type="button" className="gomb gomb-szellem" onClick={onBezar}>Mégse</button>
          <button type="submit" className="gomb gomb-fo" disabled={ment}>
            {ment ? 'Mentés…' : gombSzoveg}
          </button>
        </div>
      </form>
    </Modal>
  )
}
