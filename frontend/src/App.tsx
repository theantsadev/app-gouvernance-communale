import { Route, Routes } from 'react-router'
import Layout from './components/layout/Layout'
import Content1 from './pages/Content1'
import Error from './pages/Error'
import LoginPage from './pages/modules/socle/auth/LoginPage'
import RoleList from './pages/modules/socle/RoleList'
import RolePermission from './pages/modules/socle/RolePermission'
import UtilisateurForm from './pages/modules/socle/UtilisateurForm'
import UtilisateurList from './pages/modules/socle/UtilisateurList'
import AgentList from './pages/modules/socle/AgentList'
import AgentForm from './pages/modules/socle/AgentForm'
import SignalementForm from './pages/modules/signalement/SignalementForm'
import SignalementFiche from './pages/modules/signalement/SignalementFiche'
import SignalementVisaFkt from './pages/modules/signalement/SignalementVisaFkt'
import SignalementQualification from './pages/modules/signalement/SignalementQualification'
import SignalementDevisForm from './pages/modules/signalement/SignalementDevisForm'
import DevisDecision from './pages/modules/signalement/DevisDecision'
import DevisFiche from './pages/modules/signalement/DevisFiche'
import InterventionPlanification from './pages/modules/signalement/InterventionPlanification'

export default function App() {
  return (
    <Routes>
      {/* Affichage : la page de connexion reste hors du layout authentifié. */}
      <Route path="connexion" element={<LoginPage />} />

      <Route element={<Layout />}>
        {/* index pour indiquer une route par défaut */}
        <Route index element={<Content1 />} />
        <Route path="roles" element={<RoleList />} />
        <Route path="roles/:idRole/permissions" element={<RolePermission />} />
        <Route path="utilisateurs" element={<UtilisateurList />} />
        <Route path="utilisateurs/creer" element={<UtilisateurForm />} />


        <Route path="agents" element={<AgentList />} />
        <Route path="agents/creer" element={<AgentForm />} />
        <Route path="agents/:idAgent/modifier" element={<AgentForm />} />
        <Route path="signalements/creer" element={<SignalementForm />} />
        <Route path="signalements/:idSignalement" element={<SignalementFiche />} />
        <Route path="signalements/:idSignalement/viser-fkt" element={<SignalementVisaFkt />} />
        <Route path="signalements/:idSignalement/qualifier" element={<SignalementQualification />} />
        <Route path="signalements/:idSignalement/devis/creer" element={<SignalementDevisForm />} />
        <Route path="devis/:idDevis" element={<DevisFiche />} />
        <Route path="devis/:idDevis/decision-maire" element={<DevisDecision typeDecision="DECISION_DEVIS_MAIRE" />} />
        <Route path="devis/:idDevis/decision-finance" element={<DevisDecision typeDecision="DECISION_DEVIS_FINANCE" />} />
        <Route path="interventions/:idSignalement/planifier" element={<InterventionPlanification />} />
      </Route>

      {/* "*" pour indiquer une route inconnue */}
      <Route path="*" element={<Error />} />

    </Routes>
  )
}