import type { DecisionResponse } from "../../../types/decision";
import { formaterDateHeure } from "../../../utils/date";
import { LIBELLES_DECISION } from "../../../utils/decision";

// Affichage : décisions enregistrées sur un objet
const DecisionsListe = ({ decisions }: { decisions: DecisionResponse[] }) =>
    decisions.length === 0 ? <>Aucune décision</> : (
        <ul>
            {decisions.map((decision) => (
                <li key={decision.idDecision}>
                    {LIBELLES_DECISION[decision.typeDecision]} :{" "}
                    {decision.resultat === "FAVORABLE" ? "favorable" : "défavorable"} — {decision.decideurNom},{" "}
                    {formaterDateHeure(decision.dateDecision)} ({decision.mode === "PAPIER" ? "papier" : "électronique"})
                    {decision.motif ? ` — Motif : ${decision.motif}` : ""}
                </li>
            ))}
        </ul>
    );

export default DecisionsListe;