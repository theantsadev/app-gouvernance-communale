import { useState } from "react";
import Table from "../../../../components/ui/table/Table";
import { useChargement } from "../../../../hooks/useChargement";
import {
    desactiverUtilisateur,
    listerUtilisateurs,
    reinitialiserMotDePasse,
} from "../../../../services/utilisateurApi";
import type { ApiError } from "../../../../types/api";
import type { Colonne } from "../../../../types/colonne";
import type { UtilisateurListeResponse } from "../../../../types/utilisateur";

type MotDePasseAffiche = { email: string; motDePasseTemporaire: string };

const UtilisateurList = () => {
    const { donnees: utilisateurs, chargement, erreur, recharger } =
        useChargement<UtilisateurListeResponse[]>(listerUtilisateurs, []);

    const [actionEnCours, setActionEnCours] = useState<string | null>(null);
    const [erreurAction, setErreurAction] = useState<string | null>(null);
    const [motDePasseAffiche, setMotDePasseAffiche] = useState<MotDePasseAffiche | null>(null);

    // Affichage : exécute une action sur un compte puis gère l'état commun (verrou, erreur).
    const executerAction = async (idUtilisateur: string, action: () => Promise<void>) => {
        setActionEnCours(idUtilisateur);
        setErreurAction(null);
        try {
            await action();
        } catch (cause) {
            setErreurAction((cause as ApiError).message);
        } finally {
            setActionEnCours(null);
        }
    };

    const desactiver = (utilisateur: UtilisateurListeResponse) => {
        if (!window.confirm(`Désactiver le compte de ${utilisateur.prenom} ${utilisateur.nom} ?`)) return;
        void executerAction(utilisateur.idUtilisateur, async () => {
            await desactiverUtilisateur(utilisateur.idUtilisateur);
            recharger();
        });
    };

    const reinitialiser = (utilisateur: UtilisateurListeResponse) => {
        if (!window.confirm(`Réinitialiser le mot de passe de ${utilisateur.prenom} ${utilisateur.nom} ?`)) return;
        void executerAction(utilisateur.idUtilisateur, async () => {
            const reponse = await reinitialiserMotDePasse(utilisateur.idUtilisateur);
            setMotDePasseAffiche({
                email: utilisateur.email,
                motDePasseTemporaire: reponse.motDePasseTemporaire,
            });
        });
    };

    const colonnes: Colonne<UtilisateurListeResponse>[] = [
        { cle: "nom", titre: "Nom", afficher: (u) => `${u.prenom} ${u.nom}` },
        { cle: "email", titre: "E-mail" },
        { cle: "idRole", titre: "Rôle" },
        { cle: "idService", titre: "Service" },
        { cle: "actif", titre: "Statut", afficher: (u) => (u.actif ? "Actif" : "Désactivé") },
        {
            cle: "actions",
            titre: "Actions",
            afficher: (u) => (
                <>
                    <button
                        type="button"
                        disabled={actionEnCours === u.idUtilisateur}
                        onClick={() => reinitialiser(u)}
                    >
                        Réinitialiser le mot de passe
                    </button>
                    {u.actif && (
                        <button
                            type="button"
                            disabled={actionEnCours === u.idUtilisateur}
                            onClick={() => desactiver(u)}
                        >
                            Désactiver
                        </button>
                    )}
                </>
            ),
        },
    ];

    return (
        <section>
            <h1>Liste des utilisateurs</h1>

            {erreur && <p role="alert">{erreur.message}</p>}
            {erreurAction && <p role="alert">{erreurAction}</p>}

            {motDePasseAffiche && (
                <div role="status">
                    <p>
                        Mot de passe temporaire de {motDePasseAffiche.email} :{" "}
                        <strong>{motDePasseAffiche.motDePasseTemporaire}</strong>
                    </p>
                    <p>Il ne sera plus affiché : communiquez-le à l'utilisateur maintenant.</p>
                    <button type="button" onClick={() => setMotDePasseAffiche(null)}>Fermer</button>
                </div>
            )}

            <Table
                colonnes={colonnes}
                lignes={utilisateurs}
                obtenirCle={(u) => u.idUtilisateur}
                messageVide={chargement ? "Chargement..." : "Aucun utilisateur."}
            />
        </section>
    );
};

export default UtilisateurList;