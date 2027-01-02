import type { DelaiHebdomadaire } from "../../types/statistiques";

type GraphiqueLigneProps = {
    titre: string;
    donnees: DelaiHebdomadaire[];
    messageVide?: string;
};

const LARGEUR = 620;
const HAUTEUR = 250;
const MARGE_GAUCHE = 44;
const MARGE_DROITE = 14;
const MARGE_HAUT = 18;
const MARGE_BAS = 38;

const GraphiqueLigne = ({
    titre,
    donnees,
    messageVide = "Aucun délai calculable pour cette période.",
}: GraphiqueLigneProps) => {
    const maximum = Math.max(1, ...donnees.map((donnee) => donnee.moyenneJoursOuvres));
    const largeurGraphique = LARGEUR - MARGE_GAUCHE - MARGE_DROITE;
    const hauteurGraphique = HAUTEUR - MARGE_HAUT - MARGE_BAS;
    const points = donnees.map((donnee, index) => {
        const x = MARGE_GAUCHE + index * (largeurGraphique / Math.max(1, donnees.length - 1));
        const y = MARGE_HAUT + hauteurGraphique
            - (donnee.moyenneJoursOuvres / maximum) * hauteurGraphique;
        return { ...donnee, x, y };
    });

    return (
        <section className="statistique-graphique">
            <h2>{titre}</h2>
            {donnees.length === 0 ? (
                <p className="statistique-graphique-vide">{messageVide}</p>
            ) : (
                <div className="statistique-ligne-conteneur">
                    <svg
                        className="statistique-ligne"
                        viewBox={`0 0 ${LARGEUR} ${HAUTEUR}`}
                        role="img"
                        aria-label={`${titre}, ${donnees.map(
                            (donnee) => `${donnee.periode} : ${donnee.moyenneJoursOuvres} jours`,
                        ).join(", ")}`}
                    >
                        <title>{titre}</title>
                        {[0, 0.5, 1].map((ratio) => {
                            const y = MARGE_HAUT + ratio * hauteurGraphique;
                            const valeur = (maximum * (1 - ratio)).toFixed(1);
                            return (
                                <g key={ratio}>
                                    <line
                                        x1={MARGE_GAUCHE}
                                        x2={LARGEUR - MARGE_DROITE}
                                        y1={y}
                                        y2={y}
                                        className="statistique-ligne-grille"
                                    />
                                    <text x={MARGE_GAUCHE - 8} y={y + 4} textAnchor="end">
                                        {valeur}
                                    </text>
                                </g>
                            );
                        })}
                        {points.length > 1 && (
                            <polyline
                                points={points.map((point) => `${point.x},${point.y}`).join(" ")}
                                className="statistique-ligne-trace"
                            />
                        )}
                        {points.map((point) => (
                            <g key={point.periode}>
                                <circle cx={point.x} cy={point.y} r="4" className="statistique-ligne-point" />
                                <text x={point.x} y={HAUTEUR - 12} textAnchor="middle">
                                    {point.periode}
                                </text>
                            </g>
                        ))}
                    </svg>
                    <p className="statistique-ligne-unite">Délai moyen en jours ouvrés</p>
                </div>
            )}
        </section>
    );
};

export default GraphiqueLigne;
