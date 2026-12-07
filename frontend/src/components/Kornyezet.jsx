// Alkalmazásszintű környezet: bejelentkezett felhasználó, értesítések (toast) és megerősítő ablak.
import { createContext, useCallback, useContext, useRef, useState } from 'react'
import Modal from './Modal.jsx'

const FelhasznaloKornyezet = createContext(null)
const ErtesitesKornyezet = createContext(null)

export function FelhasznaloProvider({ felhasznalo, children }) {
  const ertek = {
    felhasznalo,
    vanJoga: (jog) => felhasznalo?.jogosultsagok?.includes(jog) ?? false,
  }
  return <FelhasznaloKornyezet.Provider value={ertek}>{children}</FelhasznaloKornyezet.Provider>
}

export function useFelhasznalo() {
  return useContext(FelhasznaloKornyezet)
}

export function ErtesitesProvider({ children }) {
  const [uzenetek, setUzenetek] = useState([])
  const [kerdes, setKerdes] = useState(null)
  const azon = useRef(0)

  const jelez = useCallback((szoveg, tipus = 'siker') => {
    const id = ++azon.current
    setUzenetek((u) => [...u, { id, szoveg, tipus }])
    setTimeout(() => setUzenetek((u) => u.filter((x) => x.id !== id)), 4200)
  }, [])

  /** Promise-t ad vissza: true, ha a felhasználó megerősítette. */
  const megerosit = useCallback(
    (cim, szoveg, gomb = 'Törlés') =>
      new Promise((resolve) => setKerdes({ cim, szoveg, gomb, resolve })),
    [],
  )

  function valasz(igen) {
    kerdes.resolve(igen)
    setKerdes(null)
  }

  return (
    <ErtesitesKornyezet.Provider value={{ jelez, megerosit }}>
      {children}

      <div className="toastok" role="status">
        {uzenetek.map((u) => (
          <div key={u.id} className={'toast toast-' + u.tipus}>
            {u.szoveg}
          </div>
        ))}
      </div>

      {kerdes && (
        <Modal cim={kerdes.cim} onBezar={() => valasz(false)} kicsi>
          <p className="megerosites-szoveg">{kerdes.szoveg}</p>
          <div className="modal-gombok">
            <button className="gomb gomb-szellem" onClick={() => valasz(false)}>Mégse</button>
            <button className="gomb gomb-veszely" onClick={() => valasz(true)} autoFocus>{kerdes.gomb}</button>
          </div>
        </Modal>
      )}
    </ErtesitesKornyezet.Provider>
  )
}

export function useErtesites() {
  return useContext(ErtesitesKornyezet)
}
