// Kommunikáció a Spring Boot backenddel.
// Minden kérés automatikusan megkapja a JWT tokent az Authorization fejlécben.

let lejartKezelo = null

/** Az App itt adja meg, mi történjen, ha a token lejárt (401). */
export function onMunkamenetLejart(fn) {
  lejartKezelo = fn
}

export class ApiHiba extends Error {
  constructor(uzenet, status, mezok = []) {
    super(uzenet)
    this.status = status
    /** Validációs hibák: [{mezo, uzenet}] */
    this.mezok = mezok
  }
}

async function keres(method, url, body) {
  const token = localStorage.getItem('token')
  const headers = {}
  if (body !== undefined) headers['Content-Type'] = 'application/json'
  if (token) headers.Authorization = 'Bearer ' + token

  let valasz
  try {
    valasz = await fetch(url, {
      method,
      headers,
      body: body !== undefined ? JSON.stringify(body) : undefined,
    })
  } catch {
    throw new ApiHiba('A szerver nem érhető el. Fut a backend a 9090-es porton?', 0)
  }

  if (valasz.status === 401 && !url.startsWith('/auth/')) {
    lejartKezelo?.()
    throw new ApiHiba('Lejárt a munkamenet, jelentkezz be újra.', 401)
  }

  if (!valasz.ok) {
    let adat = null
    try {
      adat = await valasz.json()
    } catch {
      // nem JSON válasz
    }
    throw new ApiHiba(adat?.detail || `Váratlan hiba (${valasz.status})`, valasz.status, adat?.errors || [])
  }

  if (valasz.status === 204) return null
  const szoveg = await valasz.text()
  return szoveg ? JSON.parse(szoveg) : null
}

export const api = {
  get: (url) => keres('GET', url),
  post: (url, body) => keres('POST', url, body),
  put: (url, body) => keres('PUT', url, body),
  del: (url) => keres('DELETE', url),
}

export function bejelentkezes(felhasznalonev, jelszo) {
  return keres('POST', '/auth/bejelentkezes', { felhasznalonev, jelszo })
}
