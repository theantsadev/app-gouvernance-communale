import { Route, Routes } from 'react-router'
import Layout from './components/ui/layout/Layout'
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
import InterventionCloture from './pages/modules/socle/InterventionCloture'
import OrdreMissionForm from './pages/modules/signalement/OrdreMissionForm'
import OrdreMissionFiche from './pages/modules/signalement/OrdreMissionFiche'
import OrdreMissionDecision from './pages/modules/signalement/OrdreMissionDecision'
import DescenteCreation from './pages/modules/signalement/DescenteCreation'
import DescenteFiche from './pages/modules/signalement/DescenteFiche'
import DescenteVisaFkt from './pages/modules/signalement/DescenteVisaFkt'
import InterventionFiche from './pages/modules/signalement/InterventionFiche'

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


        {/* Agents */}
        <Route path="agents" element={<AgentList />} />
        <Route path="agents/creer" element={<AgentForm />} />
        <Route path="agents/:idAgent/modifier" element={<AgentForm />} />

        {/* Signalements */}
        <Route path="signalements/creer" element={<SignalementForm />} />
        <Route path="descentes/:idDescente" element={<DescenteFiche />} />
        <Route path="descentes/:idDescente/viser-fkt" element={<DescenteVisaFkt />} />
        <Route path="signalements/:idSignalement" element={<SignalementFiche />} />
        <Route path="signalements/:idSignalement/viser-fkt" element={<SignalementVisaFkt />} />
        <Route path="signalements/:idSignalement/qualifier" element={<SignalementQualification />} />

        {/* Devis : création sous le signalement, le reste sous le devis */}
        <Route path="signalements/:idSignalement/devis/creer" element={<SignalementDevisForm />} />
        <Route path="devis/:idDevis" element={<DevisFiche />} />
        <Route path="devis/:idDevis/decision-maire" element={<DevisDecision typeDecision="DECISION_DEVIS_MAIRE" />} />
        <Route path="devis/:idDevis/decision-finance" element={<DevisDecision typeDecision="DECISION_DEVIS_FINANCE" />} />

        {/* Interventions : planification sous le signalement, clôture sous l'intervention */}
        <Route path="signalements/:idSignalement/interventions/creer" element={<InterventionPlanification />} />
        <Route path="interventions/:idIntervention" element={<InterventionFiche />} />
        <Route path="interventions/:idIntervention/cloture" element={<InterventionCloture />} />


        <Route path="interventions/:idIntervention/ordres-mission/creer" element={<OrdreMissionForm />} />
        <Route path="ordres-mission/:idOrdreMission" element={<OrdreMissionFiche />} />
        <Route path="ordres-mission/:idOrdreMission/decision-maire" element={<OrdreMissionDecision />} />
        <Route path="ordres-mission/:idOrdreMission/descentes/creer" element={<DescenteCreation />} />
      </Route>


      {/* "*" pour indiquer une route inconnue */}
      <Route path="*" element={<Error />} />

    </Routes>
  )
}