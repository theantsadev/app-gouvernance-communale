| ID | Catégorie | Module | Page | Tâche détaillée | Type | Qui | Estimation | Temps passé | Reste à faire | Avancement |
|---:|---|---|---|---|---|---|---:|---:|---:|---:|
| 0 | Préparation | Analyse et conception |  | Analyse, conception (E/A et base de données) | Global | ETU003327 | 3840 | 3840 | 0 | 100,00% |
| 1 | Préparation | Design |  | Maquettes des écrans (smartphone en priorité) | Affichage | ETU003327 | 1440 | 1440 | 0 | 100,00% |
| 2 | Préparation | Préparation technique |  | Renforcement des compétences nécessaires (Java, React.js, PostGIS) | Global | ETU003327 | 960 | 960 | 0 | 100,00% |
| 3 | Préparation | Préparation technique |  | Installation des environnements | Global | ETU003327 | 480 | 480 | 0 | 100,00% |
| 4 | Développement | Socle commun | Header | Création du header général | Affichage | ETU003327 | 20 | 20 | 0 | 100,00% |
| 5 | Développement | Socle commun | Sidebar | Création du sidebar  général | Affichage | ETU003327 | 20 | 20 | 0 | 100,00% |
| 6 | Développement | Socle commun | Footer | Création du footer général | Affichage | ETU003327 | 10 | 10 | 0 | 100,00% |
| 7 | Développement | Socle commun | Layout | Création du layout général réutilisable | Affichage | ETU003327 | 10 | 10 | 0 | 100,00% |
| AUTH | Développement | Authentification |  | Connexion et session sécurisée sans déconnexion, rôles ni permissions (USR-003) |  | ETU003327 | 720 | 0 | 720 | 0,00% |
| LOGIN001 | Développement | Authentification | LoginPage | Création de la page de login sous socle/auth | Affichage | ETU003327 | 10 | 10 | 0 | 100,00% |
| LOGIN002 | Développement | Authentification |  | Création de la classe Utilisateur (exactement attribut de la base en version camelCase sans renommage) sous socle/entity | Métier | ETU003327 | 5 | 5 | 0 | 100,00% |
| LOGIN003 | Développement | Authentification |  | Création de la classe ou record UtilisateurLib (idUtilisateur,email,nom,prenom) sous socle/lib | Métier | ETU003327 | 5 | 5 | 0 | 100,00% |
| LOGIN004 | Développement | Authentification |  | Création de la fonction UtilisateurLib login(LoginRequest requete) dans AuthService avec vérification de l'utilisateur, du mot de passe et du compte actif | Métier | ETU003327 | 30 | 30 | 0 | 100,00% |
| LOGIN005 | Développement | Authentification |  | Création de l'api : /api/socle/auth/login avec la fonction UtilisateurLib login(LoginRequest requete) dans AuthController | Métier | ETU003327 | 20 | 20 | 0 | 100,00% |
| LOGIN006 | Développement | Authentification |  | Creation de la fonction login(email,motDePasse) sous src/services/authApi.ts qui appelle /api/socle/auth/login | Intégration | ETU003327 | 20 | 20 | 0 | 100,00% |
| LOGIN007 | Développement | Authentification |  | Création de la classe LoginRequest (email,motDePasse) avec contrôle des champs sous socle/dto | Métier | ETU003327 | 5 | 5 | 0 | 100,00% |
| LOGIN008 | Développement | Authentification |  | Création de la classe HistoriqueConnexion (exactement attribut de la base en version camelCase sans renommage) sous socle/entity | Métier | ETU003327 | 5 | 5 | 0 | 100,00% |
| LOGIN009 | Développement | Authentification |  | Création de la fonction d'enregistrement des connexions et des échecs dans HistoriqueConnexionService avec une transaction séparée pour les échecs | Métier | ETU003327 | 15 | 15 | 0 | 100,00% |
| LOGIN010 | Développement | Authentification |  | Création du service de génération du token JWT avec durée et secret lus dans les variables d'environnement sous socle/security | Métier | ETU003327 | 20 | 20 | 0 | 100,00% |
| LOGIN011 | Tests | Authentification |  | Création des tests de connexion : champs invalides, identifiants invalides, compte désactivé, connexion valide et conservation de l'échec dans l'historique | Tests | ETU003327 | 30 | 30 | 0 | 100,00% |
| AUTH012 | Développement | Authentification |  | Création du client HTTP partagé sous src/services/apiClient.ts avec URL VITE_API_URL et transformation des erreurs en ApiError | Intégration | ETU003327 | 15 | 0 | 15 | 0,00% |
| AUTH013 | Développement | Authentification |  | Déplacement des types de l'authentification sous src/types et création du fichier .env.example avec VITE_API_URL sans secret | Intégration | ETU003327 | 10 | 10 | 0 | 100,00% |
| AUTH014 | Développement | Authentification |  | Création de la fonction d'initialisation du premier administrateur au démarrage avec ADMIN_EMAIL et ADMIN_PASSWORD seulement si aucun administrateur n'existe | Métier | ETU003327 | 30 | 30 | 0 | 100,00% |
| AUTH015 | Tests | Authentification |  | Création des tests d'initialisation du premier administrateur : création unique, variables absentes et administrateur déjà existant | Tests | ETU003327 | 20 | 20 | 0 | 100,00% |
| AUTH016 | Correction | Authentification |  | Correction de la configuration CORS pour autoriser le frontend selon CORS_ALLOWED_ORIGINS et traiter les requêtes OPTIONS | Correction | ETU003327 | 10 | 0 | 10 | 0,00% |
| SESSION001 | Développement | Authentification |  | Création de la classe SessionAuthentification (exactement attribut de la base en version camelCase sans renommage) sous socle/entity | Métier | ETU003327 | 5 | 5 | 0 | 100,00% |
| SESSION002 | Développement | Authentification |  | Création de la fonction de création, validation et révocation de la session dans SessionAuthentificationService | Métier | ETU003327 | 30 | 30 | 0 | 100,00% |
| SESSION003 | Développement | Authentification |  | Création du filtre JWT qui valide le token et la session avant de placer l'utilisateur connecté dans le SecurityContext | Métier | ETU003327 | 30 | 30 | 0 | 100,00% |
| SESSION004 | Développement | Authentification |  | Modification de la fonction login(email,motDePasse) pour créer une session persistée et retourner son token | Métier | ETU003327 | 20 | 20 | 0 | 100,00% |
| SESSION005 | Développement | Authentification |  | Création de l'api : /api/socle/auth/logout pour révoquer la session et enregistrer la déconnexion | Métier | ETU003327 | 20 | 20 | 0 | 100,00% |
| SESSION006 | Développement | Authentification |  | Création de l'api : /api/socle/auth/session/valid pour vérifier si la session courante est valide | Métier | ETU003327 | 15 | 15 | 0 | 100,00% |
| SESSION007 | Développement | Authentification |  | Création de l'api : /api/socle/utilisateur/current pour retourner l'utilisateur connecté depuis le SecurityContext | Métier | ETU003327 | 15 | 15 | 0 | 100,00% |
| SESSION008 | Développement | Authentification | Layout | Sécurisation du layout : vérifier la session au démarrage, rediriger vers /connexion si elle est absente ou invalide et ne jamais afficher de données utilisateur par défaut | Affichage | ETU003327 | 25 | 25 | 0 | 100,00% |
| SESSION009 | Développement | Authentification |  | Ajout du client partagé pour envoyer le token Authorization Bearer et supprimer la session sur une réponse 401 | Intégration | ETU003327 | 15 | 15 | 0 | 100,00% |
| SESSION010 | Développement | Authentification |  | Création de la fonction logout() sous src/services/authApi.ts qui appelle /api/socle/auth/logout et supprime commune.session | Intégration | ETU003327 | 10 | 10 | 0 | 100,00% |
| SESSION011 | Développement | Authentification |  | Création de la fonction sessionValide() sous src/services/authApi.ts qui appelle /api/socle/auth/session/valid | Intégration | ETU003327 | 10 | 10 | 0 | 100,00% |
| SESSION012 | Développement | Authentification |  | Création de la fonction utilisateurConnecte() sous src/services/authApi.ts qui appelle /api/socle/utilisateur/current | Intégration | ETU003327 | 10 | 10 | 0 | 100,00% |
| SESSION013 | Tests | Authentification |  | Création des tests de session : token absent, token expiré, session révoquée, déconnexion et utilisateur connecté | Tests | ETU003327 | 30 | 30 | 0 | 100,00% |
| RLPM | Développement | Socle commun |  | Gestion des rôles et permissions : maire, SG, chefs de service, agents, administrateur (USR-002) |  | ETU003327 | 1200 | 0 | 1200 | 0,00% |
| RLPM001 | Développement | Socle commun |  | Création des classes Role et Permission avec exactement les attributs dans la base en version camelCase | Métier | ETU003327 | 10 | 10 | 0 | 100,00% |
| RLPM002 | Développement | Socle commun |  | Liste permission rattaché à un role (fetch lazy) | Métier | ETU003327 | 5 | 5 | 0 | 100,00% |
| RLPM003 | Développement | Socle commun |  | Création de la classe CustomUserDetails implements UserDetails | Métier | ETU003327 | 5 | 5 | 0 | 100,00% |
| RLPM004 | Développement | Socle commun |  | Création de la classe  CustomUserDetailsService implements UserDetailsService | Métier | ETU003327 | 5 | 5 | 0 | 100,00% |
| RLPM005 | Développement | Socle commun |  | Intégration de la classe UserDetails dans JwtAuthenticationFilter | Métier | ETU003327 | 5 | 5 | 0 | 100,00% |
| RLPM006 | Développement | Socle commun | RoleList | Afficher la liste des rôles. | Affichage | ETU003327 | 5 | 5 | 0 | 100,00% |
| RLPM009 | Développement | Socle commun | RoleList | Exposer GET /api/socle/roles et retourner les rôles depuis RoleService. | Métier | ETU003327 | 3 | 3 | 0 | 100,00% |
| RLPM010 | Développement | Socle commun | RoleList | Appeler GET /api/socle/roles depuis le frontend pour alimenter la liste. | Intégration | ETU003327 | 3 | 3 | 0 | 100,00% |
| RLPM011 | Développement | Socle commun | RolePermission | Afficher les permissions rattachées au rôle sélectionné. | Affichage | ETU003327 | 5 | 5 | 0 | 100,00% |
| RLPM012 | Développement | Socle commun | RolePermission | Exposer GET /api/socle/roles/{idRole}/permissions et retourner les permissions du rôle depuis RoleService. | Métier | ETU003327 | 2 | 2 | 0 | 100,00% |
| RLPM013 | Développement | Socle commun | RolePermission | Appeler GET /api/socle/roles/{idRole}/permissions depuis le frontend pour alimenter la liste des permissions. | Intégration | ETU003327 | 2 | 2 | 0 | 100,00% |
| RLPM007 | Développement | Socle commun | RolePermission | Remplacer les permissions d’un rôle, avec la protection de l’administrateur. | Métier | ETU003327 | 10 | 0 | 10 | 0,00% |
| RLPM008 | Développement | Socle commun | RolePermission | Appel PUT /api/socle/roles/{id}/permissions et rafraîchissement du menu. | Intégration | ETU003327 | 10 | 0 | 10 | 0,00% |
| USR | Développement | Socle commun |  | CRUD comptes utilisateurs (USR-001) |  | ETU003327 | 480 | 0 | 480 | 0,00% |
| USR001 | Développement | Socle commun | UtilisateurForm | Création de la page pour la création d'utilisateur | Affichage | ETU003327 | 10 | 0 | 10 | 0,00% |
| USR002 | Développement | Socle commun | UtilisateurForm | Création de record UtilisateurRequest (LoginRequest infoConnexion,InfoPersonelle infoPerso , String idService, String idRole) | Métier | ETU003327 | 5 | 0 | 5 | 0,00% |
| USR003 | Développement | Socle commun | UtilisateurForm | Création de la fonction UtilisateurResponse creerUtilisateur(UtilisateurRequest requete) | Métier | ETU003327 | 20 | 0 | 20 | 0,00% |
| USR004 | Développement | Socle commun | UtilisateurForm | Exposition sous POST /api/socle/utilisateur | Métier | ETU003327 | 5 | 0 | 5 | 0,00% |
| USR005 | Développement | Socle commun | UtilisateurForm | Appel de POST /api/socle/utilisateur | Intégration | ETU003327 | 10 | 0 | 10 | 0,00% |
| USR-002 | Développement | Socle commun |  | Liste des comptes utilisateurs, réinitialisation du mot de passe et désactivation de compte |  | ETU003327 | 165 | 0 | 165 | 0,00% |
| USR006 | Développement | Socle commun | UtilisateurList | Création de la page UtilisateurList (Table généralisée, colonnes nom, e-mail, rôle, service, statut) | Affichage | ETU003327 | 10 | 0 | 10 | 0,00% |
| USR007 | Développement | Socle commun | UtilisateurList | Ajout de la colonne d'actions avec les boutons Réinitialiser le mot de passe et Désactiver (visible si le compte est actif) | Affichage | ETU003327 | 10 | 0 | 10 | 0,00% |
| USR008 | Développement | Socle commun | Colonne | Autorisation d'une colonne "actions" sans attribut dans le type Colonne | Affichage | ETU003327 | 5 | 0 | 5 | 0,00% |
| USR009 | Développement | Socle commun | UtilisateurList | Affichage du mot de passe temporaire (une seule fois, fermable) après réinitialisation | Affichage | ETU003327 | 10 | 0 | 10 | 0,00% |
| USR010 | Développement | Socle commun | UtilisateurListeResponse | Création du record UtilisateurListeResponse avec fromEntity | Métier | ETU003327 | 5 | 0 | 5 | 0,00% |
| USR011 | Développement | Socle commun | MotDePasseTemporaireResponse | Création du record MotDePasseTemporaireResponse | Métier | ETU003327 | 5 | 0 | 5 | 0,00% |
| USR012 | Développement | Socle commun | Utilisateur | Ajout des méthodes desactiver() et changerMotDePasseHash(String nouveauHash) | Métier | ETU003327 | 5 | 0 | 5 | 0,00% |
| USR013 | Développement | Socle commun | AuthException | Ajout des erreurs UTILISATEUR_INTROUVABLE, COMPTE_DEJA_DESACTIVE et AUTO_DESACTIVATION_INTERDITE (AuthException + ErreurHandler) | Métier | ETU003327 | 10 | 0 | 10 | 0,00% |
| USR014 | Développement | Socle commun | UtilisateurService | Création de la fonction List<UtilisateurListeResponse> listerUtilisateurs() | Métier | ETU003327 | 10 | 0 | 10 | 0,00% |
| USR015 | Développement | Socle commun | UtilisateurService | Création de la fonction void desactiverUtilisateur(String idUtilisateur, String idUtilisateurConnecte) (compte actif uniquement, pas d'auto-désactivation, rollback en cas d'erreur) | Métier | ETU003327 | 15 | 0 | 15 | 0,00% |
| USR016 | Développement | Socle commun | UtilisateurService | Création de la fonction String reinitialiserMotDePasse(String idUtilisateur) (génération et hash du mot de passe temporaire) | Métier | ETU003327 | 20 | 0 | 20 | 0,00% |
| USR017 | Développement | Socle commun | UtilisateurController | Exposition sous GET /api/socle/utilisateur | Métier | ETU003327 | 5 | 0 | 5 | 0,00% |
| USR018 | Développement | Socle commun | UtilisateurController | Exposition sous PATCH /api/socle/utilisateur/{id}/desactivation | Métier | ETU003327 | 5 | 0 | 5 | 0,00% |
| USR019 | Développement | Socle commun | UtilisateurController | Exposition sous POST /api/socle/utilisateur/{id}/reinitialisation-mot-de-passe | Métier | ETU003327 | 5 | 0 | 5 | 0,00% |
| USR020 | Développement | Socle commun | UtilisateurRepository | Ajout de findAllByOrderByNomAscPrenomAsc avec @EntityGraph sur le rôle | Base | ETU003327 | 5 | 0 | 5 | 0,00% |
| USR021 | Développement | Socle commun | UtilisateurListeResponse | Création des types UtilisateurListeResponse et MotDePasseTemporaireResponse côté front | Intégration | ETU003327 | 5 | 0 | 5 | 0,00% |
| USR022 | Développement | Socle commun | UtilisateurList | Création de listerUtilisateurs dans utilisateurApi et appel de GET /api/socle/utilisateur avec useChargement | Intégration | ETU003327 | 10 | 0 | 10 | 0,00% |
| USR023 | Développement | Socle commun | UtilisateurList | Création de desactiverUtilisateur et reinitialiserMotDePasse dans utilisateurApi et appel depuis les boutons (PATCH .../desactivation, POST .../reinitialisation-mot-de-passe) | Intégration | ETU003327 | 20 | 0 | 20 | 0,00% |
| USR024 | Développement | Socle commun | App | Ajout de la route /utilisateurs vers UtilisateurList | Intégration | ETU003327 | 5 | 0 | 5 | 0,00% |
| 11 | Développement | Socle commun |  | Référentiels : FKT, types de signalement, statuts, services (SYS-001) |  | ETU003327 | 480 | 0 | 480 | 0,00% |
| SYS001 | Développement | Socle commun | Desactivable | Création de la classe mère Desactivable (champ actif, activer, desactiver) | Métier | ETU003327 | 5 | 0 | 5 | 0,00% |
| SYS002 | Développement | Socle commun | ServiceCommunal | Création de l'entité ServiceCommunal (table SERVICE) | Métier | ETU003327 | 10 | 0 | 10 | 0,00% |
| SYS003 | Développement | Socle commun | Fkt | Création de l'entité Fkt (table FKT, sans la limite géographique) | Métier | ETU003327 | 10 | 0 | 10 | 0,00% |
| SYS004 | Développement | Socle commun | TypeSignalement | Création de l'entité TypeSignalement (table TYPE_SIGNALEMENT, liée au service) | Métier | ETU003327 | 10 | 0 | 10 | 0,00% |
| SYS005 | Développement | Socle commun | Statut | Création de l'entité Statut (table STATUT) | Métier | ETU003327 | 10 | 0 | 10 | 0,00% |
| SYS006 | Développement | Socle commun | Statuts | Création des constantes de statut (8 types d'objet, 40 statuts) avec calcul de l'identifiant | Métier | ETU003327 | 20 | 0 | 20 | 0,00% |
| 12 | Développement | Socle commun |  | Stockage et consultation des pièces jointes (SYS-003) |  | ETU003327 | 480 | 0 | 480 | 0,00% |
| 13 | Développement | Socle commun |  | Fiches des agents (SIG-020) |  | ETU003327 | 480 | 0 | 480 | 0,00% |
| AGT001 | Développement | Signalements | AgentList | Création de la page AgentList (Table généralisée, colonnes matricule, nom, fonction, service, FKT, disponibilité, statut) | Affichage | ETU003327 | 10 | 0 | 10 | 0,00% |
| AGT002 | Développement | Signalements | AgentList | Ajout de la colonne d'actions avec le lien Modifier et le bouton Désactiver (visible si l'agent est actif) | Affichage | ETU003327 | 10 | 0 | 10 | 0,00% |
| AGT003 | Développement | Signalements | useActionLigne | Création du hook useActionLigne (verrou du bouton et message d'erreur d'une action sur une ligne) | Affichage | ETU003327 | 10 | 0 | 10 | 0,00% |
| AGT004 | Développement | Signalements | AgentForm | Création de la page AgentForm pour la création et la modification d'un agent (listes déroulantes service et FKT) | Affichage | ETU003327 | 20 | 0 | 20 | 0,00% |
| AGT005 | Développement | Signalements | menuPrincipal | Ajout du groupe de menu Gestion des agents | Affichage | ETU003327 | 5 | 0 | 5 | 0,00% |
| AGT006 | Développement | Signalements | Agent | Création de l'entité Agent (table AGENT) avec la méthode modifier | Métier | ETU003327 | 10 | 0 | 10 | 0,00% |
| AGT007 | Développement | Signalements | AgentRequest | Création du record AgentRequest avec valider et normalisee | Métier | ETU003327 | 10 | 0 | 10 | 0,00% |
| AGT008 | Développement | Signalements | AgentResponse | Création du record AgentResponse avec fromEntity | Métier | ETU003327 | 5 | 0 | 5 | 0,00% |
| AGT009 | Développement | Signalements | OptionResponse | Création du record OptionResponse (élément de liste déroulante) | Métier | ETU003327 | 5 | 0 | 5 | 0,00% |
| AGT010 | Développement | Signalements | ReferentielService | Création de ReferentielService : listerServices, listerFkt, findServiceActif, findFktActifOuNull | Métier | ETU003327 | 15 | 0 | 15 | 0,00% |
| AGT011 | Développement | Signalements | AuthException | Ajout des erreurs AGENT_INTROUVABLE et AGENT_DEJA_DESACTIVE (AuthException + ErreurHandler) | Métier | ETU003327 | 5 | 0 | 5 | 0,00% |
| AGT012 | Développement | Signalements | AgentService | Création des fonctions List<AgentResponse> listerAgents() et AgentResponse consulterAgent(String idAgent) | Métier | ETU003327 | 10 | 0 | 10 | 0,00% |
| AGT013 | Développement | Signalements | AgentService | Création de la fonction AgentResponse creerAgent(AgentRequest requete) (matricule unique, service et FKT actifs, rollback en cas d'erreur) | Métier | ETU003327 | 15 | 0 | 15 | 0,00% |
| AGT014 | Développement | Signalements | AgentService | Création de la fonction AgentResponse modifierAgent(String idAgent, AgentRequest requete) | Métier | ETU003327 | 15 | 0 | 15 | 0,00% |
| AGT015 | Développement | Signalements | AgentService | Création de la fonction void desactiverAgent(String idAgent) (agent actif uniquement) | Métier | ETU003327 | 10 | 0 | 10 | 0,00% |
| AGT016 | Développement | Signalements | AgentController | Exposition sous GET /api/socle/agent, GET /api/socle/agent/{id}, POST, PUT /{id} et PATCH /{id}/desactivation | Métier | ETU003327 | 15 | 0 | 15 | 0,00% |
| AGT017 | Développement | Signalements | ReferentielController | Exposition sous GET /api/socle/service et GET /api/socle/fkt | Métier | ETU003327 | 5 | 0 | 5 | 0,00% |
| AGT018 | Développement | Signalements | AgentRepository | Création des repositories AgentRepository (EntityGraph, matricule unique, genererId), ServiceCommunalRepository et FktRepository | Base | ETU003327 | 10 | 0 | 10 | 0,00% |
| AGT019 | Développement | Signalements | SEQUENCE | Ajout de la séquence AGE dans la table SEQUENCE | Base | ETU003327 | 5 | 0 | 5 | 0,00% |
| AGT020 | Développement | Signalements | agent | Création des types front AgentResponse, AgentRequest et OptionResponse | Intégration | ETU003327 | 5 | 0 | 5 | 0,00% |
| AGT021 | Développement | Signalements | agentApi | Création de agentApi et referentielApi (mêmes noms de fonctions que le back) | Intégration | ETU003327 | 15 | 0 | 15 | 0,00% |
| AGT022 | Développement | Signalements | AgentList | Appel de GET /api/socle/agent avec useChargement et de PATCH .../desactivation depuis le bouton | Intégration | ETU003327 | 10 | 0 | 10 | 0,00% |
| AGT023 | Développement | Signalements | AgentForm | Appel de POST /api/socle/agent, PUT /api/socle/agent/{id} et des listes déroulantes | Intégration | ETU003327 | 15 | 0 | 15 | 0,00% |
| AGT024 | Développement | Signalements | App | Ajout des routes /agents, /agents/creer et /agents/:idAgent/modifier | Intégration | ETU003327 | 5 | 0 | 5 | 0,00% |
| AGT025 | Développement | Signalements | FormEntite | Ajout de la propriété valeursDepart à FormEntite (préremplissage pour la modification) | Affichage | ETU003327 | 10 | 0 | 10 | 0,00% |
| AGT026 | Développement | Signalements | entiteMeta | Création de versOptionsSelect et utilisation pour les listes de services dans UtilisateurForm | Intégration | ETU003327 | 5 | 0 | 5 | 0,00% |
| SYS007 | Développement | Socle commun | ChampFichier | Création du composant ChampFichier (choix du fichier, contrôle de taille, nom et taille affichés, remise à zéro) | Affichage | ETU003327 | 20 | 0 | 20 | 0,00% |
| SYS008 | Développement | Socle commun | PiecesJointes | Création du composant PiecesJointes (tableau des pièces, ajout, boutons Télécharger et Retirer) | Affichage | ETU003327 | 20 | 0 | 20 | 0,00% |
| SYS009 | Développement | Socle commun | fichier | Création de utils/fichier (formaterTaille, enregistrerFichier, constantes de taille et de types) | Affichage | ETU003327 | 5 | 0 | 5 | 0,00% |
| SYS010 | Développement | Socle commun | PieceJointe | Création de l'entité PieceJointe (table PIECE_JOINTE) | Métier | ETU003327 | 10 | 0 | 10 | 0,00% |
| SYS011 | Développement | Socle commun | TypeObjet | Création de l'énumération TypeObjet (objets attachables, table et colonne identifiant) | Métier | ETU003327 | 10 | 0 | 10 | 0,00% |
| SYS012 | Développement | Socle commun | TypeFichier | Création de TypeFichier (détection PDF, JPEG, PNG par le contenu) | Métier | ETU003327 | 15 | 0 | 15 | 0,00% |
| SYS013 | Développement | Socle commun | StockageFichier | Création de StockageFichier (enregistrer, lire, supprimer, contrôle du chemin) | Métier | ETU003327 | 20 | 0 | 20 | 0,00% |
| SYS014 | Développement | Socle commun | PieceJointeResponse | Création des records PieceJointeResponse et FichierTelecharge | Métier | ETU003327 | 5 | 0 | 5 | 0,00% |
| SYS015 | Développement | Socle commun | AuthException | Ajout des erreurs PIECE_JOINTE_INTROUVABLE, OBJET_INTROUVABLE et FICHIER_TROP_VOLUMINEUX (AuthException + ErreurHandler) | Métier | ETU003327 | 10 | 0 | 10 | 0,00% |
| SYS016 | Développement | Socle commun | PieceJointeService | Création de la fonction PieceJointeResponse ajouterPieceJointe(...) (contrôles, objet existant, format réel, écriture, nettoyage en cas d'échec) | Métier | ETU003327 | 30 | 0 | 30 | 0,00% |
| SYS017 | Développement | Socle commun | PieceJointeService | Création des fonctions listerPiecesJointes et FichierTelecharge telechargerPieceJointe | Métier | ETU003327 | 15 | 0 | 15 | 0,00% |
| SYS018 | Développement | Socle commun | PieceJointeService | Création de la fonction void retirerPieceJointe(String idPieceJointe) | Métier | ETU003327 | 10 | 0 | 10 | 0,00% |
| SYS019 | Développement | Socle commun | PieceJointeController | Exposition sous GET /api/socle/piece-jointe, POST (multipart), GET /{id}/fichier et PATCH /{id}/desactivation | Métier | ETU003327 | 20 | 0 | 20 | 0,00% |
| SYS020 | Développement | Socle commun | PieceJointeRepository | Création de PieceJointeRepository (pièces actives d'un objet, genererId) | Base | ETU003327 | 5 | 0 | 5 | 0,00% |
| SYS021 | Développement | Socle commun | ObjetExistenceRepository | Création de ObjetExistenceRepository (existence d'un objet par type) | Base | ETU003327 | 10 | 0 | 10 | 0,00% |
| SYS022 | Développement | Socle commun | SEQUENCE | Ajout de la séquence PIJ dans la table SEQUENCE | Base | ETU003327 | 5 | 0 | 5 | 0,00% |
| SYS023 | Développement | Socle commun | application.properties | Configuration multipart (10 Mo), dossier de stockage STOCKAGE_DOSSIER, ajout de stockage/ au .gitignore | Base | ETU003327 | 5 | 0 | 5 | 0,00% |
| SYS024 | Développement | Socle commun | apiClient | Gestion du FormData (pas de Content-Type JSON) et création de apiFetchBlob | Intégration | ETU003327 | 10 | 0 | 10 | 0,00% |
| SYS025 | Développement | Socle commun | pieceJointeApi | Création du type PieceJointeResponse et de pieceJointeApi (mêmes noms de fonctions que le back) | Intégration | ETU003327 | 15 | 0 | 15 | 0,00% |
| SYS026 | Développement | Socle commun | PiecesJointes | Appel de la liste, de l'ajout, du téléchargement et du retrait depuis PiecesJointes | Intégration | ETU003327 | 20 | 0 | 20 | 0,00% |
| SYS027 | Développement | Socle commun | FormEntite | Ajout de la propriété children à FormEntite (champ fichier dans un formulaire de création) | Affichage | ETU003327 | 5 | 0 | 5 | 0,00% |
| SYS028 | Développement | Socle commun | donnees-test.sql | Création des données de test pour TYPE_SIGNALEMENT, URGENCE et RISQUE | Base | ETU003327 | 5 | 0 | 0 | 100,00% |
| 14 | Développement | Signalements et interventions | SignalementForm | Enregistrement d'un signalement avec numéro d'arrivée automatique (SIG-001) | Affichage, Métier, Base, Intégration | ETU003327 | 960 | 0 | 0 | 100,00% |
| 15 | Développement | Signalements et interventions |  | Visa du chef FKT (SIG-002) |  | ETU003327 | 240 | 0 | 240 | 0,00% |
| VIS001 | Développement | Socle commun | ChampModeEtScan | Création du composant ChampModeEtScan (mode papier ou électronique, scan obligatoire si papier), partagé avec la page de décision | Affichage | ETU003327 | 20 | 0 | 20 | 0,00% |
| VIS002 | Développement | Socle commun | PageVisa | Création de la page généralisée PageVisa (nom et fonction du signataire, date, mode, boutons Annuler et Viser) | Affichage | ETU003327 | 25 | 0 | 25 | 0,00% |
| VIS003 | Développement | Socle commun | date | Création de utils/date (maintenantPourInput) | Affichage | ETU003327 | 5 | 0 | 5 | 0,00% |
| VIS004 | Développement | Socle commun | ModeSaisie | Création de ModeSaisie, TypeVisa et de la classe Temps (heure de la commune) | Métier | ETU003327 | 15 | 0 | 15 | 0,00% |
| VIS005 | Développement | Socle commun | Visa | Création de l'entité Visa (table VISA) et ajout de VISA dans TypeObjet | Métier | ETU003327 | 10 | 0 | 10 | 0,00% |
| VIS006 | Développement | Socle commun | VisaRequest | Création du record VisaRequest avec valider, normalisee et lecture de la date | Métier | ETU003327 | 20 | 0 | 20 | 0,00% |
| VIS007 | Développement | Socle commun | VisaResponse | Création du record VisaResponse avec fromEntity | Métier | ETU003327 | 5 | 0 | 5 | 0,00% |
| VIS008 | Développement | Socle commun | RegleVisa | Création de l'interface RegleVisa (conditions propres à chaque type de visa) | Métier | ETU003327 | 5 | 0 | 5 | 0,00% |
| VIS009 | Développement | Socle commun | VisaService | Création de la fonction VisaResponse enregistrerVisa(VisaRequest requete, MultipartFile fichier, String idUtilisateur) (objet existant, visa unique, scan papier rattaché au visa, rollback en cas d'erreur) | Métier | ETU003327 | 40 | 0 | 40 | 0,00% |
| VIS010 | Développement | Socle commun | VisaService | Création de la fonction List<VisaResponse> listerVisas(String typeObjet, String idObjet) | Métier | ETU003327 | 10 | 0 | 10 | 0,00% |
| VIS011 | Développement | Socle commun | AuthException | Ajout de l'erreur VISA_DEJA_ENREGISTRE (AuthException + ErreurHandler) | Métier | ETU003327 | 5 | 0 | 5 | 0,00% |
| VIS012 | Développement | Socle commun | VisaController | Exposition sous POST /api/socle/visa (multipart) et GET /api/socle/visa | Métier | ETU003327 | 15 | 0 | 15 | 0,00% |
| VIS013 | Développement | Socle commun | VisaRepository | Création de VisaRepository (visa existant, liste par objet, genererId) | Base | ETU003327 | 10 | 0 | 10 | 0,00% |
| VIS014 | Développement | Socle commun | visaApi | Création des types visa et saisie et de visaApi (mêmes noms de fonctions que le back) | Intégration | ETU003327 | 15 | 0 | 15 | 0,00% |
| VIS015 | Développement | Socle commun | PageVisa | Appel de POST /api/socle/visa en multipart depuis PageVisa | Intégration | ETU003327 | 10 | 0 | 10 | 0,00% |
| VIS016 | Développement | Signalements et interventions | SignalementVisaFkt | Création de la page SignalementVisaFkt (visa FKT d'un signalement) et de sa route | Intégration | ETU003327 | 10 | 0 | 10 | 0,00% |
| 16 | Développement | Signalements et interventions |  | Qualification et priorisation du signalement (SIG-003) |  | ETU003327 | 480 | 0 | 480 | 0,00% |
| 17 | Développement | Signalements et interventions |  | Établissement du devis (SIG-013) |  | ETU003327 | 720 | 0 | 720 | 0,00% |
| DVS006 | Développement | Signalements et interventions | Devis | Création des entités Devis (OneToMany cascade sur ses lignes, total calculé) et DevisLigne (montant calculé en BigDecimal) | Métier | ETU003327 | 25 | 0 | 25 | 0,00% |
| DVS007 | Développement | Signalements et interventions | DevisRequest | Création des records DevisRequest et DevisLigneRequest (valider, normalisee, limites de montants, date) | Métier | ETU003327 | 30 | 0 | 30 | 0,00% |
| DVS008 | Développement | Signalements et interventions | DevisResponse | Création des records DevisResponse et DevisLigneResponse avec fromEntity | Métier | ETU003327 | 10 | 0 | 10 | 0,00% |
| DVS009 | Développement | Signalements et interventions | Signalement | Ajout de la méthode changerStatut à Signalement | Métier | ETU003327 | 5 | 0 | 5 | 0,00% |
| DVS010 | Développement | Signalements et interventions | AuthException | Ajout des erreurs STATUT_INCOMPATIBLE et DEVIS_INTROUVABLE (AuthException + ErreurHandler) | Métier | ETU003327 | 10 | 0 | 10 | 0,00% |
| DVS011 | Développement | Signalements et interventions | DevisService | Création de la fonction DevisResponse etablirDevis(DevisRequest requete, String idUtilisateur, String idServiceUtilisateur) (signalement verrouillé, qualifié, pas de devis en cours, version, soumis au maire, statut du signalement, historique, rollback en cas d'erreur) | Métier | ETU003327 | 50 | 0 | 50 | 0,00% |
| DVS012 | Développement | Signalements et interventions | DevisService | Création des fonctions consulterDevis et listerDevis (périmètre du service) | Métier | ETU003327 | 20 | 0 | 20 | 0,00% |
| DVS013 | Développement | Signalements et interventions | DevisController | Exposition sous POST /api/signalement/devis, GET /{id} et GET ?idSignalement= | Métier | ETU003327 | 15 | 0 | 15 | 0,00% |
| DVS014 | Développement | Signalements et interventions | DevisRepository | Création de DevisRepository (dernier devis, liste par signalement, genererId DEV et DVL) | Base | ETU003327 | 15 | 0 | 15 | 0,00% |
| DVS015 | Développement | Signalements et interventions | SignalementRepository | Ajout de findPourModification (verrou pessimiste du signalement) | Base | ETU003327 | 5 | 0 | 5 | 0,00% |
| DVS016 | Développement | Signalements et interventions | devis | Mise à jour des types devis front (lignes, statut, modifiable) | Intégration | ETU003327 | 5 | 0 | 5 | 0,00% |
| 18 | Développement | Signalements et interventions |  | Validation du devis par le maire et décision de la Finance (SIG-014, SIG-015) |  | ETU003327 | 480 | 0 | 480 | 0,00% |
| 19 | Développement | Signalements et interventions |  | Ordre de mission avec numéro automatique et visa du maire (SIG-007, SIG-008) |  | ETU003327 | 720 | 0 | 720 | 0,00% |
| 20 | Développement | Signalements et interventions |  | Planification d'une intervention et affectation des agents (SIG-009) |  | ETU003327 | 720 | 0 | 720 | 0,00% |
| 21 | Développement | Signalements et interventions |  | Planning de la semaine par agent et par FKT (SIG-010) |  | ETU003327 | 720 | 0 | 720 | 0,00% |
| 22 | Développement | Signalements et interventions |  | Enregistrement d'une descente (SIG-006) |  | ETU003327 | 720 | 720 | 0 | 100,00% |
| 23 | Développement | Signalements et interventions |  | Clôture d'une intervention avec rapport et coût réel (SIG-011) |  | ETU003327 | 720 | 0 | 720 | 0,00% |
| 24 | Développement | Signalements et interventions |  | Suivi des statuts et historique des actions (SIG-004) |  | ETU003327 | 720 | 0 | 720 | 0,00% |
| 25 | Développement | Signalements et interventions |  | Recherche et filtres (SIG-005) |  | ETU003327 | 480 | 0 | 480 | 0,00% |
| 26 | Développement | Signalements et interventions |  | Statistiques des signalements et interventions (SIG-018) |  | ETU003327 | 720 | 0 | 720 | 0,00% |
| 27 | Développement | Plaintes entre citoyens |  | Ouverture d'une procédure de plainte et suivi des statuts (EHA-011) |  | ETU003327 | 720 | 0 | 720 | 0,00% |
| 28 | Développement | Plaintes entre citoyens |  | Émission de la convocation avec numéro automatique et coupon de retour (EHA-012) |  | ETU003327 | 720 | 0 | 720 | 0,00% |
| 29 | Développement | Plaintes entre citoyens |  | Rapport de réunion : décision, délai et échéance (EHA-014) |  | ETU003327 | 720 | 0 | 720 | 0,00% |
| 30 | Développement | Urbanisme |  | Demande de permis et suivi des statuts (URB-001, URB-003) |  | ETU003327 | 720 | 0 | 720 | 0,00% |
| 31 | Développement | Urbanisme |  | Pièces jointes et vérification des 6 pièces (URB-002) |  | ETU003327 | 480 | 0 | 480 | 0,00% |
| 32 | Développement | Urbanisme |  | Décision du maire : accord ou refus avec motif (URB-004) |  | ETU003327 | 240 | 0 | 240 | 0,00% |
| 33 | Développement | Urbanisme |  | Statistiques de zone sur la fiche du dossier (URB-005) |  | ETU003327 | 480 | 0 | 480 | 0,00% |
| 34 | Développement | Urbanisme |  | Descente de contrôle de conformité (URB-007) |  | ETU003327 | 480 | 0 | 480 | 0,00% |
| 35 | Développement | Urbanisme |  | Recherche multicritère des dossiers (URB-006) |  | ETU003327 | 240 | 0 | 240 | 0,00% |
| 36 | Développement | Urbanisme |  | Statistiques de l'urbanisme (URB-010) |  | ETU003327 | 720 | 0 | 720 | 0,00% |
| 37 | Développement | Tableau de bord du maire |  | Vue d'ensemble par service : en cours, terminés, en attente (TDB-001) |  | ETU003327 | 960 | 0 | 960 | 0,00% |
| 38 | Développement | Tableau de bord du maire |  | Zones prioritaires par nombre de signalements (TDB-003) |  | ETU003327 | 480 | 0 | 480 | 0,00% |
| 39 | Développement | Tableau de bord du maire |  | Filtres par période et par FKT (TDB-002) |  | ETU003327 | 480 | 0 | 480 | 0,00% |
| 40 | Développement | Imprévus |  | Marge pour imprévus (cahier des charges, section 15) |  | ETU003327 | 1440 | 0 | 1440 | 0,00% |
| 41 | Tests |  |  | Tests, intégration et corrections |  | ETU003327 | 1920 | 0 | 1920 | 0,00% |
| 42 | Déploiement |  |  | Déploiement |  | ETU003327 | 480 | 0 | 480 | 0,00% |
| 43 | Formation |  |  | Rédaction du manuel d'utilisation |  | ETU003327 | 480 | 0 | 480 | 0,00% |
| 44 | Formation |  |  | Formation des utilisateurs |  | ETU003327 | 480 | 0 | 480 | 0,00% |
| 45 | Gestion de projet |  |  | Gestion de projet |  | ETU003327 | 480 | 0 | 480 | 0,00% |
