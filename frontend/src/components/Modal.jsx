import { useEffect, useId, useRef } from 'react'
import Ikon from './Ikon.jsx'

// A nyitott ablakok sorrendje: Esc csak a legfelsőt zárja be
const nyitottAblakok = []

export default function Modal({ cim, alcim, onBezar, children, kicsi = false, szeles = false }) {
  const azon = useId()
  const bezaroRef = useRef(onBezar)

  useEffect(() => {
    bezaroRef.current = onBezar
  })

  useEffect(() => {
    nyitottAblakok.push(azon)
    const esc = (e) => {
      if (e.key === 'Escape' && nyitottAblakok[nyitottAblakok.length - 1] === azon) bezaroRef.current()
    }
    document.addEventListener('keydown', esc)
    return () => {
      document.removeEventListener('keydown', esc)
      nyitottAblakok.splice(nyitottAblakok.indexOf(azon), 1)
    }
  }, [azon])

  return (
    <div className="modal-hatter" onMouseDown={(e) => e.target === e.currentTarget && onBezar()}>
      <div
        className={'modal' + (kicsi ? ' modal-kicsi' : '') + (szeles ? ' modal-szeles' : '')}
        role="dialog"
        aria-modal="true"
        aria-label={cim}
      >
        <header className="modal-fej">
          <div>
            <h2>{cim}</h2>
            {alcim && <p className="modal-alcim">{alcim}</p>}
          </div>
          <button className="ikon-gomb" onClick={onBezar} aria-label="Bezárás">
            <Ikon nev="x" />
          </button>
        </header>
        <div className="modal-tartalom">{children}</div>
      </div>
    </div>
  )
}
