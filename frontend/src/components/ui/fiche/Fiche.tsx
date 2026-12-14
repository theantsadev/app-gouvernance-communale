import type { ReactNode } from "react";
import type { ChampFiche, SectionFiche } from "../../../types/fiche";
import "../../../assets/css/fiche-style.css";

type FicheProps<T extends object> = {
    titre: string;
    donnees: T;
    sections: SectionFiche<T>[];
    actions?: ReactNode;
};

const contenuChamp = <T extends object>(champ: ChampFiche<T>, donnees: T): ReactNode => {
    const valeur: unknown = champ.afficher
        ? champ.afficher(donnees)
        : (donnees as Record<string, unknown>)[champ.cle];
    if (valeur === null || valeur === undefined || valeur === "") return "—";
    if (typeof valeur === "boolean") return valeur ? "Oui" : "Non";
    return valeur as ReactNode;
};

const Fiche = <T extends object>({ titre, donnees, sections, actions }: FicheProps<T>) => (
    <article className="fiche">
        <header className="fiche-entete">
            <h1>{titre}</h1>
            {actions && <div className="fiche-actions">{actions}</div>}
        </header>
        {sections.map((section, index) => (
            <section className="fiche-section" key={section.titre ?? index}>
                {section.titre && <h2>{section.titre}</h2>}
                <dl className="fiche-champs">
                    {section.champs.map((champ) => (
                        <div className="fiche-champ" key={champ.cle}>
                            <dt>{champ.libelle}</dt>
                            <dd>{contenuChamp(champ, donnees)}</dd>
                        </div>
                    ))}
                </dl>
            </section>
        ))}
    </article>
);

export default Fiche;
