export const SALLE_ID = '11111111-1111-1111-1111-111111111111'

const NOMS_DES_SERVICES = {
  OPEN_ACCESS: 'Accès libre',
  CLASS: 'Cours collectifs',
  REHAB: 'Réathlétisation',
  PHYSIO: 'Kinésithérapie',
}

export function nomsDesServices(services) {
  const noms = []
  for (const service of services) {
    if (NOMS_DES_SERVICES[service]) {
      noms.push(NOMS_DES_SERVICES[service])
    } else {
      noms.push(service)
    }
  }
  return noms.join(', ')
}