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

## Enregistrer une descente de mission

1. Ouvrez la fiche d'un ordre de mission visé et sélectionnez
   **Enregistrer une descente**. Un ordre qui n'est pas visé ne permet pas
   d'accéder au formulaire.
2. Renseignez la localité, la date, les heures éventuelles et les observations.
   La date ne peut pas précéder celle d'émission de l'ordre. Si les deux heures
   sont renseignées, le départ doit être après l'arrivée.
3. Les agents de l'intervention sont cochés par défaut. Décochez ceux qui
   n'étaient pas présents; au moins un agent doit rester sélectionné.
4. Facultativement, placez le point de la descente sur la carte, puis
   sélectionnez **Enregistrer la descente**.
5. La fiche de la descente affiche les informations, les agents, le point et
   les photos. Si aucun visa FKT n'est enregistré, sélectionnez **Viser FKT**.

Le premier visa FKT d'une descente fait passer l'intervention à « Réalisée » et
le signalement à « Intervention réalisée ».

## Qualifier un signalement

Depuis la fiche d'un signalement modifiable, sélectionnez **Qualifier** pour
choisir le type correspondant au service, le niveau d'urgence et les risques.
Les choix proposés proviennent des référentiels configurés pour le service.
Dans une base de test, des valeurs d'exemple peuvent être chargées par
l'administrateur avant les essais.

## Consulter le suivi d'un signalement

Depuis la fiche d'un signalement, sélectionnez **Voir le suivi** pour consulter
les étapes enregistrées, leurs changements de statut, leur auteur et leur motif.
La liste est affichée dans l'ordre chronologique. Sélectionnez **Retour à la
fiche** pour revenir aux informations du signalement.

## Consulter les statistiques des signalements

Les utilisateurs autorisés par la permission **voir:statistique** (maire,
secrétaire général et chefs de service) ouvrent **Gestion des signalements →
Statistiques**. Les chefs de service voient uniquement les données de leur
service; le maire et le secrétaire général consultent les données de la commune.

La période de réception est initialisée au mois en cours. Les filtres permettent
de choisir une période, un FKT, un type et un statut. Les indicateurs et
graphiques sont recalculés à partir des signalements et interventions enregistrés.
Les interventions planifiées sont comptées comme **En attente**; les interventions
réalisées ou clôturées sont regroupées sous **Réalisées**.

Le délai moyen concerne les signalements clôturés. Il est calculé entre le
lendemain de la réception et la date de clôture, en jours du lundi au vendredi;
les jours fériés ne sont pas déduits faute de calendrier des jours fériés dans
l'application.
