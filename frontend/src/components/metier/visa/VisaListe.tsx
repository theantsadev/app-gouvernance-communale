import type { VisaResponse } from "../../../types/visa";
import { formaterDateHeure } from "../../../utils/date";
import { LIBELLES_VISA } from "../../../utils/visa";

// Affichage : visas enregistrés sur un objet
const VisaListe = ({ visas }: { visas: VisaResponse[] }) =>
    visas.length === 0 ? <>Aucun visa enregistré</> : (
        <ul>
            {visas.map((visa) => (
                <li key={visa.idVisa}>
                   {LIBELLES_VISA[visa.typeVisa]} :{" "}
                    {visa.signataireNom},{" "}
                    {formaterDateHeure(visa.dateVisa)} ({visa.mode === "PAPIER" ? "papier" : "électronique"})
                </li>
            ))}
        </ul>
    );

export default VisaListe;
