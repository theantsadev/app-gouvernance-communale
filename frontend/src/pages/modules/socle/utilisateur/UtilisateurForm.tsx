import { useNavigate } from "react-router";
import FormEntite from "../../../../components/ui/form/FormEntite";
import { getAllRoles } from "../../../../services/roleApi";
import { creerUtilisateur } from "../../../../services/utilisateurApi";
import type { UtilisateurRequest } from "../../../../types/utilisateur";
import { defEntite, versOptionsSelect } from "../../../../utils/entiteMeta";
import { listerServices } from "../../../../services/referentielApi";

// Valeurs du formulaire : à plat (équivalent de l'entité)
type UtilisateurValeurs = {
    email: string;
    motDePasse: string;
    nom: string;
    prenom: string;
    telephone: string;
    idService: string;
    idRole: string;
};

// Intégration : transforme les valeurs à plat en UtilisateurRequest (un champ vide devient absent)
const versUtilisateurRequest = (saisie: UtilisateurValeurs): UtilisateurRequest => ({
    login: { email: saisie.email, motDePasse: saisie.motDePasse },
    infoPersonnelle: { nom: saisie.nom, prenom: saisie.prenom, telephone: saisie.telephone || undefined },
    idService: saisie.idService || undefined,
    idRole: saisie.idRole,
});

const ID_ROLE_CHEF_SERVICE = "CHEF_SERVICE";

// Affichage : description de l'entité, d'après la maquette creer-utilisateur
const utilisateurMeta = defEntite<UtilisateurValeurs>({
    email: { label: "E-mail", type: "email", required: true, autoComplete: "off", section: "Info connexion" },

    motDePasse: { label: "Mot de passe", type: "password", required: true, autoComplete: "new-password", section: "Info connexion" },

    nom: { label: "Nom", required: true, autoComplete: "off", section: "Info personnelle" },

    prenom: { label: "Prénom", required: true, autoComplete: "off", section: "Info personnelle" },

    telephone: { label: "Téléphone", type: "tel", autoComplete: "off", section: "Info personnelle" },

    idService: {
        label: "Service", type: "select", section: "Info société",
        required: (valeurs) => valeurs.idRole === ID_ROLE_CHEF_SERVICE,
        source: async () => versOptionsSelect(await listerServices()),
    },

    idRole: {
        label: "Rôle", type: "select", required: true, section: "Info société",
        source: async () => (await getAllRoles()).map((role) => ({ valeur: role.idRole, libelle: role.nom })),
    },
});




const UtilisateurForm = () => {
    const navigate = useNavigate();

    // Intégration : appelle l'API puis redirige vers la liste
    const envoyer = async (saisie: UtilisateurValeurs) => {
        await creerUtilisateur(versUtilisateurRequest(saisie));
        navigate("/utilisateurs");
    };

    return (
        <section aria-labelledby="utilisateur-titre">
            <h1 id="utilisateur-titre">Créer un utilisateur</h1>
            <FormEntite meta={utilisateurMeta} envoyer={envoyer}
                libelleBouton="Créer l'utilisateur" libelleBoutonEnCours="Création..." />
        </section>
    );
};

export default UtilisateurForm;