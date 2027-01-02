import type { CSSProperties } from "react";
import type { StatistiqueCategorie } from "../../types/statistiques";

const COULEURS = ["#0f766e", "#2563eb", "#d97706", "#7c3aed", "#dc2626"];

type GraphiqueCirculaireProps = {
    titre: string;
    donnees: StatistiqueCategorie[];
    messageVide?: string;
};

const GraphiqueCirculaire = ({
    titre,
    donnees,
    messageVide = "Aucune donnée pour cette période.",
}: GraphiqueCirculaireProps) => {
    const total = donnees.reduce((somme, donnee) => somme + donnee.nombre, 0);
    let cumul = 0;
    const tranches = donnees
        .map((donnee, index) => ({ donnee, index }))
        .filter(({ donnee }) => donnee.nombre > 0)
        .map(({ donnee, index }) => {
            const debut = (cumul / total) * 100;
            cumul += donnee.nombre;
            return `${COULEURS[index % COULEURS.length]} ${debut}% ${(cumul / total) * 100}%`;
        });
    const styleCercle: CSSProperties = {
        background: total > 0 ? `conic-gradient(${tranches.join(", ")})` : "#e2e8f0",
    };

    return (
        <section className="statistique-graphique">
            <h2>{titre}</h2>
            {total === 0 ? (
                <p className="statistique-graphique-vide">{messageVide}</p>
            ) : (
                <div className="statistique-circulaire-contenu">
                    <div
                        className="statistique-circulaire"
                        style={styleCercle}
                        role="img"
                        aria-label={`${titre}, ${total} au total`}
                    >
                        <span>{total}</span>
                    </div>
                    <ul className="statistique-legende">
                        {donnees.map((donnee, index) => (
                            <li key={donnee.id}>
                                <span
                                    className="statistique-legende-couleur"
                                    style={{ backgroundColor: COULEURS[index % COULEURS.length] }}
                                    aria-hidden="true"
                                />
                                <span>{donnee.libelle}</span>
                                <strong>{donnee.nombre}</strong>
                            </li>
                        ))}
                    </ul>
                </div>
            )}
        </section>
    );
};

export default GraphiqueCirculaire;
