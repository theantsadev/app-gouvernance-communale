import { Route, Routes } from 'react-router'
import Layout from './components/ui/layout/Layout'
import Content1 from './pages/Content1'
import Error from './pages/Error'
import LoginPage from './pages/modules/socle/auth/LoginPage'
import RoleList from './pages/modules/socle/role/RoleList'
import RolePermission from './pages/modules/socle/role/RolePermission'
import UtilisateurForm from './pages/modules/socle/utilisateur/UtilisateurForm'
import UtilisateurList from './pages/modules/socle/utilisateur/UtilisateurList'
import AgentList from './pages/modules/socle/agent/AgentList'
import AgentForm from './pages/modules/socle/agent/AgentForm'
import SignalementForm from './pages/modules/signalement/signalement/SignalementForm'
import SignalementFiche from './pages/modules/signalement/signalement/SignalementFiche'
import SignalementList from './pages/modules/signalement/signalement/SignalementList'
import SignalementSuivi from './pages/modules/signalement/signalement/SignalementSuivi'
import StatistiquesSignalement from './pages/modules/signalement/statistiques/StatistiquesSignalement'
import SignalementVisaFkt from './pages/modules/signalement/signalement/SignalementVisaFkt'
import SignalementQualification from './pages/modules/signalement/signalement/SignalementQualification'
import DevisForm from './pages/modules/signalement/devis/DevisForm'
import DevisDecision from './pages/modules/signalement/devis/DevisDecision'
import DevisFiche from './pages/modules/signalement/devis/DevisFiche'
import InterventionPlanification from './pages/modules/signalement/intervention/InterventionPlanification'
import InterventionCloture from './pages/modules/signalement/intervention/InterventionCloture'
import OrdreMissionForm from './pages/modules/signalement/ordre-mission/OrdreMissionForm'
import OrdreMissionFiche from './pages/modules/signalement/ordre-mission/OrdreMissionFiche'
import OrdreMissionDecision from './pages/modules/signalement/ordre-mission/OrdreMissionDecision'
import DescenteForm from './pages/modules/signalement/descente/DescenteForm'
import DescenteFiche from './pages/modules/signalement/descente/DescenteFiche'
import DescenteVisaFkt from './pages/modules/signalement/descente/DescenteVisaFkt'
import InterventionFiche from './pages/modules/signalement/intervention/InterventionFiche'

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
        <Route path="signalements" element={<SignalementList />} />
        <Route path="statistiques/signalements" element={<StatistiquesSignalement />} />
        <Route path="signalements/creer" element={<SignalementForm />} />
        <Route path="descentes/:idDescente" element={<DescenteFiche />} />
        <Route path="descentes/:idDescente/viser-fkt" element={<DescenteVisaFkt />} />
        <Route path="signalements/:idSignalement" element={<SignalementFiche />} />
        <Route path="signalements/:idSignalement/suivi" element={<SignalementSuivi />} />
        <Route path="signalements/:idSignalement/viser-fkt" element={<SignalementVisaFkt />} />
        <Route path="signalements/:idSignalement/qualifier" element={<SignalementQualification />} />

        {/* Devis : création sous le signalement, le reste sous le devis */}
        <Route path="signalements/:idSignalement/devis/creer" element={<DevisForm />} />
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
        <Route path="ordres-mission/:idOrdreMission/descentes/creer" element={<DescenteForm />} />
      </Route>


      {/* "*" pour indiquer une route inconnue */}
      <Route path="*" element={<Error />} />

    </Routes>
  )
}