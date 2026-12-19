import Keycloak from 'keycloak-js'

const keycloak = new Keycloak({
  url: import.meta.env.VITE_KEYCLOAK_URL || `${window.location.origin}/auth`,
  realm: 'gymway',
  clientId: 'gymway-front',
})

export function initKeycloak() {
  return keycloak.init({
    onLoad: 'check-sso',
    silentCheckSsoRedirectUri: `${window.location.origin}/silent-check-sso.html`,
    pkceMethod: 'S256',
    checkLoginIframe: false,
  })
}

export function hasAnyRole(...roles) {
  return roles.some((role) => keycloak.hasRealmRole(role))
}

export default keycloak