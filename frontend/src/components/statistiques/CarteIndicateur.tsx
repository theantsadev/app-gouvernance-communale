type CarteIndicateurProps = {
    libelle: string;
    valeur: string | number;
    detail?: string;
};

const CarteIndicateur = ({ libelle, valeur, detail }: CarteIndicateurProps) => (
    <article className="statistique-indicateur">
        <h2>{libelle}</h2>
        <strong>{valeur}</strong>
        {detail && <p>{detail}</p>}
    </article>
);

export default CarteIndicateur;
