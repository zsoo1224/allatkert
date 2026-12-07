// Közös segédfüggvények és hookok
import { useCallback, useEffect, useState } from 'react'
import { api } from './api.js'

export const JOG_NEVEK = {
  ADMIN: 'Adminisztrátor',
  ALLATORVOS: 'Állatorvos',
  GONDOZO: 'Gondozó',
}

export const STATUSZOK = [
  'Nem fenyegetett',
  'Mérsékelten fenyegetett',
  'Sebezhető',
  'Veszélyeztetett',
  'Súlyosan veszélyeztetett',
]

export const TAPLALKOZASOK = ['ragadozó', 'növényevő', 'mindenevő', 'halevő']
export const EGHAJLATOK = ['trópusi', 'száraz', 'mérsékelt', 'hideg']
export const NEMEK = ['hím', 'nőstény']

const ISMERT_ZONAK = {
  'Afrika': '#c07a2c',
  'Ázsia': '#2f7d5b',
  'Dél-Amerika': '#3d6fa8',
  'Madagaszkár': '#8a4f9e',
  'Ausztrália': '#b5533c',
  'Európa': '#4b8f8c',
}
const ZONA_SZINEK = ['#c8643b', '#2f7d5b', '#3d6fa8', '#b08a2e', '#8a4f9e', '#4b8f8c', '#a0523d']

/** Minden zónához állandó szín (ismert zónáknál rögzített, egyébként a név alapján) */
export function zonaSzin(zona) {
  if (ISMERT_ZONAK[zona]) return ISMERT_ZONAK[zona]
  let h = 0
  for (const c of zona ?? '') h = (h * 31 + c.charCodeAt(0)) >>> 0
  return ZONA_SZINEK[h % ZONA_SZINEK.length]
}

/** Adat betöltése egy GET végpontról, újratöltési lehetőséggel. */
export function useAdat(url) {
  const [allapot, setAllapot] = useState({ adat: null, hiba: '', tolt: true })
  const [verzio, setVerzio] = useState(0)

  useEffect(() => {
    if (!url) return
    let aktiv = true
    api.get(url)
      .then((adat) => aktiv && setAllapot({ adat, hiba: '', tolt: false }))
      .catch((e) => aktiv && setAllapot((a) => ({ ...a, hiba: e.message, tolt: false })))
    return () => {
      aktiv = false
    }
  }, [url, verzio])

  const ujratolt = useCallback(() => setVerzio((v) => v + 1), [])
  return { ...allapot, ujratolt }
}

export function datum(d) {
  if (!d) return '–'
  return new Date(d).toLocaleDateString('hu-HU', { year: 'numeric', month: 'short', day: 'numeric' })
}

export function idopont(d) {
  if (!d) return '–'
  return new Date(d).toLocaleString('hu-HU', {
    month: 'short', day: 'numeric', hour: '2-digit', minute: '2-digit',
  })
}

/** Életkor szövegesen, pl. "3 év" vagy "8 hónap" */
export function kor(szuletes) {
  if (!szuletes) return 'ismeretlen kor'
  const sz = new Date(szuletes)
  const most = new Date()
  let honap = (most.getFullYear() - sz.getFullYear()) * 12 + (most.getMonth() - sz.getMonth())
  if (most.getDate() < sz.getDate()) honap--
  if (honap < 12) return `${Math.max(honap, 0)} hónapos`
  return `${Math.floor(honap / 12)} éves`
}

/** Hány nap van hátra a megadott dátumig (negatív, ha elmúlt) */
export function napokIg(d) {
  const cel = new Date(d)
  cel.setHours(0, 0, 0, 0)
  const ma = new Date()
  ma.setHours(0, 0, 0, 0)
  return Math.round((cel - ma) / 86400000)
}

export function maiDatum() {
  const d = new Date()
  const ev = d.getFullYear()
  const ho = String(d.getMonth() + 1).padStart(2, '0')
  const nap = String(d.getDate()).padStart(2, '0')
  return `${ev}-${ho}-${nap}`
}

export function mostDatumIdo() {
  const d = new Date()
  d.setMinutes(d.getMinutes() - d.getTimezoneOffset())
  return d.toISOString().slice(0, 16)
}

/** Ékezet- és kisbetű-független keresés */
export function egyezik(szoveg, kereses) {
  const norm = (s) => (s ?? '').toString().toLowerCase().normalize('NFD').replace(/[̀-ͯ]/g, '')
  return norm(szoveg).includes(norm(kereses))
}

/** Üres szövegből null lesz (a backend így kapja meg a nem kötelező mezőket) */
export function uresbolNull(obj) {
  const ki = {}
  for (const [k, v] of Object.entries(obj)) ki[k] = v === '' ? null : v
  return ki
}
