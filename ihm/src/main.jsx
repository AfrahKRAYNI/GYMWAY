import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { BrowserRouter } from 'react-router-dom'
import App from './App'
import { initKeycloak } from './keycloak'
import './styles.css'

const root = createRoot(document.getElementById('root'))

initKeycloak()
  .catch(() => false)
  .finally(() => {
    root.render(
      <StrictMode>
        <BrowserRouter>
          <App />
        </BrowserRouter>
      </StrictMode>,
    )
  })
