import type { VisaResponse } from "../../../types/visa";
import { formaterDateHeure } from "../../../utils/date";

// Affichage : visas enregistrés sur un objet
const VisaListe = ({ visas }: { visas: VisaResponse[] }) =>
    visas.length === 0 ? <>Aucun visa enregistré</> : (
        <ul>
            {visas.map((visa) => (
                <li key={visa.idVisa}>
                    {visa.typeVisa === "VISA_FKT_DESCENTE"
                        ? "Décision du FKT"
                        : "Visa de l'agent"} :{" "}
                    {visa.signataireNom},{" "}
                    {formaterDateHeure(visa.dateVisa)} ({visa.mode === "PAPIER" ? "papier" : "électronique"})
                </li>
            ))}
        </ul>
    );

export default VisaListe;
