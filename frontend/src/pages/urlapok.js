// Az űrlapok mezőinek leírása (több oldal is használja őket)
import { EGHAJLATOK, JOG_NEVEK, NEMEK, STATUSZOK, TAPLALKOZASOK } from '../seged.js'

export function allatMezok(fajok, kifutok, cimkek) {
  return [
    { nev: 'nev', cimke: 'Név', kotelezo: true },
    { nev: 'nem', cimke: 'Nem', tipus: 'select', opciok: NEMEK },
    { nev: 'fajId', cimke: 'Faj', tipus: 'select', kotelezo: true, opciok: fajok.map((f) => ({ ertek: f.id, cimke: f.nev })) },
    {
      nev: 'kifutoId', cimke: 'Kifutó', tipus: 'select', kotelezo: true,
      opciok: kifutok.map((k) => ({ ertek: k.id, cimke: `${k.nev} (${k.zona})` })),
    },
    { nev: 'szuletesiDatum', cimke: 'Születési dátum', tipus: 'date' },
    { nev: 'erkezesDatum', cimke: 'Érkezés dátuma', tipus: 'date' },
    {
      nev: 'cimkeIdk', cimke: 'Címkék', tipus: 'tobbes', szeles: true,
      opciok: cimkek.map((c) => ({ ertek: c.id, cimke: c.nev, szin: c.szin })),
    },
    { nev: 'megjegyzes', cimke: 'Megjegyzés', tipus: 'textarea', szeles: true },
  ]
}

export function allatKezdo(a) {
  if (!a) return { cimkeIdk: [] }
  return { ...a, cimkeIdk: a.cimkek.map((c) => c.id) }
}

export function etetesMezok(allatok) {
  return [
    {
      nev: 'allatId', cimke: 'Állat', tipus: 'select', kotelezo: true, szeles: true,
      opciok: allatok.map((a) => ({ ertek: a.id, cimke: `${a.nev} – ${a.fajNev} (${a.kifutoNev})` })),
      sugo: allatok.length === 0 ? 'Nincs olyan állat, amelynek etetését rögzíthetnéd.' : undefined,
    },
    { nev: 'takarmany', cimke: 'Takarmány', kotelezo: true, placeholder: 'pl. marhahús' },
    { nev: 'mennyisegKg', cimke: 'Mennyiség (kg)', tipus: 'number', kotelezo: true, min: 0.01, step: 0.01 },
    { nev: 'idopont', cimke: 'Időpont', tipus: 'datetime-local', sugo: 'Üresen hagyva: most' },
    { nev: 'megjegyzes', cimke: 'Megjegyzés', tipus: 'textarea', szeles: true },
  ]
}

export function bejegyzesMezok(allatok) {
  return [
    {
      nev: 'allatId', cimke: 'Állat', tipus: 'select', kotelezo: true, szeles: true,
      opciok: allatok.map((a) => ({ ertek: a.id, cimke: `${a.nev} – ${a.fajNev}` })),
    },
    { nev: 'datum', cimke: 'Vizsgálat dátuma', tipus: 'date', kotelezo: true },
    { nev: 'kovetkezoVizsgalat', cimke: 'Következő vizsgálat', tipus: 'date' },
    { nev: 'diagnozis', cimke: 'Diagnózis', kotelezo: true, szeles: true },
    { nev: 'kezeles', cimke: 'Kezelés', tipus: 'textarea', szeles: true },
  ]
}

export const fajMezok = [
  { nev: 'nev', cimke: 'Név', kotelezo: true },
  { nev: 'latinNev', cimke: 'Latin név' },
  { nev: 'statusz', cimke: 'Természetvédelmi státusz', tipus: 'select', kotelezo: true, opciok: STATUSZOK },
  { nev: 'taplalkozas', cimke: 'Táplálkozás', tipus: 'select', kotelezo: true, opciok: TAPLALKOZASOK },
  { nev: 'leiras', cimke: 'Leírás', tipus: 'textarea', szeles: true },
]

export function kifutoMezok(gondozok) {
  return [
    { nev: 'nev', cimke: 'Név', kotelezo: true },
    { nev: 'zona', cimke: 'Zóna', kotelezo: true, placeholder: 'pl. Afrika' },
    { nev: 'kapacitas', cimke: 'Kapacitás (állat)', tipus: 'number', kotelezo: true, min: 1, max: 500 },
    { nev: 'eghajlat', cimke: 'Éghajlat', tipus: 'select', opciok: EGHAJLATOK },
    {
      nev: 'gondozoIdk', cimke: 'Beosztott gondozók', tipus: 'tobbes', szeles: true,
      opciok: gondozok.map((g) => ({ ertek: g.id, cimke: g.nev })),
      uresSzoveg: 'Nincs gondozó jogosultságú felhasználó.',
    },
  ]
}

export const cimkeMezok = [
  { nev: 'nev', cimke: 'Név', kotelezo: true },
  { nev: 'szin', cimke: 'Szín', tipus: 'szin', kotelezo: true },
]

export function felhasznaloMezok(uj) {
  return [
    { nev: 'nev', cimke: 'Teljes név', kotelezo: true },
    { nev: 'felhasznalonev', cimke: 'Felhasználónév', kotelezo: true, sugo: '4–20 karakter' },
    { nev: 'email', cimke: 'E-mail', tipus: 'email', kotelezo: true },
    {
      nev: 'jelszo', cimke: uj ? 'Jelszó' : 'Új jelszó', tipus: 'password', kotelezo: uj,
      sugo: uj ? 'Legalább 8 karakter' : 'Üresen hagyva nem változik',
    },
    {
      nev: 'jogosultsagok', cimke: 'Jogosultságok', tipus: 'tobbes', szeles: true,
      opciok: Object.entries(JOG_NEVEK).map(([ertek, cimke]) => ({ ertek, cimke })),
    },
  ]
}
