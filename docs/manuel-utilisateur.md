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

1. Ouvrez **Gestion des signalements → Créer un signalement**.
2. Facultativement, recherchez un demandeur existant par nom ou téléphone, ou
   ajoutez une nouvelle personne. Vous pouvez ajouter plusieurs demandeurs.
3. Renseignez le canal de réception, la description, le FKT, le service chargé
   du traitement et la date de réception. L'objet, le quartier, le lot et la
   date de la lettre sont facultatifs.
4. Facultativement, joignez le scan de la lettre et une ou plusieurs photos.
5. Sélectionnez **Enregistrer le signalement**. Après validation, l'écran
   confirme l'enregistrement et affiche le numéro d'arrivée attribué.

Si une pièce jointe échoue après l'enregistrement, l'écran affiche les fichiers
concernés : le signalement lui-même reste enregistré et ne doit pas être soumis
une seconde fois.

## Qualifier un signalement

Depuis la fiche d'un signalement modifiable, sélectionnez **Qualifier** pour
choisir le type correspondant au service, le niveau d'urgence et les risques.
Les choix proposés proviennent des référentiels configurés pour le service.
Dans une base de test, des valeurs d'exemple peuvent être chargées par
l'administrateur avant les essais.
