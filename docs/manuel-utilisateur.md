# Manuel utilisateur

## Gérer les comptes utilisateurs

Après connexion, ouvrez la page `/utilisateurs` pour consulter les comptes,
leur rôle, leur service et leur statut.

### Réinitialiser un mot de passe

1. Sur la ligne du compte, sélectionnez **Réinitialiser le mot de passe**.
2. Confirmez l'action.
3. Transmettez le mot de passe temporaire affiché à l'utilisateur par un canal
   sûr. Il n'est affiché qu'une seule fois.
4. Fermez le message après l'avoir communiqué.

La réinitialisation remplace immédiatement le mot de passe précédent. Aucun
courriel n'est envoyé automatiquement.

### Désactiver un compte

1. Sur la ligne d'un compte actif, sélectionnez **Désactiver**.
2. Confirmez l'action.

Un compte désactivé n'est pas supprimé. L'utilisateur connecté ne peut pas
désactiver son propre compte.

> La restriction de ces opérations par rôle ou permission doit être ajoutée
> avant d'exposer cette page à des utilisateurs non-administrateurs.

## Enregistrer un signalement

L'écran **Gestion des signalements → Créer un signalement** est en cours de
réalisation. Il présente les champs du demandeur, la description, la
localisation administrative, les dates et les pièces jointes. Les référentiels
de FKT et de service sont chargés depuis l'application. La validation métier
et le schéma SQL sont préparés, mais les routes de l'API ne sont pas encore
intégrées.

À ce stade, le bouton **Enregistrer le signalement** est désactivé : aucune
donnée saisie sur cet écran n'est enregistrée.
