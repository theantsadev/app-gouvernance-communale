import type { StatistiqueCategorie } from "../../types/statistiques";

type GraphiqueBarresProps = {
    titre: string;
    donnees: StatistiqueCategorie[];
    messageVide?: string;
};

const GraphiqueBarres = ({
    titre,
    donnees,
    messageVide = "Aucune donnée pour cette période.",
}: GraphiqueBarresProps) => {
    const maximum = Math.max(1, ...donnees.map((donnee) => donnee.nombre));

    return (
        <section className="statistique-graphique">
            <h2>{titre}</h2>
            {donnees.length === 0 ? (
                <p className="statistique-graphique-vide">{messageVide}</p>
            ) : (
                <div className="statistique-barres">
                    {donnees.map((donnee) => (
                        <div className="statistique-barre-ligne" key={donnee.id}>
                            <span className="statistique-barre-libelle">{donnee.libelle}</span>
                            <div
                                className="statistique-barre-fond"
                                role="img"
                                aria-label={`${donnee.libelle} : ${donnee.nombre}`}
                            >
                                <span
                                    className="statistique-barre-valeur"
                                    style={{ width: `${(donnee.nombre / maximum) * 100}%` }}
                                />
                            </div>
                            <strong>{donnee.nombre}</strong>
                        </div>
                    ))}
                </div>
            )}
        </section>
    );
};

export default GraphiqueBarres;
