# 🛠️ Documentation Technique<br>Pacman Générateur de Code Java Backend

📅 Historique des mises à jour

- 20/05/2025 : Initialisation du document.
- 04/06/2025 : Ajouts : Coffre-fort, Héritage, Relations, Règles de gestion, Transactions.
- 01/09/2025 : Modifications : Validation, Installation, Introduction, Structure générale du sommaire.
- 01/09/2025 : Ajouts : Création d'un projet client, Génération d'un projet client.
- 24/11/2025 : Ajouts : Création d'un projet client React, Génération d'un projet client React.
- 05/12/2025 : Ajouts : Relation (0,\*)/(1,\*) et objets métier.
- 12/01/2026 : Ajouts : Authentification avec la librairie SSO du ministère.
- 16/03/2026 : Ajouts : Mise en place du stockage S3.
- 07/04/2026 : Ajouts : Sécurisation de la configuration.
- 11/05/2026 : Ajouts : Génération des tests fonctionnels d'API.
- 24/05/2026 : Ajouts : Complétion du stockage S3 avec versionning/retention/immutabilité.
- 09/06/2026 : Ajouts : Mise en place des traitements asynchrones.
- 09/07/2026 : Ajouts : Contrôle d'isolation des données.
- 29/07/2026 : Modifications : Contrôle d'isolation des données.
- 12/08/2026 : Ajouts : Migration Spring Boot 4.
- 13/08/2026 : Modifications : Logging.
- 28/08/2026 : Adaptation Pacman sur Studio 6.0.0.
- 16/10/2026 : Ajouts : Complétion tests karaté au niveau du domaine.
- 23/11/2026 : Modifications : Gestion des références et peuplement de la base de données.
- 26/11/2026 : Ajouts : Mise en place de Stomp (Push).
- 18/12/2026 : Ajouts : Mise en place de l'horodatage.
- 31/12/2026 : Ajouts : Mise en place des signatures.
---

## 🚀 Introduction
---
Cette documentation décrit le fonctionnement du plugin Eclipse **Pacman**, nouvelle version **V5**, dont l'objectif est de générer automatiquement du code Java à partir de différentes modélisations graphiques sous ISD (Information System Designer). 

Elle apporte l'ensemble des informations nécessaires sur la modélisation et la génération  : 

- d'une application de type **backend** afin de mettre à disposition un ou plusieurs services REST pour une application de type **frontend**.  

- d'une application de type **backend<->frontend** afin de mettre à disposition du **backend** une librairie permettant d'appeler un fournisseur de services externes et de chainer les appels. Il est ainsi possible d'avoir un **backend** qui va lui-même appeler des services externes et retourner l'ensemble des informations éventuellement complétées par les informations issues directement du  **backend**. 
  
  Dans le cadre de ce document l'api utilisée sera l'api "*TheTVDB*" qui permet d'interroger une base de données contenant des films et séries télévisées (https://www.thetvdb.com/).

Elle est destinée aux développeurs souhaitant comprendre et utiliser l'ensemble des générateurs. 

Il est à noter que cette documentation ne rentre pas dans les détails de la modélisation de l'application, aspect dont les bases sont censées être déjà connues et maîtrisées par les developpeurs qui vont utiliser cette version du plugin  **pacman**. Se reporter aux différents documents ad hoc pour plus d'informations sur ce sujet.

❗ Les nommages des différentes classes est ici donné avec la configuration par défaut du fichier de nommage qui est généré avec un nouveau projet. Il sont donc susceptibles d'évoluer en fonction des règles précisées par les développeurs de l'application cible.

❗ De nombreux exemples de code Java sont donnés dans le cadre de ce document, afin de ne pas rendre le code trop verbeux et trop long à lire, ces exemples ont pour la plupart, été expurgés de la majorité des commentaires de type Javadoc.

## 🧩 Plugin et architecture hexagonale
---
### Plugin Pacman
Pacman V5 est un un générateur de code basé sur  : 

* **Spring Boot** : framework Java open-source conçu pour simplifier le développement d'applications Spring. Il permet de créer des applications prêtes à l'emploi avec un minimum de configuration, grâce à une approche "opinionated" (préconfigurée). Il intègre un serveur embarqué (comme Tomcat) et gère automatiquement les dépendances via Spring Boot Starters. C'est un choix courant pour développer des API REST et, de manière plus générale, des microservices en Java.

* **l'architecture hexagonale** : style d'architecture logicielle qui vise à isoler le cœur métier (la logique d'application) des détails techniques (comme les bases de données, les APIs, les interfaces utilisateur). Le cœur communique avec l'extérieur via des "ports" (interfaces), que des "adapters" implémentent. Cela facilite les tests, la maintenance et l'évolution, tout en favorisant une forte séparation des responsabilités.

### Architecture hexagonale
Si le framework SpringBoot ne nécessite pas d'explication particulière dans le cadre de ce document (les développeurs qui vont utiliser les générateurs Pacman sont censés être familier avec cette technologie) , un rappel plus approfondi est toutefois primordial concernant l'architecture hexagonale et ses diverses implications dans l'utilisation des générateurs.

Comme précité, l'objectif principal de l'architecture hexagonale est de séparer complètement la couche métier et les différentes couches techniques qui permettent d'utiliser ce métier. 

Pour simplifier à ce niveau du document, la couche métier est généralement appelée "domaine" et les autres couches sont intégrées dans ce que l'on appelle "l'infrastructure".  Il est surtout utile de retenir (comme vu plus haut) qu'il s'agit d'une architecture de type "*port - adapters*", au niveau Java, les "*ports*" seront donc des interfaces (au sens premier du terme) qui vont permettre aux différents couches de communiquer entre elles. Les implémentations quant à elles, seront des "*adapters*" qui implémenteront ces interfaces.

Dans le cadre de **Pacman** cette architecture a été choisie car elle apporte (entre autres), deux avantages particulièrement intéressants : 

* Grâce à cette isolation, le cœur de l'application (le domaine) n'a aucune connaissance directe de l'implémentation des interfaces techniques (comme les bases de données, les API externes ou les frameworks). Cela autorise, par exemple, à placer le code métier et le code d'infrastructure dans deux dépôts Git distincts. Ainsi, le dépôt contenant la logique métier peut être partagé ou ouvert sans exposer les détails sensibles ou propriétaires liés à l'infrastructure, ce qui renforçe la sécurité, la confidentialité et la portabilité du domaine métier.

* En encapsulant les dépendances techniques derrière des interfaces (*ports*), toute implémentation spécifique (*adaptateur*) peut être modifiée, remplacée ou mise à jour de manière transparente pour la logique métier. Ainsi, il est possible de migrer d'un framework web, d'un ORM ou d'un système de messagerie vers un autre sans réécrire ou altérer le code métier. Cette indépendance garantit une meilleure pérennité du cœur fonctionnel de l'application et réduit les coûts liés aux évolutions technologiques.

❗  Il est à noter toutefois, un inconvient majeur de cette architecture. Dans le cadre de services de type CRUD (ou plus généralement pour des services qui ne font que manipuler des informations en base de données), la couche métier sert uniquement de "passe-plat" entre les couches d'appel et les couches de persistance et n'apporte pas nécessairement de plus-value.

Voici un bref schéma récapitulatif de cette architecture (en rapport avec l'état actuel des générateurs de pacman) : 

<div align="center">
  <img src="images/pcm-hexagonal-1.png" alt="Architecture hexagonale" width="500">
</div>

### Pacman et l'hexagonal

La manière dont Pacman gère et structure un projet en fonction de l'architecture hexagonale est la suivante (diffère très peu du standard). Il convient en premier lieu de noter que, en architecture hexagonale, le vocabulaire varie selon les auteurs et les contextes, d'où l'importance (de manière générale) de bien définir les termes dès le départ d'un projet pour assurer une compréhension commune et éviter toute ambiguïté dans l'architecture. 

Les ports entrants (*inbound ports*) représentent les points d'entrée vers le cœur métier : ce sont généralement des interfaces définies dans le domaine que les adaptateurs entrants (par exemple, un contrôleur REST ou une interface utilisateur) appellent. Les ports sortants (*outbound ports*), eux, sont les interfaces que le domaine utilise pour solliciter des services externes (comme une base de données ou un service distant). Leurs implémentations sont fournies par des adaptateurs sortants. 

Certains parlent aussi d'API pour désigner les ports (*inbound*), et de SPI (Service Provider Interface) pour désigner les ports *outbound*. Les "*use cases*" ou cas d'usage incarnent la logique applicative et sont souvent mis en œuvre via des services métier appelés par les ports entrants. Le terme "*features*" peut quant à lui désigner un regroupement fonctionnel de use cases, surtout dans des approches modulaires ou orientées produit. Cependant, bien que la terminologie puisse varier, l'objectif reste toujours le même : séparer clairement les responsabilités.

Pour Pacman lors de l'initialisation d'un projet, le générateur va toujours créer quatre projets distincts qui sont respectivement : 

 - ***[Nom du projet]*** : capsule pour l'ensemble des trois autres projets. Pacman étant un générateur qui produit des projets de type "Maven", ce projet contient donc le fichier de configuration parent (pom.xml) qui gère l'ensemble des ressources disponibles (librairies, plugins, etc...) et de manière générale le cycle de vie du projet pendant sa phase de développement. 

- ***[Nom du projet]-model*** : contient les différents fichiers de modélisation de l'application ainsi que les fichiers de configuration pour les options de génération de l'application. Ce projet ne contient (et ne doit contenir) aucun code. 

- ***[Nom du projet]-domain*** : comme précité, contient l'ensemble des services métier. Ce projet ne contient aucune référence à un quelconque framework ou code technique. Il embarque toutes les ressources nécessaires pour pouvoir fonctionner (au niveau métier) en totale autonomie, ce qui englobe  les classes métier, les éventuelles exceptions métier, les classes de test, les classes pour les règles d'exigences, etc... En termes de vocabulaire, il est à juste noter que si, au niveau métier, on manipule des objets de transfert (DTO), au niveau des packages, on parlera toujours plutôt d'entités afin d'être raccord avec l'infrastructure.

- ***[Nom du projet]-server*** : le projet dit "d'infrastructure" qui contient l'ensemble du code d'exécution pour que l'utilisateur externe puisse intéragir avec le code métier. Vu la verbosité inhérente à ce type d'architecture et au nombre élevé de classes et/ou d'interfaces qu'elle entraine, il a été décidé de "couper" la notion générale d'infrastructure en deux afin de mieux structurer la répartition du code (packages). On parlera donc "d'application" pour toute la partie "*inbounds*" et "d'infrastructure" uniquement pour la partie "*outbounds*". Par ailleurs, on délaisse la notion de "*use case*", trop proche d'UML, et on parlera donc de "*features*" pour les services métier ainsi que de "*providers*" pour les services techniques (accès à la couche de persistance).


## 🛠️ Installation
---
### Prérequis
- Version Information System Designer  :  6.0.0+  (https://www.isdesigner.org et https://github.com/ObeoNetwork/InformationSystem/releases)
- JDK : 21+

### Plugins externes

1 - Vérification de la version pour l'IDE

Avant de commencer l'installation ou l'utilisation du plugin, il est indispensable de vérifier que l'IDE Information System Designer (ISD) utilisé correspond bien à la version 6.0.0 requise. Pour cela, ouvrez ISD puis accédez au menu "*Help/About Information System Designer*". Dans la fenêtre d'information, contrôlez attentivement le numéro de version affiché ainsi que les détails de la plateforme. Assurez-vous que la version indiquée est au moins la 6.0.0, afin de garantir la compatibilité complète du plugin et d'éviter tout comportement inattendu ou erreur d'exécution liée à une version non conforme de l'environnement d'ISD.

<div align="center">
  <img src="images/pcm-ecr-about-version.png" alt="Installation" width="500">
</div>

2 - Installation des plugins d'édition

Si leur installation est optionnelle, les plugins d'édition SQL, JSON, YAML dans l'IDE Eclipse sont  toutefois fortement recommandés pour améliorer la lisibilité, la cohérence et la fiabilité du développement. Ces plugins apportent des fonctionnalités clés telles que la coloration syntaxique, la validation de la structure, l'auto-complétion et la détection précoce des erreurs, facilitant ainsi l'édition des fichiers de configuration, des scripts de base de données et des paramètres de journalisation. 

En centralisant ces outils dans l'environnement de développement, le développeur gagne en productivité, réduit les risques d'erreurs de syntaxe ou de configuration, et assure une meilleure conformité aux standards techniques du projet.

<div align="center">
  <img src="images/pcm-ecr-plugin-editor-sql-json.png" alt="Installation" width="500">
</div>
<div align="center">
  <img src="images/pcm-ecr-plugin-editor-yaml.png" alt="Installation" width="500">
</div>

3 - Installation plugin SLF4J

L'installation du plugin SLF4J dans Eclipse est particulièrement utile pour faciliter la gestion et la configuration de la journalisation au sein des applications. Il permet d'améliorer l'édition des fichiers de configuration liés au logging en offrant une meilleure lisibilité, une aide à la structuration et une détection plus rapide des incohérences. Grâce à ce plugin, le développeur peut configurer et maintenir plus efficacement les mécanismes de traçabilité, indispensables au diagnostic, au suivi des comportements applicatifs et à l'analyse des erreurs, tout en garantissant une utilisation cohérente et standardisée de l'API SLF4J dans le code.

<div align="center">
  <img src="images/pcm-ecr-pluginm2e-sl4j.png" alt="Installation" width="500">
</div>

3 - Installation plugin M2E

L'installation et la configuration de Maven dans Eclipse sont essentielles pour assurer une gestion fiable et cohérente du cycle de vie des projets. Maven permet d'automatiser la gestion des dépendances, la compilation, les tests et le packaging des applications, tout en garantissant l'uniformité des versions utilisées au sein du projet. Son intégration dans l'IDE facilite l'import, la mise à jour et la maintenance des projets, réduit les erreurs liées aux dépendances manquantes ou incompatibles, et améliore la reproductibilité des builds, aussi bien en environnement de développement que d'intégration continue.

<div align="center">
  <img src="images/pcm-ecr-plugin-m2e-wtp.png" alt="Installation" width="500">
</div>

### Plugin Pacman

1 - Téléchargement du plugin  

- Le plugin (sous forme de fichier au format .zip) est téléchargeable à partir de l'URI suivante : https://github.com/spi4j/pacman-back...
- Charger le plugin et le stocker dans un répertoire de votre choix sur le disque. 

1b - Compilation des sources (développement)

Il est aussi possible de récupérer l'ensemble des sources et de les compiler (JDK 21 au minimum et Maven 3.9.16 ❗ Ne pas monter en 3.10.0 cela pose des problématiques avec tycho 5.0.2 !) afin d'obtenir l'update site.

Les différentes étapes sont les suivantes : 

- Créer un répertoire sur le disque local
- Lancer la commande : ```git clone https://github.com/spi4j/pacman-back.git```
- Se positionner dans le répertoire ```cd pacman-back```
- Lancer la commande : ```mvn clean install -P integration```
- Récupérer le zip de l'update site dans le répertoire ***target*** du projet ***fr.pacman.update***

2 - Installation dans Eclipse  

- Ouvrir Information System Designer et aller dans le menu "*/Help/Install New Software...*".
- Cliquer sur le bouton "*Add*".
- Cliquer sur le bouton "*Archive*".
- Rechercher et sélectionner l'archive **Pacman** (format .zip) préalablement chargée sur le disque.

<div align="center">
  <img src="images/pcm-ecr-install-new-software.png" alt="Installation" width="500">
</div>

- Cliquer sur le bouton "*Add*".
- Cliquer sur le bouton "Select All".
- Décocher la case "*Contact all updates sites during install to find required software*".

<div align="center">
  <img src="images/pcm-ecr-install-pacman-back.png" alt="Installation" width="500">
</div>

- Cliquer sur le bouton "*Next*".
- Vérifier la bonne prise en compte de l'ensemble des plugins qui vont être installés.

<div align="center">
  <img src="images/pcm-ecr-liste-plugin-install.png" alt="Installation" width="500">
</div>

- Cliquer sur le bouton "*Finish*"
- **Pacman** n'étant pas signé, cliquer sur le bouton "Select All".

<div align="center">
  <img src="images/pcm-ecr-trust-all.png" alt="Installation" width="500">
</div>

- Cliquer sur le bouton "*True Selected*".

<div align="center">
  <img src="images/pcm-ecr-restart-install.png" alt="Installation" width="500">
</div>

- Valider la demande de redémarrage pour ISD en cliquant sur le bouton "*Restart Now*".


3 - Vérification de l'installation  
 
- Aller dans le menu "*/Help/About Obeo Designer Entreprise Edition....*".
- Vérifier la présence de l'icône **Pacman** au niveau de la fenêtre avec la liste des plugins installés. (icône non contractuelle)

<div align="center">
  <img src="images/pcm-ecr-about.png" alt="Installation" width="500">
</div>

- Il est aussi possible d'aller voir plus loin en cliquant sur le bouton "*Installation Details*" et en vérifiant la liste des plugins au niveau du premier onglet "*Installed Software*".

<div align="center">
  <img src="images/pcm-installed-softwares.png" alt="Installation" width="500">
</div>

## ☕ Création du projet  
 ---
 
❗ Avant toute création de projet, il est impératif de vérifier qu'aucun antivirus, pare-feu ou logiciel de sécurité (notamment avec inspection SSL/HTTPS) ne bloque l'accès aux dépôts Maven, aux certificats ou aux connexions réseau nécessaires au téléchargement des dépendances. Certains outils de sécurité peuvent intercepter les communications HTTPS et provoquer des erreurs de résolution de dépendances ou de certificats. Le cas échéant, il convient de désactiver temporairement ces protections ou de les configurer correctement (ajout des certificats requis, exclusions réseau) avant de lancer la création ou la construction du projet.
 
Une fois ISD activé, se positionner sur la perspective "*Modeling*", située en haut à gauche de l'IDE.   
![Perspective "Modeling"](images/pcm-modeling.png)

Puis, se positionner (comme tout autre création de projet) sur la vue "*Model Explorer*" et effectuer un click droit "*New/Project...*" ou se positionner dans le menu "*File/New/Project...*" en haut de l'IDE. 

<div align="center">
  <img src="images/pcm-new-project-1.png" alt="Nouveau projet pacman" width="500">
</div>

Naviguer dans l'arborescence jusqu'au répertoire "*IS Designer*" et sélectionner "*Projet Cali*". Une fenêtre de création d'un nouvel applicatif de type "Pacman" apparait alors afin de saisir les diverses informations structurantes pour la génération du projet. 

### Wizard de création

Trois onglets sont disponibles : 

➤ **Projet** : Saisir le nom désiré pour le projet, ainsi que l'auteur ou l'organisme, par défaut le package racine est automatiquement créé en fonction du nom prélablement saisi. Il est toutefois possible de le modifier manuellement en le saisissant directement dans le champ prévu à cet effet. Au niveau des options la version actuelle de **Pacman** ne permet de créer que des projets de services REST avec le framework SpringBoot. Le champ Framework" ne contient pour l'instant qu'une seule valeur, à l'heure de l'écriture de ce document. Enfin sélectionner la (ou les) bases de données à l'aide des deux listes déroulantes et des deux boutons pour faire passer la sélection de l'une à l'autre des listes.

❗ La base H2 est toujours embarquée par défaut, ne serait-ce que pour les tests unitaires.

<div align="center">
  <img src="images/pcm-new-project-2.png" alt="Nouveau projet pacman" width="500">
</div>

➤ **Base de données** : Comme son nom l'indique, cet onglet permet de saisir l'ensemble des informations spécifiques aux bases de données (hormis la sélection des bases qui a été effectuée au niveau de l'onglet précédent). Si les tables on besoin d'un préfixe au niveau des scripts SQL (ex : "*TBL\_*" ou "*MATABLE\_*", etc...) le saisir au niveau du champ prévu à cet effet, de même pour la création d'un schéma. Il est par ailleurs possible de saisir une liste de champs supplémentaires qui seront automatiquement ajoutés à toutes les tables (donc à toutes les entités modélisées). 

Trois types de champ sont prédéfinis (il suffit juste de les sélectionner, la ligne n'est pas saisissable par la suite) : 

- *Xtopsup* : ajoute un indicateur de suppression logique (automatiquement géré par Spring Data).
- *Xdmaj* : ajoute une date de dernière modification (automatiquement gérée par Spring Data).
- *Xuuid* : ajoute un identifiant universel (en plus de la clé primaire), géré par Pacman.
 
Par ailleurs, il est possible de rajouter autants de champs supplémentaires que désirés, en sélectionnant le type, puis en renseignant les différentes rubriques.

<div align="center">
  <img src="images/pcm-new-project-3.png" alt="Nouveau projet pacman" width="500">
</div>

Exemple avec les trois champs prédéfinis (pour annuler une sélection, sélectionner la ligne blanche en première position dans la liste déroulante) : 

<div align="center">
  <img src="images/pcm-new-project-3-b.png" alt="Nouveau projet pacman" width="500">
</div>

❗ Ces champs sont uniquement destinés à la couche de persistance, ils sont donc remontés uniquement au niveau des objets métier pour des éventuels traitements associés à la valeur de ces attributs, mais ne passent jamais la couche métier et ne sont donc jamais transmis au niveau des services REST. Un seul champ fait exception à cette règle, le champ *Xuuid*.

➤ **Autre** : 

Il s'agit ici de l'ensemble des autres options qui permettent de prendre les décisions structurantes pour la création du squelette de l'application. Il est possible de cocher la rubrique "*Utilisation librairie SSO ministère*" qui permet d'ajouter la librairie intermédiaire pour une connexion facilitée avec le réseau du ministère des armées. La rubrique "*Règles de gestion*" quant à elle, permet de saisir (si besoin) un préfixe pour le nom de l'ensemble des règles qui vont être modélisées (par exemple "*REQ\_XXXXXXX*" ou "*REGLE\_GES\_XXXXX*"). 

Les rubriques "*Contrôle d'isolation des données*" permettent, quant à elles, d'activer le contrôle IDOR pour vérifier la cohérence des paramètres pour l'ensemble des services REST et éviter la modification malveillante des URIS. 

❗ Il est à noter que deux options (dont une seule doit être sélectionnée) sont disponibles car **Pacman** permet deux systèmes pour le contrôle de cohérence des différents paramètres pour les services : 

- "*Contrôle d'isolation des données (ctx)*" : le contrôle est géré par un contexte de session au niveau du backend, le frontend n'a aucun rôle à jouer, aucune donnée à transmettre, mais cela signique que les services sont de type "*statefull*", ce qui peut être une contrainte.

- "*Contrôle d'isolation des données (jwt)*" : le contrôle est géré par un jeton jwt qui est transmi à chaque appel de service. Le frontend doit alors créer et modifier le jeton en fonction des différents éléments liés au contrôle. Ceci est plus contraignant mais permet de conserver des services de type "*stateless*". Par contre, le frontend doit être exécuté au niveau du serveur et on pas au niveau du client (react, angular, etc...) car, dans ce dernier cas, le client ne peut être considéré comme "de confiance" par le backend pour le décodage du jeton.

❗ Attention, la librairie de connexion pour le ministère des armées n'est pas disponible dans le cas de l'utilisation des générateur **Pacman** hors du réseau interne du ministère. Il est donc inutile de cocher cette case dans le cadre d'une utilisation open source.

<div align="center">
  <img src="images/pcm-new-project-4.png" alt="Nouveau projet pacman" width="500">
</div>

Enfin, il est possible de demander un audit (logs) de l'ensemble des appels pour les différents services rest ainsi que pour les opérations d'authentification. Pour cela se réferer respectivement aux rubriques "*Activation des logs sur appel service*" et "*Activation des logs sur authentification*".

❗ Bien noter que le contrôle de la saisie est effectué en temps réel et que le bouton "*Finish*" ne sera pas activé tant que la saisie utilisateur n'aura pas passé l'ensemble des contrôles de cohérence. Il est donc important de toujours vérifier le message informatif en haut du formulaire afin de vérifier ce qui manque ou n'est pas conforme au niveau de la saisie.

Une fois la validation du formulaire effectuée en cliquant sur le bouton "*Finish*",  des vues vont être automatiquement activées (si certaines ne le sont pas déjà) au niveau de l'IDE. 
Il s'agit des vues suivantes : 

- **Properties** : La vue de saisie des propriétés par rapports aux modélisations.
- **Problems** : La vue concernant l'ensemble des problèmes sur l'application.
- **Progress** : La vue affichant la progression des tâches.
- **ErrorLog** : La vue concernant les erreurs et informations sur les générations.
- **JUnit** : La vue concernant les tests unitaires.
- **Récapitulatif pour le projet** : Si la case "*Affichage automatique du fichier lisezmoi*" a été cochée au niveau du formulaire de création du projet, vue affichant le récapitulatif HTML pour la création du projet.
- **Rapport de validation** : La vue qui permet de visualiser et corriger les différentes erreurs de validation (si présentes).

❗ Selon l'état de l'IDE (juste ouvert, développeur ayant déjà travaillé dessus, etc...), il se peut que la création initiale du projet prenne un peu de temps, l'IDE ayant besoin de charger de nombreuses ressources pour travailler. Suivre les différentes étapes de la création à l'aide de la vue de progression des tâches qui est automatiquement mise en avant. 

### Cas projet fournisseur

Rien de particulier à ajouter pour ce chapitre, il s'agit de la configuration par défaut pour le wizard de création.

### Cas projet client (SpringBoot) 

Pour une demande de projet de type "**appel de services externes**" (création d'une librairie Java pour appeler un fournisseur services externes à partir d'un fichier Swagger), sélectionner la valeur "*Appel de services externes de type Rest*" au niveau de la rubrique "*Type*" sur le premier panneau du wizard de création. 

<div align="center">
  <img src="images/pcm-new-project-5.png" alt="Nouveau projet pacman" width="500">
</div>

❗ La sélection de cette valeur entraine la désactivation automatique de la rubrique concernant le choix des bases de données ainsi que des deux onglets "**Base de données**" et "**Autre**". En effet ce type de projet va juste créer l'ensemble des objets et des services qui permettent d'interroger le fournisseur, son rôle n'est en aucun cas de communiquer avec une quelconque base de données.  


### Cas projet client (React)

Pour une demande de projet de type "**appel de services externes**" (création d'une librairie React pour appeler un fournisseur services externes à partir d'une modélisation), sélectionner la valeur "*Appel de services externes de type Rest*" au niveau de la rubrique "*Type*" sur le premier panneau du wizard de création. 

Puis sélectionner la valeur "*React*" au niveau de la rubrique "*Framework*" sur le premier panneau du wizard de création. 

<div align="center">
  <img src="images/pcm-new-project-5.png" alt="Nouveau projet pacman" width="500">
</div>

❗ La sélection de cette valeur entraine la désactivation automatique de la rubrique concernant le choix des bases de données ainsi que des deux onglets "**Base de données**", "**Autre**" et de plus, la boîte de sélection de la version Java est aussi désactivée puisqu'il ne s'agit pas ici d'un projet Java. Comme vu précédemment, ce type de projet va juste créer l'ensemble des objets et des services qui permettent d'interroger le fournisseur, son rôle n'est en aucun cas de communiquer avec une quelconque base de données.  

<div align="center">
  <img src="images/pcm-new-project-7.png" alt="Nouveau projet pacman" width="500">
</div>

❗ Il faut bien distinguer ici la différence entre la création d'un client React et celle d'un client SpringBoot (en dehors de la question du langage). Le client SpringBoot est pour l'instant créé afin d'appeler une librairie d'un fournisseur externe, on part donc un fichier Swagger pour obtenir la modalisation. Le client React quant à lui est utilisé pour appeler une librairie interne (au sens ou le backend a été précédemment créé avec **Pacman**). 

En effet, pour des raisons internes purement techniques liées à l'outil de modélisation, il n'est pas possible de s'appuyer uniquement sur un fichier Swagger. Pour garantir une génération cohérente, stable et capable de détecter précisément les évolutions entre deux versions de la librairie fournisseur, Pacman doit s'appuyer directement sur le fichier de modélisation. C'est ce modèle qui constitue la source de vérité et qui permet d'identifier correctement les deltas structuraux (nouvelles entités, changements de types, suppressions, renommages, etc.) indispensables à une génération fiable du client.

## 📝 Fichiers Générés

❗ Lors de la création du projet, il est parfois possible (à la fin de processus de création) que l'utilisateur soit confronté au message suivant : 

<div align="center">
  <img src="images/pcm-new-project-8.png" alt="Nouveau projet pacman" width="500">
</div>

Cliquer simplement sur le bouton "*Yes*" afin de valider le rafraîchissement du fichier contenant l'ensemble des représentations pour la modélisation. Ce cas peut éventuellement arriver si l'ordre de création des fichiers de modélisation est inversé (dépend des api Sirius). 

Par la suite dans ce document le projet d'exemple sera appelé simplement "demo" (qu'il s'agisse d'un projet de type **fournisseur** de services ou consommateur (**client**) de services). 

❗ Dans tous les fichiers et classes générées, il est possible de trouver des balises de type "*user code*". Ces balises ressemblent à ceci : 
```java
// Start of user code 56bcd4f8dd30c88089557e348b4165dc

// End of user code
```
Ces balises ont été positionnées à des endroits considérés comme stratégiques par le développeur du générateur, elles permettent par la suite de positionner du code personnalisé par le développeur de l'application cible sans que celui-ci soit par la suite, écrasé lors des prochaines demandes de génération. 

❗ Toutes les classes de haut niveau sont générées avec le nom de l'application en préfixe, cela permet de mieux les distinguer des autres classes issues de la modélisation utilisateur. Par ailleurs, toutes les options ne sont pas paramétrables au niveau du formulaire de création du projet, de nombreuses classes sont donc créées par défaut (stockage S3, gestion de la sécurité, etc...), libre au développeur de les supprimer s'il ne désire pas les utiliser. Ces classes ne sont, par la suite, pas régénérées lors des différentes générations des couches de persistance, service, etc.... 

### 📁 Cas projet fournisseur (SpringBoot)

Il est créé avec les options suivantes : 

- Base de données H2 uniquement.
- "*TBL_*" comme préfixe pour l'ensemble des tables dans les scripts SQL.
- "*SCH*" comme schéma pour la datasource.
- "*REQ_*" comme préfixe pour l'ensemble des règles de gestion.
- "*Xtopsup*, *Xdmaj* et *Xuuid*" sélectionnés en tant que champs automatiques.

Comme vu précédemment, la structure créée est donc la suivante : 

<img src="images/pcm-new-project-arbo-1.png" alt="Nouveau projet pacman" style="display: inline-block; margin-right: 30px; vertical-align: top; width: 120px;">
<img src="images/pcm-new-project-arbo-2.png" alt="Nouveau projet pacman" style="display: inline-block; margin-right: 30px; vertical-align: top; width: 200px;">
<img src="images/pcm-new-project-arbo-3.png" alt="Nouveau projet pacman" style="display: inline-block; margin-right: 30px; vertical-align: top; width: 205px;">
<img src="images/pcm-new-project-arbo-4.png" alt="Nouveau projet pacman" style="display: inline-block; vertical-align: top; width: 215px;">


**Pacman** utilise Spring Boot comme framework applicatif, mais fait le choix de ne pas faire hériter les projets générés de "*spring-boot-starter-parent*". Ce choix permet de conserver la maîtrise de la configuration Maven au niveau du projet généré, plutôt que de déléguer cette responsabilité au POM parent du framework. La gestion des versions des dépendances, la configuration des plugins et les conventions de construction restent ainsi uniquement définies par Pacman. 

Spring Boot demeure bien entendu au cœur de la pile technique générée ; c'est uniquement son POM parent qui n'est pas retenu comme socle de configuration Maven. Cette distinction permet à **Pacman** de maîtriser plus finement la manière dont Spring Boot est intégré au projet, sans subir automatiquement l'ensemble des choix Maven associés à son parent.

Cette approche demande davantage de configuration dans le générateur, mais ce travail est réalisé une seule fois et pris en charge automatiquement lors de la génération. Il n'entraîne donc aucune charge supplémentaire pour le développeur qui utilise le projet généré.

En contrepartie, le POM est plus explicite et plus lisible : les dépendances réellement utilisées, leurs versions et les configurations appliquées sont directement visibles, sans devoir rechercher les valeurs héritées d'un POM parent. Le projet conserve ainsi une configuration Maven maîtrisée et facilement identifiable.

### Gestion des versions et indépendance vis-à-vis du parent Spring Boot

Pacman fait volontairement le choix de **ne pas faire hériter le POM généré de `spring-boot-starter-parent`**. Même si cet héritage permet de déléguer à Spring Boot la gestion des versions et une partie de la configuration Maven, il introduirait une dépendance structurelle entre le projet généré et le parent d'un framework particulier. Pacman conserve ainsi la maîtrise de son propre POM : les versions des dépendances, les configurations des plugins et les règles de construction sont déclarées explicitement. Cette approche garantit une meilleure indépendance vis-à-vis de Spring Boot, évite de subir implicitement les choix de configuration de son parent et permet au générateur de faire évoluer ses conventions de construction sans être contraint par celles d'un framework. **Ce choix est volontaire : Pacman privilégie la maîtrise et la reproductibilité de la configuration générée plutôt que la délégation automatique à un parent externe.**

➤ Le projet "***demo***" comme précité n'a que pour seul et unique but de servir de projet parent pour l'ensemble des autres projets Maven. Il a donc uniquement un fichier *pom.xml* auquel se réfèrent tous les autres *pom.xml* des projets fils. Il s'agit ici d'une structure tout à fait classique pour un projet multi-modules Maven. Le fichier "pom.xml" ne demande pas d'explications particulières, il se contente juste de gérer les versions des différentes dépendances qui sont utilisées dans les autres modules. Il servira par ailleurs pour le packaging et le déploiement de l'application.

➤ Le projet "***demo-domain***" qui porte l'ensemble de la couche métier contient par défaut toutes les classes de haut niveau pour son bon fonctionnement. 

Il s'agit : 

  - Des classes d'exception métier au niveau du package *[package racine].domain.exceptions* Si besoin, placer ici toutes les nouvelles exceptions fonctionnelles dont la couche métier a besoin dans le cadre de l'application.
  - Des classes pour le fonctionnement des futures règles de gestion au niveau du package *[package racine].domain.services.requirements*
  - D'une classe pour la gestion des retours lors la modélisation de traitements asynchrones (services batchs). 
  - Des différentes annotations dont à besoin la couche métier pour pouvoir converser avec l'infrastructure. En effet, ne pas oublier que la couche métier doit être totalement indépendante de toute technique. Il est donc impossible d'utiliser directement des annotations de type Spring au niveau de ce projet sous peine de créer une dépendance avec l'infrastructure. Il est donc nécessaire de créer des annotations spécifiques à l'application générée, ces annotations sont par la suite prises en compte par le framework Spring au niveau de la couche d'infrastructure.
  
    Ces annotations sont les suivantes : 

    - ***AdapterService*** : identifie auprès de Spring les classes qui vont servir d'adaptateur (implémentation) pour les différents services.
    - ***DomainService***:  identifie auprès de Spring les classes qui font partie du domaine (couche métier).
    - ***Requirement*** :  identifie les règles de gestion pour les générateurs **Pacman**.
    - ***StubService*** :  identifie auprès de Spring les classes qui servent de bouchon pour les tests unitaires.
    - ***Transactionnal*** : identifie auprès de Spring les méthodes (ou classes) qui doivent être jouées en mode transactionnel pour la couche de persistance.

Au niveau du fichier "*pom.xml*" il est encore une fois à rappeler que la couche métier ne doit contenir aucune dépendance avec toute couche technique, ce qui s'applique aux classes générées s'applique par conséquent aussi au dépendances présentes au niveau de ce fichier. Avec le plugin "*maven enforcer*", il est possible de définir les dépendances authorisées et celles qui seront exclues afin d'éviter qu'un développeur ajoute (et utilise) une dépendance qui a une adhérance à une quelconque couche technique.  Certes cette solution n'exclue pas que le développeur paramètre différemment le plugin (puisqu'il a lui aussi accès en modification au fichier maven), mais elle protège toutefois des erreurs d'inadvertance.
    
Ce plugin est paramétré par défaut avec le code suivant : 
    
```xml
<configuration>
   <rules>
      <bannedDependencies>
          <excludes>
             <exclude>*</exclude>                              
          </excludes>
          <includes>
             <!-- Placer ici les librairies authorisées. -->
             <!-- Pour l'instant uniquement librairies de test. -->
             <include>*:*:*:*:test</include>
             <include>org.junit.jupiter:junit-jupiter</include>
             <include>org.assertj:assertj-core</include>
             <include>org.slf4j:slf4j-api</include>
          </includes>
      </bannedDependencies>
  </rules>
</configuration>
```
  
On va donc inclure toutes les librairies de test et de log pour l'instant (attention sl4j est une surcouche donc elle ne présuppose pas de l'implémentation technique qui est derrière), tous le reste est exclu. Pour les librairies de test, pareillement, le fait d'utiliser JUnit ne permet pas de connaitre quel est le framework utilisé par la suite pour le développement de l'application.  On retrouve donc uniquement les dépendances suivantes : 
  
```xml
<dependency>
   <groupId>org.slf4j</groupId>
   <artifactId>slf4j-api</artifactId>
</dependency>
<dependency>
   <groupId>org.junit.jupiter</groupId>
   <artifactId>junit-jupiter</artifactId>
</dependency>
<dependency>
   <groupId>org.assertj</groupId>
   <artifactId>assertj-core</artifactId>
</dependency>
```
  
➤ Le projet "***demo-model***" qui contient la couche de modélisation avec principalement trois fichiers : 

- ***[nom du projet].entity*** : le fichier de modélisation pour la couche de persitance.
- ***[nom du projet].soa*** : le fichier de modélisation pour l'ensemble des services.
- ***[nom du projet].requirement*** : le fichier de modélisation pour les règles de gestion.
  
Au niveau du répertoire ***/pacman-properties*** deux fichiers de paramètrage sont présents, il s'agit de la liste des options de configuration pour les générateurs **Pacman**. Le premier fichier ***nommage.properties*** permet de gérer la norme de nommage pour l'ensemble des classes qui vont être générées. Par défaut il s'agit d'un nommage de type "SUN". Il est possible de modifier cette convention de nommage en fonction des désidératas du développeur. Par exemple pour modifier le nom d'un paramètre entrant dans une méthode, il est possible de faire la modification suivante : 
  
```properties
  # Le nom d'un parametre IN classic
  parameterMethodClassicIn = [CamelCase.LowerFirst/]
```
```properties
  # Le nom d'un parametre IN classic
  parameterMethodClassicIn = in_[CamelCase.LowerFirst/]
```
Le fichier ***project.properties*** quant à lui, contient toutes les autres options structurantes pour les générateurs. Ce fichier a été initialisé en partie à l'aide du formulaire de création de projet. Il est par la suite toujours possible de modifier les propriétés. Une des propriétés plus particulièrement peut être utile si des problématiques de génération sont rencontrées et pour vérifier si ces problématiques sont liées directement aux générateur : 
  
```properties
  # Flag indiquant si la generation pour le projet fonctionne en mode debug (non par defaut)
  project.debug.enabled = false
```
Le fait de passer la propriété à la valeur "*true*" permet de ne pas lancer les opérations de post traitement que sont (entre autres) l'organisation automatique des imports et le formattage du code généré.
  
❗ Tout changement au niveau de ces fichiers est immédiatement pris en compte lors de la prochaine demande de génération.
  
Un fichier ***[nom de l'application]-validation.log*** vide est créé par défaut. Chaque demande de génération passe automatiquement par une pré-validation de la modélisation. Toutes les erreurs de modélisation rencontrées sont écrites dans ce fichier consultable à tout moment (si une erreur de modélisation est rencontrée, la génération est stoppée avec un message d'avertissement). 

➤ Le projet "***demo-server***" qui contient l'ensemble de l'infrastructure (dans le cas de **Pacman**, couche infrastructure divisée en "infrastructure" et "application"). Comme pour le domaine, un certain nombre de classes de haut niveau sont générées dès la création du projet. On peut d'entrée voir le distinguo entre la couche "infrastructure" et la couche "application" avec les deux packages ***[package racine].infra*** et ***[package racine].app*** Pour rappel, la couche d'infrastructure contiendra l'ensemble des classes liées à la couche de persistance alors que la couche applicative contiendra l'ensemble des classes pour les services REST.

• ***[package racine]*** : contient la classe principale de démarrage pour l'application ***[nom de l'application]Bootsrap.java***

•️ ***[package racine].app*** : package racine pour la couche applicative, contient (principalement) par défaut les classes de haut niveau pour le bon fonctionnement des services REST. Il s'agit des classes pour la gestion centralisée des exceptions et de la configuration de la sécurité. Par ailleurs, ce package contient une classe utilitaire pour la récupération du contexte de l'application, cette classe n'est à utiliser que dans le cadre de la modélisation de traitements asynchrones (batchs) appelés par un (ou plusieurs) service(s) REST. De même une classe spécifique pour le stockage de l'état d'avancement des différents traitements asynchrones est aussi créée par défaut.

• ***[package racine].app.exceptions*** : contient les exceptions de la couche applicative. Si besoin d'exceptions supplémentaires, les positionner à ce niveau.

• ***[package racine].app.document.storage*** : contient l'ensemble des classes de haut niveau permettant la gestion des services de stockage pour des documents (contenu binaire, etc...) sous la norme S3.

• ***[package racine].app.adapters.controllers*** : package racine pour l'ensemble des service REST, contient par défaut le service pour l'api de santé de l'application.

• ***[package racine].infra*** : package racine pour la couche de persistance, contient par défaut les classes de haut niveau pour la gestion du transactionnel au niveau de la couche de persistance.

• ***/src/main/resources*** : contient le fichier de configuration SpringBoot pour l'application.

• ***/src/test/resources*** : contient le fichier de configuration SpringBoot pour les tests unitaires de l'application.

• ***[package racine] (niveau tests)*** : contient des classes utilitaires de haut niveau pour la gestion des tests unitaires JUnit.

Par défaut, relativement peu de code au niveau du fichier Maven (*pom.xml*), juste retenir que le projet à une dépendance vers la couche domaine (***[nom de l'application]-domain***) et que la classe de démarrage de l'application est enregistrée pour le futur packaging et déploiement de l'application :
  
```xml
<plugin>
   <groupId>org.springframework.boot</groupId>
   <artifactId>spring-boot-maven-plugin</artifactId>
   <executions>
      <execution>
        <goals>
           <goal>repackage</goal>
        </goals>
      </execution>
    </executions>
    <configuration>
        <mainClass>fr.demo.DemoBootstrap</mainClass>
    </configuration>
 </plugin>
```
### 📁 Cas projet client (SpringBoot)

La structure créée est la suivante : 

<img src="images/pcm-new-project-arbo-1.png" alt="Nouveau projet pacman" style="display: inline-block; margin-right: 30px; vertical-align: top; width: 120px;">
<img src="images/pcm-new-project-arbo-2.png" alt="Nouveau projet pacman" style="display: inline-block; margin-right: 30px; vertical-align: top; width: 200px;">
<img src="images/pcm-new-project-arbo-3-b.png" alt="Nouveau projet pacman" style="display: inline-block; margin-right: 30px; vertical-align: top; width: 205px;">
<img src="images/pcm-new-project-arbo-4.png" alt="Nouveau projet pacman" style="display: inline-block; vertical-align: top; width: 215px;">

➤ Le projet "***demo***" (comme dans le cas d'un projet de type fournisseur) n'a que pour seul et unique but de servir de projet parent pour l'ensemble des autres projets Maven. Il a donc uniquement un fichier *pom.xml* auquel se réfèrent tous les autres *pom.xml* des projets fils.

➤ Le projet "***demo-domain***" qui porte l'ensemble des objets de transfert (DTO) métier ne contient aucune classe par défaut puisque l'ensemble des objets métier sont créés uniquement via les générateurs à partir du fichier de modélisation SOA. 

➤ Le projet "***demo-model***" qui contient la couche de modélisation avec cette fois, uniquement un fichier  ***[nom du projet].soa***, en l'occurence le fichier de modélisation pour l'ensemble des services.
  
Au niveau du répertoire ***/pacman-properties*** les deux fichiers de paramètrage sont toujours présents. 

➤ Le projet "***demo-server***" qui contient l'ensemble des classes de haut niveau qui sont nécessaires pour l'écriture, le fonctionnement et les tests des différents services client. Par défaut un seul package est généré : 

•️ ***[package racine].app*** : package racine pour la couche applicative, contient par défaut les classes de haut niveau pour le bon fonctionnement des appels REST. Il s'agit des classes pour la gestion centralisée des exceptions et de la configuration de la sécurité. Ces classes étant peu nombreuses il est ici possible de les lister : 

 - ***[Nom de l'application]WebClientConfigImpl*** : Classe de configuration pour le client. Elle permet  notamment de gérer l'écriture des logs lorsque la librairie est en phase de test. 
 
 - ***[Nom de l'application]WebClientHelper*** : Classe "principale" de la librairie, elle contient l'ensemble des couches techniques qui permettent d'écrire de manière "simple et lisible" les différents services d'appel qui seront modélisés au niveau du fichier "**.soa**".
 
 - ***[Nom de l'application]WebClientUtil*** : Classe utilitaire permettant de transformer simplement des tableaux associatifs (Maps) de type "*String, Object*" en tables de type "*String, String*"

• ***/src/main/resources*** : contient le fichier de configuration SpringBoot pour l'application.

Par défaut, relativement peu de code au niveau du fichier Maven (*pom.xml*), juste retenir que le projet à une dépendance vers la couche domaine (***[nom de l'application]-domain***).

❗ Il est à noter que la notion de "circuit-breaker" n'est pas prise en compte au niveau du projet de type "**client**". En effet, l'objectif de ce type de projet étant de simplement fournir une librairie qui va premettre d'interroger un fournisseur et non pas d'en préciser les modalités d'appel. C'est donc au niveau du projet qui va encapsuler cette librairie d'implémenter ou non cette notion.

### 📁 Cas projet client (React)

La structure créée est la suivante : 

<img src="images/pcm-react-new-project-arbo-1.png" alt="Nouveau projet pacman" style="display: inline-block; margin-right: 30px; vertical-align: top; width: 170px;">
<img src="images/pcm-react-new-project-arbo-2.png" alt="Nouveau projet pacman" style="display: inline-block; margin-right: 30px; vertical-align: top; width: 180px;">
<img src="images/pcm-react-new-project-arbo-3.png" alt="Nouveau projet pacman" style="display: inline-block; margin-right: 30px; vertical-align: top; width: 150px;">

➤ Le projet "***demo***" (comme dans le cas d'un projet de type fournisseur) n'a que pour seul et unique but de servir de projet parent pour l'ensemble des autres projets Maven. Il a donc uniquement un fichier *pom.xml* auquel se réfèrent tous les autres *pom.xml* des projets fils.

➤ Le projet "***demo-model***" qui contient la couche de modélisation. Par défaut, le projet ne contient (au niveau des fichiers de modélisation) que le fichier de stockage des représentations ***representation.aird***, puisque le projet est destiné à récupérer la modélisation à partir d'un projet fournisseur.
  
Au niveau du répertoire ***/pacman-properties*** les deux fichiers de paramètrage sont toujours présents.  

❗ Il est très important ici de noter que l'ensemble des projets générés sont des projets de type Maven. Cela est du à la structure même des générateurs **Pacman** qui à la base, sont des générateurs pour des projets de type Java. Cependant, à l'inverse des précédents projets vu précédemment, il est à préciser que les projets ici créés ne sont pas des projets avec la nature Java. 

De même, si les fichiers de propriétés sont créés à la base pour des projets Java, il est encore une fois à préciser que seules, ici, quelques propriétés sont utilisées pour la génération des projets. Il ne faut donc pas s'étonner de la présence de certaines propriétés liées exclusivement à Java. Ces fichiers doivent obligatoirement être conservés pour le bon fonctionnement des générateurs.

➤ Le projet "***demo-server***" dans lequel par défaut, un seul répertoire est créé, il s'agit du répertoire avec le nom du projet (équivalent du "*/src/main/java*"). Ce répertoire sert de base (racine) pour l'ensemble de la génération, il va contenir l'ensemble des fichiers de configuration générés à la création du projet ainsi que l'ensemble des sources pour les objets métier et les différents services.

## 📝 Fichiers de configuration
---

❗ En environnement de production, il est recommandé de ne pas stocker directement les informations sensibles (comme les clés d'accès, mots de passe ou tokens) dans le fichier application.properties. Il est préférable d'utiliser des variables d'environnement ou un mécanisme de configuration externe afin de sécuriser ces données et de faciliter leur gestion selon les environnements (dev, test, production). Spring Boot permet d'injecter facilement ces valeurs via la syntaxe ${...}. 

Par exemple :

```properties
s3.access-key=${S3\_ACCESS\_KEY}
s2.secret-key=${S3\_SECRET\_KEY}
```

### 📁 Cas projet fournisseur

#### application.properties

Le fichier permet de configurer le framework SpringBoot. Il contient un ensemble de propriété par défaut, il est possible d'en rajouter et évidemment de les modifier à loisir. Il a été divisé en plusieurs sections qui sont respectivement : 

- Le paramétrage de l'api de santé.
- Le paramétrage pour la description open api des services REST (Swagger-ui).
- Le paramétrage de la sécurité pour la liste des URIs à ne pas sécuriser.
- Le paramétrage du serveur HTTP.
- Le paramétrage de la couche de log.
- La paramétrage pour le coffre-fort.
- Le paramétrage des profils Spring.
- Le paramétrage du cache pour Spring.
- La paramétrage d'un serveur de stockage S3.
- Le paramétrage du framework pour le circuit-breaker.
- Le paramétrage de la couche SSO (si librairie du ministère activée).
- Le paramétrage de la (ou des) datasource(s).

Il n'est pas pour objectif dans le cadre de ce document, de développer chaque paramètre dont certains sont par ailleurs suffisamment explicites mais plutôt de préciser certaines options qui ont été prises pour le paramétrage par défaut qui a été généré.

❗ Les valeurs de propriétés de type "*"[...]*" constituent des paramètres à renseigner par le développeur pour adapter et finaliser la configuration de l'application.

#### Api de santé

❗ Bien noter que par défaut, l'api de santé ne permet d'exposer que le "***/health***" et le "***/info***", par ailleurs on décide d'exclure explicitement mappings et headdump à l'aide des paramètres suivants (bien faire attention à l'exposition de ces points de terminaison): 

```properties
# Activation des points de terminaison pour l'api de sante, par defaut, seuls '/health' et '/info' sont actifs.
management.endpoints.web.exposure.include=health,info
# Securite si demande d'activation de l'ensemble des points de terminaison.
management.endpoints.web.exposure.exclude=mappings,heapdump
``` 
Par défaut, l'api de santé a été paramétrée pour être consultable sur l'URL suivante : ***http://localhost:8080/actuator/health/***

Cette URL donne uniquement le résultat suivant qui est le mode "par défaut" de l'actuator de SpringBoot : 

```json
{"status":"UP"}
``` 
Pour une application générée par **Pacman**, il a été rajouté un point de terminaison personnalisé pour l 'application (si désiré par les développeurs), il permet de surcharger le "***/health***" existant et d'ajouter toutes les informations supplémentaires. Ce point de terminaison est activable en jouant sur les valeurs des propriétés suivantes : 

```properties
management.endpoint.health.show-details=always
management.health.demo_health.enabled=true
``` 
Après redémarrage du serveur, l'affichage devient alors (sur la même URL) : 

```json
{"status":"UNKNOWN","components":{"demoHealthImpl":{"status":"UNKNOWN","details":{"version":"0.0.0","latency":"0ms"}}}}
``` 
Cette affichage est rendu par la classe spécifique de l'application ***[nom de l'application]HealthImpl*** située au niveau du package ***[package racine].app.adapters.controllers***. Modifier cette classe pour ajouter les données nécessaires.

Pareillement, pour ajouter des informations au niveau de l'URL "***/info***" compléter cette fois le fichier de configuration au niveau de la rubrique (rubrique Configuration du point de terminaison /info et si besoin, se reporter à la documentation générale de l'actuator pour plus de précisions) : 

```properties
# Configuration du point de terminaison /info, definir ici les informations necessaires.
management.info.env.enabled=true
app.cusomInfo=Une information de type custom...
info.app.cusomInfo=${app.cusomInfo}
info.app.java-version=${java.version}
info.app.java-vendor=${java.vendor}
info.app.excluded-actuator-enpoints=${management.endpoints.web.exposure.exclude}
``` 
 ❗ Il est à noter que tous les caractères accentués ont été supprimés des lignes de commentaires, ceci est volontaire car malgré toutes les demandes de forçage en UTF-8, il est toujours possible selon le paramétrage des plateformes que le fichier reste codé en ISO-8859-1. Comme il n'a pas été (pour l'instant) jugé utile de passer le fichier en *yaml* (car moins lisible), cette solution est celle qui a semblé être la moins coûteuse. Libre au développeurs de l'application cible de convertir le fichier ***.properties*** en fichier ***.yaml*** si désiré.

#### Open Api

OpenAPI est une spécification standardisée pour décrire, documenter et consommer des API RESTful. Elle permet de définir de manière structurée les endpoints, les méthodes HTTP, les paramètres d'entrée, les réponses, et les modèles de données associés. OpenAPI facilite l'interopérabilité entre services, la génération automatique de documentation interactive, ainsi que le développement et les tests d'API en offrant un format lisible par machine (généralement en JSON ou YAML).

Il est ici possible (entre autres), de définir l'URI pour l'interface de visualisation et d'interrogation de l'API développée. Le fichier JSON généré sera par défaut sous "***/api-docs***".

❗ Par défaut, le port utilisé pour la fourniture de services Rest est le port 8081.
 
```properties
# Documentation JSON ex: http://localhost:8081/v1/api-docs
springdoc.api-docs.path=/api-docs
# Documentation Swagger (ihm) ex: http://localhost:8081/swagger-ui.html
springdoc.swagger-ui.path=/swagger-ui
# Definition de l'ordre d'affichage des operations (endpoints) <alpha|method>
springdoc.swagger-ui.operations-sorter=method
# Definition de l'ordre d'affichage des tags <alpha|fonction de tri JS personnalisee>
springdoc.swagger-ui.tags-sorter=alpha
# A définir si utilisation de la sécurité oauth2/oidc
springdoc.swagger-ui.oauth.client-id=[identifiant application]
# A définir si utilisation de la sécurité oauth2/oidc
springdoc.swagger-ui.oauth.use-pkce=true
```
#### URIs

❗ Il est particulièrement important en fonction des diverses modifications apportées au niveau des différentes rubriques, de modifier aussi la liste des URIs qui ne sont pas à sécuriser. Par défaut la sécurité au niveau de l'accès des services REST est automatiquement enclenchée (il n'y a pas de possibilité de l'activer ou de la désactiver à l'aide d'un paramètre, elle est enclanchée dès que SpringBoot détecte qu'elle est chargée et disponible au niveau des dépendance Maven). Cette liste est récupérée par le gestionnaire de sécurité généré par **pacman** et permet de sortir ces URIs de la zone de sécurité. Dans le cas contraire on aura un *HTTP:401* sur les URIs suivantes : 

- ***http://localhost:8080/actuator/health***
- ***http://localhost:8080/actuator/info***
- ***http://localhost:8081/swagger-ui***
- ***http://localhost:8081/api-docs***

```properties
# Ne pas oublier de reporter les modifications issues des rubriques precedentes 
security.whitelist.paths=/swagger-ui/**,/api-docs/**,/actuator/**
```

#### Serveur SSO

```properties
# ----------------------------------------------------------------------------------------------
# SERVEUR AUTHENTIFICATION (SSO)
# ----------------------------------------------------------------------------------------------
security.jwt.issuer-uri=[url pour les serveur d'authentification (avec realm pour l'application)]
```

Par exemple : 

```properties
security.jwt.issuer-uri=http://localhost:8085/realms/pacman-demo-realm
```

Si l'application utilise un serveur SSO pour l'authentification des utilisateurs, la propriété "*security.jwt.issuer-uri*" permet de configurer l'URL de l'émetteur (issuer) des jetons JWT utilisés pour sécuriser l'application. Elle indique à Spring Security où récupérer automatiquement les informations de configuration du fournisseur d'identité (notamment les clés publiques et les endpoints OAuth2/OpenID Connect), généralement exposées via un endpoint standard. 

Dans ce cas précis, il s'agit d'un serveur Keycloak exécuté en local, avec le realm "*pacman-demo-realm*". Cela permet à l'application de valider les jetons JWT entrants sans avoir à gérer manuellement les clés de signature.

#### Serveur HTTP

```properties
# Un exemple de cle symetrique (pour le developpement uniquement).
security.jwt.secret=HhO7b9aZ0e6eXEkQcL4BFxkGXGcWyN7F
``` 
❗ Cette propriété n'est présente que si la librairie SSO du ministère sur la gestion de la sécurité n'est pas utilisée (confère la case à cocher sur la rubrique "*Utilisation librairie SSO ministère*" au niveau des écrans de création d'un projet).

Outre la définition du port et du contexte, une clé symétrique est automatiquement mise à disposition pour la classe de gestion de la sécurité des services REST lors du développement (à supprimer en production). 

Elle est utilisée dans le cadre de la modélisation et de la génération automatique d'une sécurité de type *Http* ou *ApiKey*. Grâce à la mise à disposition de cette clé, il n'y a rien à faire (hormis le paramétrage du jeton JWT attendu) pour la mise en place de ce type de sécurité.

#### Logging

❗ L'application utilise Log4j2 comme système de journalisation et n'utilise donc pas Logback. Par défaut, Spring Boot s'appuie sur Logback via "*spring-boot-starter-logging*". Dans le cadre de la génération de l'application, ce mécanisme est volontairement remplacé par Log4j2, afin de disposer d'une configuration permettant notamment de gérer séparément les journaux applicatifs et les journaux d'audit.

La configuration repose exclusivement sur des fichiers au format "*.properties*" :

- **application.properties** contient les paramètres de journalisation exposés par Spring Boot, notamment les niveaux de log.

- **log4j2.properties** contient la configuration technique de Log4j2 : appenders, fichiers de sortie, formats, rotation et routage des messages.

Par défaut, la configuration pour les fichiers de log dans le fichier "*application.properties*" est donc la suivante :

```properties
# Niveau global
logging.level.root=INFO
# Logs Spring Web
logging.level.org.springframework.web=DEBUG
# Logs de l'application
logging.level.com.example=DEBUG
# Routage vers configuration Log4j2
logging.config=classpath:log4j2.properties
```

Si lors de la création du projet les rubriques concernant les audits pour l'ensemble des appels de service et les authentifications ont été cochées, quatre lignes supplémentaires sont alors présentes : 


```properties
# Logs d'audit des apis rest
logging.level.API_AUDIT=INFO
# Logs d'audit des apis rest actif (oui/non)
logging.api.audit.enabled=true
# Logs d'audit des authentifications
logging.level.AUTH_AUDIT=INFO
# Logs d'audit des authentifications actif (oui/non)
logging.auth.audit.enabled=true
```

On peut ici constater la présence de deux interrupteurs ("*logging.api.audit.enabled*" et "*logging.auth.audit.enabled*") qui permettent d'activer ou non la journalisation des données sur redémarrage du serveur.

Par ailleurs, les propriétés ci-dessous permettent d'activer des logs détaillés concernant la sécurité de l'application.

Elles sont désactivées par défaut afin de ne pas générer inutilement des logs en fonctionnement normal. Elles peuvent être activées ponctuellement par le développeur lors du développement ou pour diagnostiquer un problème lié à la sécurité ou à l'authentification.

Chaque propriété cible un niveau différent de la chaîne de sécurité et peut être activée indépendamment selon le niveau de détail recherché.

```properties
# Active les logs pour l'ensemble de Spring Security
logging.level.org.springframework.security=OFF
# Active les logs pour le filtrage des requêtes et la sélection des SecurityFilterChain
logging.level.org.springframework.security.web.FilterChainProxy=OFF
# Active les logs pour le processus d'authentification
logging.level.org.springframework.security.authentication=OFF
# Active les logs TRACE pour l'authentification HTTP Basic
logging.level.org.springframework.security.web.authentication.www.BasicAuthenticationFilter=OFF
# Active les logs TRACE pour le processus d'authentification, quel que soit le mécanisme utilisé
logging.level.org.springframework.security.authentication=OFF
```

Dans tous les cas, un second fichier est toujours crée afin de compléter la configuration des logs applicatifs puisque cette tâche a été déléguée à log4J2. Il s'agit du fichier "*log4j2.properties*", présent dans le même répertoire. Si toutes les options d'audit ont été cochées, ce fichier se présente alors sous la forme suivante :  

```properties
# ============================================================
# CONSOLE
# ============================================================
appender.console.type = Console
appender.console.name = Console
appender.console.layout.type = PatternLayout
appender.console.layout.pattern = %d{yyyy-MM-dd HH:mm:ss} - %logger{36} - %msg%n

# ============================================================
# FICHIER APPLICATIF
# ============================================================
appender.file.type = RollingFile
appender.file.name = TestFile
appender.file.fileName = logs/test.log
appender.file.filePattern = logs/test-%i.log.gz
appender.file.layout.type = PatternLayout
appender.file.layout.pattern = %d{yyyy-MM-dd HH:mm:ss} - %logger{36} - %msg%n
appender.file.policies.type = Policies
appender.file.policies.size.type = SizeBasedTriggeringPolicy
appender.file.policies.size.size = 10MB
appender.file.strategy.type = DefaultRolloverStrategy
appender.file.strategy.max = 10

# ============================================================
# ROOT LOGGER
# ============================================================
rootLogger.level = INFO
rootLogger.appenderRef.console.ref = Console
rootLogger.appenderRef.file.ref = TestFile

# ============================================================
# FICHIER AUDIT
# ============================================================
appender.audit.type = RollingFile
appender.audit.name = ApiAuditFile
appender.audit.fileName = logs/audit_api.log
appender.audit.filePattern = logs/audit_api-%i.log.gz
appender.audit.layout.type = PatternLayout
appender.audit.layout.pattern = %d{yyyy-MM-dd HH:mm:ss} - %msg%n
appender.audit.policies.type = Policies
appender.audit.policies.size.type = SizeBasedTriggeringPolicy
appender.audit.policies.size.size = 10MB
appender.audit.strategy.type = DefaultRolloverStrategy
appender.audit.strategy.max = 10

# ============================================================
# LOGGER AUDIT API REST
# ============================================================
logger.apiAudit.name = API_AUDIT
logger.apiAudit.level = INFO
logger.apiAudit.additivity = false
logger.apiAudit.appenderRef.audit.ref = ApiAuditFile

# ============================================================
# FICHIER AUDIT AUTHENTIFICATION
# ============================================================
appender.authAudit.type = RollingFile
appender.authAudit.name = AuditAuthFile
appender.authAudit.fileName = logs/audit_auth.log
appender.authAudit.filePattern = logs/audit_auth-%i.log.gz
appender.authAudit.layout.type = PatternLayout
appender.authAudit.layout.pattern = %d{yyyy-MM-dd HH:mm:ss} - %msg%n
appender.authAudit.policies.type = Policies
appender.authAudit.policies.size.type = SizeBasedTriggeringPolicy
appender.authAudit.policies.size.size = 10MB
appender.authAudit.strategy.type = DefaultRolloverStrategy
appender.authAudit.strategy.max = 10
    
# ============================================================
# LOGGER AUDIT AUTHENTIFICATION
# ============================================================
logger.authAudit.name = AUTH_AUDIT
logger.authAudit.level = INFO
logger.authAudit.additivity = false
logger.authAudit.appenderRef.authAudit.ref = AuditAuthFile
```

❗ La journalisation des appels aux API REST est centralisée au sein de filtres HTTP, appliqués à l'ensemble des requêtes entrantes. Cette approche permet d'éviter d'ajouter du code de journalisation dans chaque contrôleur ou service et garantit une traçabilité homogène de l'ensemble des API. Les filtres récupèrent automatiquement les informations nécessaires à l'audit, par exemple : l'URI appelée, la méthode HTTP, l'identité de l'appelant, le code de réponse, le résultat de l'appel et sa durée d'exécution. 

Ainsi, les développeurs n'ont aucune action particulière à effectuer dans leurs contrôleurs pour bénéficier de cette journalisation. Ces filtres, respectivement "***[Nom de l'application]ApiServiceFilter***" et "***[Nom de l'application]ApiAuthFilter***" sont générés au niveau du package de base pour l'ensemble des contrôleurs rest.

A titre indicatif, voici un exemple d'audit pour le service de récupération des personnes (ici très simple car le service n'est pas soumis à authentification) : 

```properties
2026-08-13 20:23:32 - GET | /api/v1/personnes | anonymousUser | 200 | OK | 212 ms
2026-08-13 20:23:33 - GET | /api/v1/personnes | anonymousUser | 200 | OK | 9 ms
2026-08-13 20:23:33 - GET | /api/v1/personnes | anonymousUser | 200 | OK | 15 ms
2026-08-13 20:23:34 - GET | /api/v1/personnes | anonymousUser | 200 | OK | 12 ms
2026-08-13 20:23:35 - GET | /api/v1/personnes | anonymousUser | 200 | OK | 12 ms
2026-08-13 20:23:49 - GET | /api/v1/personnes | anonymousUser | 200 | OK | 12 ms
2026-08-13 20:23:49 - GET | /api/v1/personnes | anonymousUser | 200 | OK | 13 ms
2026-08-13 20:23:49 - GET | /api/v1/personnes | anonymousUser | 200 | OK | 11 ms
2026-08-13 20:23:49 - GET | /api/v1/personnes | anonymousUser | 200 | OK | 13 ms
2026-08-13 20:23:49 - GET | /api/v1/personnes | anonymousUser | 200 | OK | 12 ms
2026-08-13 20:23:50 - GET | /api/v1/personnes | anonymousUser | 200 | OK | 11 ms
2026-08-13 20:23:50 - GET | /api/v1/personnes | anonymousUser | 200 | OK | 11 ms
2026-08-13 20:23:50 - GET | /api/v1/personnes | anonymousUser | 200 | OK | 11 ms
2026-08-13 20:23:50 - GET | /api/v1/personnes | anonymousUser | 200 | OK | 13 ms
2026-08-13 20:23:50 - GET | /api/v1/personnes | anonymousUser | 200 | OK | 12 ms
2026-08-13 20:23:50 - GET | /api/v1/personnes | anonymousUser | 200 | OK | 16 ms
2026-08-13 20:23:51 - GET | /api/v1/personnes | anonymousUser | 200 | OK | 12 ms
2026-08-13 20:23:51 - GET | /api/v1/personnes | anonymousUser | 200 | OK | 15 ms
2026-08-13 20:23:51 - GET | /api/v1/personnes | anonymousUser | 501 | NOK | 7 ms
2026-08-13 20:23:51 - GET | /api/v1/personnes | anonymousUser | 200 | OK | 12 ms
2026-08-13 20:23:51 - GET | /api/v1/personnes | anonymousUser | 200 | OK | 7 ms
2026-08-13 20:23:51 - GET | /api/v1/personnes | anonymousUser | 200 | OK | 11 ms
2026-08-13 20:23:52 - GET | /api/v1/personnes | anonymousUser | 200 | OK | 11 ms
```

#### Les profils

Par défaut c'est le profil de développement qui est activé pour Spring :  

```properties
spring.profiles.active=dev
```
L'utilisation de ce profil permet nottament dans le cadre des tests unitaires pour la couche de persistance, de désactiver l'initialisation des champs automatiques (champs supplémentaires communs à l'ensemble des tables de la base de données) afin d'effectuer cette initialisation avec des valeurs qui seront spécifiquement fournies par le développeur du projet.

#### Cache

Cette propriété agit sur l'implémentation du cache utilisé par Spring Boot lorsqu'on utilise l'annotation @Cacheable, @CachePut, @CacheEvict, etc. Par défaut, elle utilise un cache en mémoire très basique (ConcurrentHashMap). 

Dans la configuration actuelle, bon pour des tests ou des petits projets.

```properties
spring.cache.type=simple
``` 

#### Circuit-breaker

Grâce au framework Resilience4J, **Pacman** met à disposition un mécanisme de protection qui interrompt temporairement les appels vers un service externe lorsqu'un certain seuil d'échecs est atteint. Le paramétrage est donc mis à disposition dans le fichier "***application.properties***".

```properties
resilience4j.circuitbreaker.instances.externalServiceCircuitBreaker.registerHealthIndicator=true
resilience4j.circuitbreaker.instances.externalServiceCircuitBreaker.failureRateThreshold=50
resilience4j.circuitbreaker.instances.externalServiceCircuitBreaker.waitDurationInOpenState=10000ms
resilience4j.circuitbreaker.instances.externalServiceCircuitBreaker.permittedNumberOfCallsInHalfOpenState=3
resilience4j.circuitbreaker.instances.externalServiceCircuitBreaker.slidingWindowSize=10
``` 
#### Coffre-fort

Un coffre-fort est un système sécurisé permettant de stocker et de protéger des informations sensibles, telles que des mots de passe, des clés d'API, des certificats ou des secrets d'application. Contrairement à un simple fichier chiffré, un coffre-fort offre généralement des fonctionnalités avancées comme le contrôle d'accès, l'audit des accès, le versionnement des secrets et le chiffrement automatique des données au repos et en transit. Dans le cas de **Pacman** c'est la solution "*spring-cloud-vault*" qui a été choisie.

❗ Par défaut le coffre-fort est désactivé.

```properties
# Active Vault comme source de configuration (si disponible)
spring.config.import=optional:vault://
# Activation ou désactivation du coffre-fort.
spring.cloud.vault.enabled=false
# L'application échoue au démarrage si Vault est inaccessible.
spring.cloud.vault.fail-fast=false	
# URL de Vault (par défaut : http://localhost:8200).
spring.cloud.vault.uri=http://localhost:8200
# Méthode d'authentification <token|approle|userpass|etc...>
spring.cloud.vault.authentication=token
# Le token d'accès Vault (à ne pas utiliser en dur en production !)
spring.cloud.vault.token=s.yourVaultToken
# Backend utilisé (kv v2 par défaut)
spring.cloud.vault.kv.enabled=true
# Nom du backend utilisé dans Vault (par défaut souvent secret).
spring.cloud.vault.kv.backend=secret
# Nom utilisé pour accéder au chemin dans Vault (ex. secret/data/myapp).
spring.cloud.vault.kv.application-name=demo
```

#### Datasources

Par défaut la datasource pour la base H2 est toujours paramétrée pour les tests unitaires : 

```properties
# H2 DB
spring.datasource.url=jdbc:h2:file:C:/h2/test;DB_CLOSE_DELAY=-1;INIT=CREATE SCHEMA IF NOT EXISTS SCH;
spring.datasource.username=sa
spring.datasource.password=
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
``` 
Par ailleurs, on peut voir ici, la présence de la ligne "***INIT=CREATE SCHEMA IF NOT EXISTS SCH;***" Ceci est lié au fait qu'une demande de création de schéma a été effectuée lors de la création du projet "*demo*" (pour rappel le schéma "*SCH*"). En fait, même si la demande de création de schéma est effectuée au niveau des scripts SQL qui sont générés à partir de la modélisation, il reste des problématiques au niveau des tests unitaires et/ou lors de la demande de création hors script (voir par la suite). Cette ligne permet donc de s'assurer dans tous les cas que le schéma est bien créé avant la demande de création et d'interrogation des tables.

```properties
# En production placer a 'none'. valeurs possibles : <create | create-drop | update | validate | none>
spring.jpa.hibernate.ddl-auto=create-drop  
``` 
Pour le développement, il a été jugé bon (encore une fois par défaut, modifier de suite si nécessaire) de laisser la création de la base de données à la charge de SpringData (sans passer par les scripts SQL générés), en lisant l'ensemble des annotations au niveau des entités. A chaque démarrage la base est ainsi recréée et cela permet de vérifier rapidement si les relations entre les entités sont bien celles attendues (peut être utile tout au moins le temps de la modélisation). 

❗ Par contre bien faire attention à la valeur de cette donnée et bien se souvenir, si l'option est laissée à "*create-drop*" lors du développement que d'une part, la base est supprimée à chaque démarrage du serveur et que d'autre part le script sql de création n'est pas utilisé.

```properties
# Fortement conseille de placer a 'false' (LazyInitializationException).
spring.jpa.open-in-view=false
``` 
La propriété essentielle pour la couche de persistance ! **Pacman** est un ensemble de générateurs destinés à la création de services REST. La notion de "*LAZYLOADING*" devrait donc être totalement absente dans les applications qui sont générées (hormis cas particuliers par la suite). Par ailleurs, le chargement par défaut pour les relations est toujours effectué en "*EAGER*" (sauf demande expresse au niveau de la modélisation). Il est donc totalement inutile et (à notre sens) deconseillé de positionner ce paramètre avec la valeur "*true*", ce qui laisserait ouverte la session JPA jusqu'a la couche applicative. La session devrait à priori être toujours fermée dès la requête initiale a été effectuée.

```properties
# Active la poulation automatique de la base avec des données faker.
spring.populate.faker.enabled=false
``` 
Si activé, permet de lancer le peuplement automatique de la base de données avec des données issues de la librairie DataFaker. Utile dans le cas de projets de démonstration ou pour développer un fronted avec des services REST.

#### Services Push

Le mécanisme de Push permet aux services métier de transmettre des notifications aux applications clientes sans attendre une nouvelle requête HTTP. Il repose sur une connexion WebSocket utilisant le protocole STOMP et un broker de messagerie intégré à Spring Boot.

Il permet de diffuser des notifications à l'ensemble des clients abonnés à une destination commune. Par exemple, lorsqu'un service métier termine un traitement, il peut envoyer une notification à tous les clients intéressés par ce traitement. Le client reçoit alors la notification dès qu'elle est publiée, indépendamment de la réponse REST éventuellement retournée au client qui a déclenché le traitement.

```properties
# Point de connexion WebSocket.
push.websocket.endpoint=/ws
# Préfixe des messages entrants vers Spring.
push.stomp.application-prefix=/app
# Préfixes des destinations de diffusion.
push.stomp.broker-prefixes=/topic,/queue
# Préfixe des destinations individuelles.
push.stomp.user-prefix=/user
# Configuration du service de push.
push.stomp.notification-destination=/topic/notifications
```

Les propriétés ci-dessus définissent les points d'entrée et les règles de routage des messages STOMP. Ces propriétés définissent comment les clients se connectent au serveur, comment les messages sont acheminés et à quelles destinations les notifications peuvent être envoyées.

- "***push.websocket.endpoint***" : Cette propriété définit l'adresse à laquelle les clients établissent leur connexion WebSocket avec le serveur. Une fois cette connexion établie, le client peut échanger des messages STOMP avec l'application Spring Boot. Il s'agit du point d'entrée du mécanisme de Push. Il ne correspond pas à une destination de notification : il permet simplement d'établir la connexion.

- "***push.stomp.application-prefix***" : Ce préfixe permet de distinguer les messages envoyés par les clients à l'application Spring des messages destinés à être diffusés par le broker. Par exemple, un client qui envoie un message à "*/app/traitement*" adresse une requête STOMP à l'application. Spring peut alors la transmettre à un contrôleur ou à un traitement prévu pour recevoir ce type de message.

    Ce préfixe est utile lorsque l'application doit recevoir des messages STOMP. Il n'intervient pas dans l'envoi des notifications effectué par SimpMessagingTemplate (voir par la suite dans ce document).

- "***push.stomp.broker-prefixes***" : Ces préfixes définissent les différents destinations que le broker STOMP est chargé de gérer. Le broker assure la distribution des messages aux clients abonnés aux différentes destinations correspondantes. Les deux préfixes permettent de distinguer deux usages :
"*/topic*" : diffusion d'un message à l'ensemble des clients abonnés à une destination commune. "*/queue*" : destination utilisée pour des échanges de type file de messages, notamment dans le routage individuel des notifications.

    Par exemple, une notification publiée sur "*/topic/Operation1*" est distribuée aux clients abonnés à cette destination.

- "***push.stomp.user-prefix***" : Ce préfixe permet à Spring de gérer les destinations individuelles associées aux utilisateurs. Contrairement à une destination commune, une destination individuelle permet de transmettre une notification à un utilisateur particulier, sans la diffuser aux autres utilisateurs.

    Le client s'abonne à une destination logique telle que "*/user/queue/notifications*". Spring se charge alors de déterminer les sessions STOMP correspondant à l'utilisateur destinataire. Ce mécanisme nécessite donc qu'une identité utilisateur soit associée à la connexion STOMP. Il ne dépend pas obligatoirement de JWT ou de Keycloak, mais nécessite à minima un mécanisme d'identification adapté à l'application.

- "***push.stomp.notification-destination***" : Cette propriété définit la destination utilisée pour les notifications globales de l'application. Elle permet de diffuser une notification indépendamment du service métier qui l'a produite.

    Par exemple, une notification globale peut signaler une maintenance programmée, une information générale ou un événement concernant l'ensemble de l'application.Les clients souhaitant recevoir ces notifications doivent s'abonner à "*/topic/notifications*".

Synthèse du fonctionnement :

<div align="center">
  <img src="images/pcm-service-stomp.png" alt="Stomp" width="800">
</div>


#### Stockage S3

Le stockage S3 désigne un modèle de stockage d'objets accessible via une API standard largement utilisée dans les environnements cloud. Dans ce modèle, les données sont stockées sous forme d'objets dans des conteneurs appelés buckets. Chaque objet est composé du fichier lui-même, de métadonnées et d'un identifiant unique permettant son accès via une requête HTTP. Ce type de stockage est conçu pour être hautement scalable, durable et accessible à distance, ce qui le rend particulièrement adapté pour l'archivage de fichiers, la sauvegarde de données, l'hébergement de contenus statiques ou le stockage de données applicatives. 

De nombreux systèmes de stockage proposent aujourd'hui une compatibilité avec l'API S3, permettant aux applications d'interagir avec différents fournisseurs ou infrastructures en utilisant les mêmes mécanismes d'accès.

Un paragraphe supplémentaire est donc disponible dans le fichier de configuration avec les paramètres suivants (par défaut l'implémentation choisie par ***Pacman*** est la librairie **minio**) : 

```properties
# Activation pour l'utilisation d'un serveur S3.
s3.init.enabled=false
# URL du serveur de stockage (par défaut : localhost:9000).
s3.url=http://localhost:9000
# Identifiant de connexion.
s3.access-key=minioadmin
# Mot de passe pour la connexion.
s3.secret-key=minioadmin
# Conteneur logique (comme un dossier racine).
s3.bucket=documents
# Active le versionning pour les documents
s3.version.enabled=true
```
On peut voir ici que les paramètres sont très simples, il s'agit de l'url pour le serveur de stockage, du répertoire de stockage dédié à l'application (racine des répertoires pour les différents fichiers de l'application) et enfin, des paramètres de connexion pour accéder au serveur de stockage (quelle que soit la stratégie de sécurité utilisée pour l'accès au serveur).

❗ "*s3.version.enabled*" permet d'activer le versionning du bucket créé automatiquement par l'application. Lorsque cette option est activée, chaque modification d’un document génère une nouvelle version conservée dans le stockage, permettant ainsi de restaurer un état précédent. Ce paramètre doit impérativement être défini avant le premier démarrage de l'application. En effet, si "*s3.init.enabled=true*", le bucket est alors automatiquement créé au démarrage avec sa configuration initiale. Or, les propriétés liées au versionning ne peuvent plus être modifiées après la création du bucket. Modifier ultérieurement "*s3.version.enabled*" (par exemple passer de "*true*" à "*false*" ou inversement) nécessitera donc la suppression manuelle du bucket existant puis sa recréation afin que la nouvelle configuration soit correctement appliquée.

❗ Bien faire attention au premier paramètre qui active / désactive l'utilisation d'un serveur S3 au niveau de l'application. Si ce paramètre est actif (valeur '*true*') alors un serveur S3 doit être disponible et en écoute sur le bon port avant tout démarrage de l'application (y compris pour les phases de test). Dans le cas contraire, le démarrage de l'application va échouer. Ceci est lié au code de création du bucket qui va s'enclancher automatiquement au démarrage de l'application, au niveau de la fabrique qui permet l'utilisation du client S3 : 

```java
@Bean
@ConditionalOnProperty(name = "s3.init.enabled", havingValue = "true", matchIfMissing = false)
public CommandLineRunner initBucket(S3ClientFactory factory) {
   return args -> {
      MinioClient client = factory.getClient();
      boolean exists = client.bucketExists(BucketExistsArgs.builder().bucket(this.props.getBucket()).build());
      if (!exists) {
        client.makeBucket(MakeBucketArgs.builder().bucket(this.props.getBucket()).build());
      }
      ....
   };
}
```

#### Signature et horodatage

Ces propriétés de configuration permettent de paramétrer l'ensemble du fonctionnement du framework, depuis les échanges avec les fournisseurs externes jusqu'aux contrôles de sécurité réalisés lors des opérations. Elles définissent notamment l'algorithme de calcul des empreintes cryptographiques, les fournisseurs et leurs points d'accès pour les services d'horodatage et de signature électronique, ainsi que les identifiants nécessaires à leur authentification. 

Elles permettent également de régler les délais de connexion et de réponse, et d'activer ou de désactiver les différents niveaux de validation des signatures, la vérification de la révocation des certificats et la collecte des éléments de preuve nécessaires à leur conservation et à leur validation à long terme.

```properties
# Algorithme de calcul des empreintes cryptographiques.
sign.hash-algorithm=SHA-256
# Identifiant du fournisseur d'horodatage utilisé.
sign.timestamp-provider=
# Adresse du service d'horodatage.
sign.timestamp-url=
# Identifiant utilisé pour l'authentification auprès du fournisseur.
sign.timestamp-username=
# Mot de passe utilisé pour l'authentification auprès du fournisseur.
sign.timestamp-password=
# Identifiant du fournisseur de signature électronique utilisé.
sign.signature-provider=
# Adresse du service de signature électronique.
sign.signature-url=
# Identifiant utilisé pour l'authentification auprès du fournisseur.
sign.signature-username=
# Mot de passe utilisé pour l'authentification auprès du fournisseur.
sign.signature-password=
# Délai maximal d'établissement d'une connexion avec un fournisseur (en secondes).
sign.connection-timeout=10
# Délai maximal d'attente d'une réponse d'un fournisseur (en secondes).
sign.read-timeout=60
# Active la validation des signatures électroniques.
sign.validation-enabled=true
# Active la vérification des informations de révocation des certificats.
sign.validation-revocation-enabled=true
# Active la récupération des informations nécessaires à la validation à long terme.
sign.validation-extended-enabled=true
# Active la conservation des éléments de preuve des opérations de signature.
sign.evidence-enabled=true
# Source des informations cryptographiques (PKCS12 ou VAULT).
sign.signature-key-source=PKCS12
# Chemin du fichier contenant le certificat et la clé privée.
sign.signature-keystore-location=
# Type de magasin de clés utilisé.
sign.signature-keystore-type=PKCS12
# Mot de passe du magasin de clés.
sign.signature-keystore-password=
# Alias de la clé privée dans le magasin de clés.
sign.signature-key-alias=
# Mot de passe de la clé privée.
sign.signature-key-password=
# Mode de signature : LOCAL ou EXTERNAL
sign.signature-provider=LOCAL
```

Le framework est conçu pour fonctionner avec différents fournisseurs de services d'horodatage (TSA – Time Stamping Authority) compatibles avec la norme RFC 3161. Plusieurs prestataires proposent ce type de service, notamment DigiCert, GlobalSign, Sectigo, SwissSign ou Universign. Le choix du fournisseur dépend des besoins de l'application, du niveau de garantie attendu et des modalités contractuelles. Son intégration ne nécessite pas de modification du framework : il suffit de renseigner les propriétés de configuration correspondantes, notamment l'identifiant du fournisseur, l'URL du service et, le cas échéant, les informations d'authentification.

Pareillement, le framework peut être intégré avec différents fournisseurs de services de signature électronique, français ou internationaux. Parmi les solutions disponibles figurent notamment Universign, Youtrust (anciennement Yousign), Oodrive Sign, CertEurope, Namirial, DocuSign, Adobe Acrobat Sign et Signaturit. 

Ces prestataires proposent des services de signature électronique accessibles notamment au travers d'API permettant leur intégration dans des applications métier. Le choix du fournisseur dépend des besoins fonctionnels, du niveau de signature requis (simple, avancé ou qualifié), des exigences réglementaires et des modalités d'intégration technique. Le framework permet ainsi de s'adapter au fournisseur retenu sans remettre en cause l'organisation générale des traitements métier.

Algorithme cryptographique

- "***sign.hash-algorithm***" : définit l'algorithme cryptographique utilisé pour calculer l'empreinte du document avant son horodatage (par exemple SHA-256).

Fournisseur d'horodatage

- "***sign.timestamp-provider***" : identifie le fournisseur de service d'horodatage utilisé.
- "***sign.timestamp-url***" : définit l'adresse du service d'horodatage auquel le framework transmet ses demandes.
- "***sign.timestamp-username***" : définit l'identifiant utilisé pour s'authentifier auprès du fournisseur d'horodatage, si nécessaire.
- "***sign.timestamp-password***" : définit le mot de passe associé à cet identifiant.

Fournisseur de signature électronique

- "***sign.signature-provider***" : identifie le fournisseur de service de signature électronique utilisé.
- "***sign.signature-url***" : définit l'adresse du service de signature électronique auquel le framework transmet ses demandes.
- "***sign.signature-username***" : définit l'identifiant utilisé pour s'authentifier auprès du fournisseur de signature électronique, si nécessaire.
- "***sign.signature-password***" : définit le mot de passe associé à cet identifiant.
- "***sign.signature-provider***" : définit le mode utilisé pour le fournisseur de signature (local ou distant (fournisseur externe)).

Délais de communication

- "***sign.connection-timeout***" : définit le délai maximal, en secondes, accordé pour établir une connexion avec un fournisseur. Au-delà de ce délai, la tentative de connexion échoue.
- "***sign.read-timeout***" : définit le délai maximal, en secondes, pendant lequel le framework attend une réponse du fournisseur après l'établissement de la connexion.

Options de validation et de conservation des certificats

- "***sign.validation-enabled***" : active la validation des signatures électroniques, notamment la vérification de leur intégrité et de leur authenticité.
- "***sign.validation-revocation-enabled***" : active la vérification du statut de révocation des certificats utilisés, notamment au moyen des protocoles OCSP et des listes CRL.
- "***sign.validation-extended-enabled***" : active la récupération des informations complémentaires nécessaires à la validation à long terme, notamment les certificats et les informations de révocation.
- "***sign.evidence-enabled***" : active la conservation et la restitution des éléments de preuve collectés lors des opérations, afin de permettre leur exploitation ultérieure.

Gestion des clés et des certificats de signature.

- "***sign.signature-key-source*** : définit la source à utiliser pour récupérer les informations cryptographiques nécessaires à la signature. Les valeurs possibles sont : 
"*PKCS12*" (les informations cryptographiques sont chargées depuis un fichier contenant le certificat et la clé privée du signataire) ou "*VAULT*" (les informations cryptographiques sont récupérées depuis un coffre-fort externe Vault). La valeur par défaut est "*PKCS12*".

- "***sign.signature-keystore-location*** : définit l'emplacement du fichier contenant le magasin de clés lorsque la source PKCS12 est utilisée. Cette propriété peut désigner un chemin vers un fichier accessible par l'application. Le fichier doit contenir le certificat du signataire ainsi que sa clé privée. Cette propriété n'est pas utilisée lorsque la source cryptographique est VAULT.

- "***sign.signature-keystore-type*** : définit le format du magasin de clés utilisé pour charger les informations cryptographiques. La valeur par défaut est PKCS12, correspondant au format standard PKCS #12, qui permet de regrouper dans un même fichier un certificat, sa clé privée et éventuellement les certificats complémentaires de sa chaîne de certification.

- "***sign.signature-keystore-password*** : définit le mot de passe permettant d'ouvrir le magasin de clés PKCS12. Ce mot de passe protège l'accès au contenu du fichier et doit correspondre à celui utilisé lors de sa création.

- "***sign.signature-key-alias*** : définit l'alias permettant d'identifier l'entrée contenant la clé privée à utiliser dans le magasin de clés. Un magasin PKCS12 pouvant contenir plusieurs entrées, cet alias permet de sélectionner explicitement le certificat et la clé privée correspondant au signataire.

- "***sign.signature-key-password*** : définit le mot de passe permettant d'accéder à la clé privée associée à l'alias configuré. Selon le format du magasin de clés et sa configuration, ce mot de passe peut être identique à celui du magasin ("*signature-keystore-password*") ou être distinct.



#### Librairie SSO du ministère

❗ De manière générale, se reporter aux différentes documentations internes du ministère sur l'utilisation et le paramétrage détaillé du mécanisme d'authentification par le biais de la librairie développée par le ministère des armées. Il est par ailleurs à noter que dans le cadre des générateurs **Pacman**, les différentes propriétés sont présentées sous la forme de fichier "*.properties*", car le format étant considéré comme plus lisible qu'un format "*.xml*" ou "*.yaml*". Cependant, à l'origine, ces propriétés sont sous format "*.yaml*" au niveau de la librairie. Il ne faut donc pas s'étonner de trouver ces informations sous ce format ("*.yaml*") au niveau de la documentation originelle (accessible uniquement pour les intervenants internes au ministère des armées).

Si la couche de gestion du ministère a été activée pour la gestion de l'authentification utilisateur (Authentification sur SSO uniquement), le fichier de configuration est alors complété avec les (principales) propriétés suivantes par **Pacman** au niveau du fichier de configuration "*application.properties*" :    

Les propriétés ci-dessous définissent les URLs d'accès aux différents points d'entrée de l'application :

- "**server.auth.url.sso**" : URL du serveur d'authentification SSO (Keycloak), utilisée pour les échanges liés à l'authentification.
- "**server.auth.url.front**" : URL publique du frontend de l'application, accessible par les utilisateurs.
- "**server.auth.url.back**" : URL du backend de l'application, utilisée pour les appels serveur à serveur.

Les différentes valeurs doivent être remplacées par le développeur avec l'adresse et le port correspondant à l'environnement de déploiement (local, recette, production, etc.).

```properties
server.auth.url.sso = http://[server:port]
server.auth.url.front = http://[server:port]
server.auth.url.back = http://['server:port]
```

Nom du realm configuré sur le serveur SSO (Keycloak). Cette valeur doit correspondre exactement au nom du realm défini côté SSO et utilisé pour l'authentification de l'application.

```properties
server.auth.sso.realm = [Nom du realm défini sur SSO]
```
Ici sont regroupées plusieurs propriétés qui sont en fait dispatchées dans différentes rubriques au niveau du fichier de configuration :

- "***project.frontend.uri*** : URL du frontend de l'application, utilisée pour les redirections après authentification réussie du SSO. Cette valeur doit être renseignée avec l'adresse publique d'accès au frontend. Si dans le cadre du développement d'un bakend, le développeur ne connait pas encore le frontend (ou plus simplement que le frontend n'est pas encore développé), mettre temporairement l'URL du backend.

- "***project.context*** : chemin de contexte de l'application backend. Cette propriété reprend automatiquement la valeur de "*server.servlet.context-path*".

- "***myco.sso.front-redirect-uri*** : URL de redirection vers le frontend après une authentification SSO réussie. Par défaut, cette valeur est alignée sur "*project.frontend.uri*".

- "***myco.sso.endpoints.enabled*** : active ou désactive l'exposition des endpoints SSO au sein de l'application. La valeur "*true*" permet d'activer les endpoints nécessaires au fonctionnement pour l'interrogation du SSO.

- "***myco.sso.threads-mode*** : mode de gestion des threads pour les traitements SSO.
La valeur auto permet à l'application d'adapter automatiquement le mode de gestion des threads en fonction de l'environnement d'exécution.

```properties
project.frontend.uri=[URL du frontend]
project.context=${server.servlet.context-path}
myco.sso.front-redirect-uri=${project.frontend.uri}
myco.sso.endpoints.enabled=true
myco.sso.threads-mode=auto
```

Ici, hormis pour la propriété "***spring.security.oauth2.client.registration.keycloak.scope***", il n'y a rien à modifier ou à compléter. Il est juste à noter que l'url définie pour la propriété "***spring.security.oauth2.client.registration.keycloak.redirect-uri***" est une URL technique interne automatiquement captée et gérée par Spring Security. Par ailleurs, "*\{registrationId\}*" est l'identifiant **logique** du client OAuth2, en général (pseudo-norme) cet identifiant est paramétré avec le nom du serveur SSO (dans notre cas : "*myco.sso.registration-id=keycloak*" ).

```properties
spring.security.oauth2.client.registration.keycloak.client-id=${myco.sso.client-id}
spring.security.oauth2.client.registration.keycloak.client-secret=${myco.sso.client-secret}
spring.security.oauth2.client.registration.keycloak.authorization-grant-type=authorization_code
spring.security.oauth2.client.registration.keycloak.scope=[openid,profile,email]
spring.security.oauth2.client.registration.keycloak.provider=keycloak
spring.security.oauth2.client.provider.keycloak.issuer-uri=${server.auth.url.sso}/realms/${server.auth.sso.realm}
spring.security.oauth2.client.registration.keycloak.redirect-uri=${server.auth.url.back}${server.servlet.context-path}/login/oauth2/code/{registrationId}
```
Configuration du comportement des cookies de session de l'application. 

La propriété "***server.servlet.session.cookie.same-site***" permet de contrôler le comportement des cookies de session lors de requêtes inter-domaines, dans le cadre de la protection contre les attaques de type CSRF (Cross-Site Request Forgery). Elle définit la politique SameSite du cookie, c'est-à-dire les conditions dans lesquelles le navigateur enverra le cookie vers le serveur. 

Trois valeurs principales (officiellement supportées et fiables) sont possibles : 

- "***strict***", qui empêche le cookie d'être envoyé dans toutes les requêtes cross-site, offrant la sécurité maximale mais pouvant bloquer certaines redirections ou intégrations tierces 

- "***lax***", qui autorise l'envoi du cookie pour les requêtes GET initiées depuis un autre site (comme les liens), tout en bloquant la plupart des requêtes cross-site sensibles

- "***none***", qui autorise le cookie dans toutes les requêtes cross-site, mais nécessite que Secure=true pour fonctionner sur HTTPS. Le choix de cette propriété permet donc d'équilibrer la sécurité des sessions et la compatibilité fonctionnelle de l'application avec des redirections ou des intégrations tierces.

```properties
server.servlet.session.cookie.secure=false
server.servlet.session.cookie.http-only=true
server.servlet.session.cookie.same-site=lax
server.servlet.session.cookie.name=JSESSIONID
server.servlet.session.timeout=30m
```
Ces valeurs permettent de restreindre les origines autorisées aux seules adresses nécessaires au bon fonctionnement de l'authentification SSO et des échanges inter-applications.Les URLs doivent être correctement renseignées en fonction de l'environnement de déploiement (local, recette, production).

```properties
myco.sso.allowed-origins['['/]0[']'/]=${server.auth.url.front}
myco.sso.allowed-origins['['/]1[']'/]=${server.auth.url.sso}
myco.sso.allowed-origins['['/]2[']'/]=${server.auth.url.back}
```
Ces deux propriétés permettent à l'application de s'identifier de manière sécurisée auprès du serveur SSO. Le "*client-id*" correspond à l'identifiant du client tel que défini sur le serveur SSO, tandis que le "*client-secret*" est le secret associé à ce client, utilisé pour authentifier l'application lors des échanges OAuth2 ou OpenID Connect. Ces deux valeurs doivent être renseignées exactement comme configurées côté serveur SSO, car toute incohérence empêchera l'authentification. Le "*client-secret*" est une information sensible et doit être protégé de manière appropriée, par exemple en le stockant dans des variables d'environnement ou dans un coffre à secrets, plutôt que dans le code ou dans un dépôt versionné.

```properties
myco.sso.client-id=['['/]Client keycloak[']'/]
myco.sso.client-secret=['['/]Secret du client[']'/]
```

L'application utilise des cookies pour gérer la session et l'authentification SSO. Ces cookies sont configurés avec une durée de vie limitée, accessibles uniquement par le serveur pour protéger les informations sensibles, et sécurisés selon leur rôle pour garantir qu'ils soient transmis de manière appropriée (HTTP ou HTTPS). Ils couvrent l'ensemble de l'application et permettent de maintenir l'état de l'utilisateur de façon fiable et sécurisée pendant toute la durée de sa session.

```properties
myco.sso.session-cookie.enabled=true
myco.sso.session-cookie.name=SESSIONID
myco.sso.session-cookie.max-age-seconds=1800
myco.sso.session-cookie.http-only=true
myco.sso.session-cookie.secure=false
myco.sso.session-cookie.path=/
    
myco.sso.auth-cookie.enabled=true
myco.sso.auth-cookie.name=SESSION_AUTH
myco.sso.auth-cookie.max-age-seconds=1800
myco.sso.auth-cookie.http-only=true
myco.sso.auth-cookie.secure=true
myco.sso.auth-cookie.path=/
```

Ici, on permet à Spring Boot d'importer un fichier de configuration supplémentaire au moment du démarrage de l'application. Ce fichier "*".properties*" situé dans le classpath, permet de séparer la configuration dynamique spécifique au SSO du reste de l'application et de la centraliser dans un fichier dédié. 

Dans le cas du fichier "*application-sso*", ce dernier va contenir l'ensemble des URLs non protégées (et donc à écarter de la vérification de la sécurité Spring Boot), lors de la demande de génération de la couche SOA. En effet, ces différentes URLs ne peuvent être connues qu'une fois la modélisation des différents services effectuée. Par défaut, ce fichier est donc vide.

```properties
spring.config.import=classpath:application-sso.properties
```

Le contenu de ce fichier est le suivant (il s'agit ici d'un exemple puisqu'une partie de son contenu est généré dynamiquement en fonction de la modélisation utilisateur, par ailleurs sont aussi affichées les lignes de commentaire) : 

```properties 
# ----------------------------------------------------------------------------------------------
# BASE POUR POINTS D'ACCES PUBLICS INTEGRES (.../is-authenticated, .../profile, .../logout) 
# ----------------------------------------------------------------------------------------------
myco.sso.endpoints.base-path=/v1

# ----------------------------------------------------------------------------------------------
# POINTS D'ACCES PUBLICS (Non soumis à l'authentification)
# ----------------------------------------------------------------------------------------------
myco.sso.permit-all[0]=/v1/actuator/**
myco.sso.permit-all[1]=/v1/api-docs/**
myco.sso.permit-all[2]=/v1/swagger-ui/**
myco.sso.permit-all[3]=/v1/login
myco.sso.permit-all[4]=/v1/logout
myco.sso.permit-all[5]=/v1/is-authenticated
myco.sso.permit-all[6]=/v1/profile
myco.sso.permit-all[7]=/v1/login/oauth2/code/*

# Liste des URLs directement issues de la modélisation.
myco.sso.permit-all[8]=/v1/service1
myco.sso.permit-all[9]=/v1/service2

# Placer ici des URLs non issues de la modélisation.
// Start of user code c7647f28a1a1fc3dc99d5fd53e914e22
// End of user code
```

On peut toutefois constater que certaines URL de l'application sont accessibles sans authentification afin de permettre le bon fonctionnement des outils de supervision, de documentation et des endpoints publics. Cela inclut par exemple les points d'accès pour les métriques et l'actuator, la documentation Swagger, les pages de login et logout, la vérification de l'authentification et le profil utilisateur, ainsi que le point de retour OAuth2 après authentification. Ces chemins sont explicitement autorisés pour garantir l'accessibilité des fonctionnalités essentielles sans bloquer l'utilisateur.

... Par contre dans cet exemple, il est possible de constater qu'en complément des endpoints publics standard, certaines URL issues directement de la modélisation de l'application sont également accessibles sans authentification. Cela permet à des services spécifiques, comme "*/v1/service1*" et "*/v1/service2*", d'être appelés librement pour faciliter l'intégration et les tests, tout en maintenant la sécurité sur les autres endpoints.

❗ L'URI de base d'un service REST est généralement construite à partir de plusieurs éléments, par exemple :
"*/api*" + la version + le nom du service, ce qui donne typiquement une URI de la forme : "*/api/v1/mon-service*".

Toutefois, dans le cadre de l'utilisation de la librairie développée par le ministère, l'application est considérée comme s'inscrivant dans le périmètre du ministère des Armées. À ce titre, elle doit se conformer aux référentiels d'urbanisation et de normalisation des API en vigueur au sein du ministère. Dans ce contexte, la norme de construction des URI est inversée : la version précède le contexte fonctionnel. La base URI adopte alors obligatoirement la forme suivante : "*/v1/api/mon-service*".

❗ Il est important de bien comprendre que le fichier "*application.properties*" est généré une seule fois, à un moment où la phase de modélisation n'a pas encore commencé.

En revanche, l'autre partie de la configuration, liée à la librairie développée spécifiquement pour le ministère, est dynamique. Dans ce contexte, il faut être particulièrement vigilant quant à la cohérence des informations entre les deux fichiers.

Il peut donc être nécessaire de modifier manuellement le fichier "*application.properties*" afin d'aligner certaines propriétés avec les informations issues de la modélisation, lesquelles sont définies dans le fichier "*application-sso.properties*".

#### Contexte d'isolation 

Si la case a été coché au niveau du formulaire de création du projet (onglet "**Autre**"), le contexte d'isolation des données permet de transporter les informations nécessaires aux contrôles d'accès métier entre les différents composants applicatifs. Ce contexte peut contenir, par exemple, l'identifiant de la personne courante, du contrat sélectionné, du dossier manipulé ou tout autre élément permettant de déterminer le périmètre de données accessible lors du traitement d'une requête.

Afin de garantir l'intégrité de ces informations lors de leur transport, le contexte peut être encapsulé dans un jeton signé. La signature permet au composant destinataire de vérifier que le contenu du contexte n'a pas été modifié depuis son émission et qu'il provient bien d'un composant de confiance disposant de la clé de signature.

La clé configurée par la propriété `data.isolation.context.key` est utilisée pour signer et vérifier ce jeton de contexte. Elle ne doit être connue que par les composants applicatifs autorisés à produire ou valider des contextes d'isolation. Cette clé ne doit jamais être exposée à un utilisateur final ou embarquée dans une application exécutée dans un environnement non maîtrisé.

❗ Ce mécanisme ne constitue pas un mécanisme d'authentification. Il complète les contrôles d'autorisation métier en fournissant un contexte fiable permettant aux composants applicatifs d'appliquer les règles d'isolation des données.

```properties
# ----------------------------------------------------------------------------------------------
# CONTEXTE D'ISOLATION DES DONNEES.
# ----------------------------------------------------------------------------------------------
# Un exemple de cle symetrique (pour le developpement uniquement).
data-isolation.jwt.secret=HhO7b9aZ0e6eXEkQcL4BFxkGXGcWyN7F
```

#### tests.properties

Ce fichier permet de configurer le framework SpringBoot pour le déroulement des tests d'intégration pour l'ensemble de la couche  d'infrastructure. A ce niveau, il s'agit juste de configurer une datasource, le paramétrage n'implique à priori pas de commentaire particulier hormis le fait que le paramètre "***spring.jpa.defer-datasource-initialization***" est commenté puisque la demande de création de la base de données n'est plus gérée par le cycle de vie de Spring mais est expressément demandée par programmation. Le paramètre est toutefois conservé pour mémoire.

```properties
## Base H2 embarquee par defaut.
spring.datasource.url = jdbc:h2:mem:testdemo;DB_CLOSE_DELAY=-1
spring.jpa.properties.hibernate.dialect = org.hibernate.dialect.H2Dialect

# Attendre la creation des tables avant d'executer les scripts d'initialisation sql.
# spring.jpa.defer-datasource-initialization=true

# Autres proprietes
spring.jpa.hibernate.ddl-auto=none 
spring.jpa.hibernate.naming.implicit-strategy=org.hibernate.boot.model.naming.ImplicitNamingStrategyLegacyJpaImpl
spring.jpa.hibernate.naming.physical-strategy=org.hibernate.boot.model.naming.PhysicalNamingStrategyStandardImpl
spring.jpa.hibernate.naming-strategy=org.hibernate.cfg.ImprovedNamingStrategy
spring.jpa.properties.hibernate.format_sql=true
spring.sql.init.mode=always

# Debug des requetes sql pour le developpement.
logging.level.org.hibernate.SQL=DEBUG
logging.level.org.hibernate.type.descriptor.sql.BasicBinder=TRACE
logging.level.org.hibernate.orm.jdbc.bind=TRACE

# Active la poulation automatique de la base avec des données faker.
spring.populate.faker.enabled=false
```

Dans le cas des tests, il est nécessaire de toujours laisser désactivé le peuplement automatique de la base SQL avec des données issues de la librairie DataFaker. En effet, cela viendrait perturber l'initialisation de la base de données de plus bas niveau avec le lancement des scripts SQL d'initialisation. Il faut en effet, bien différencier : 

• Les tests Junit avec un script d'initialisation qui est là uniquement pour mettre des données anonymisées.

• Le peuplement de la base avec DataFaker qui se situe cette fois au niveau Java pour mettre des données utilisateur lisibles et compréhensibles pour le développeur.

### 📁 Cas projet client (SpringBoot)

#### application.properties

Le fichier permet de configurer le framework SpringBoot. Il contient un ensemble de propriété par défaut, il est possible d'en rajouter et évidemment de les modifier à loisir. Dans le cas d'un projet de type "**client**", il contient par défaut très peu de propriétés. 

Ce fichier est le suivant : 

```properties
# Adresse racine utilisée pour toutes les requêtes HTTP du client REST.
demo.api.base-url= [Placer ici l'URL de base pour le client]
# Timeout de connexion TCP (en millisecondes).
demo.api.connection-timeout-ms=5000
# Timeout de réponse HTTP (en millisecondes).
demo.api.response-timeout-ms=10000
# Profil Spring actif. Ici, on active le profil 'dev'.
spring.profiles.active=dev
```

❗ Bien noter que l'URL racine n'est jamais positionnée automatiquement par le générateur, c'est donc au développeur de l'insérer manuellement au niveau de ce fichier. Cela est lié au fait que **Pacman** ne peut pas connaitre la validité de l'URL qui a été donnée par un fournisseur externe. 

Quand on parle ici de validité, cela concerne en fait la profondeur de l'URL. Par exemple pour l'api utilisée dans le cadre de ce document (TheTVDB) l'URL fournie par défaut est la suivante : https://api4.thetvdb.com/v4. Or, pour **Pacman**, elle devrait être uniquement https://api4.thetvdb.com car la notion de version est gérée au niveau des services (plus fin) et non pas au niveau global. 

Ceci n'est pas détectable automatiquement.

### 📁 Cas projet client (React)

❗  Dans le cadre des projets générés par Pacman, le fichier *package-lock.json* ne joue pas un rôle fonctionnel essentiel, puisque Pacman écrit lui-même les dépendances avec des versions figées dans le *package.json* (devDependencies, peerDependencies, etc.). Le rôle normal d'un *package-lock.json* est d'assurer une installation strictement reproductible des dépendances, en enregistrant les versions exactes réellement installées. Mais ici, comme les dépendances sont déjà imposées et contrôlées par Pacman, ce fichier ne sert pas à figer des choix du développeur — il ne fait que refléter l'état final de l'installation. 

Il reste néanmoins utile pour garantir que deux installations successives (ou deux postes différents) utiliseront exactement la même arborescence npm, évitant ainsi les légères variations possibles dans la résolution interne de npm, même lorsque les versions sont verrouillées. En bref : ce n'est pas indispensable pour Pacman, mais cela renforce la reproductibilité et évite les comportements imprévisibles de npm. Il reste toujours possible de le désactiver en mettant la propriété à "false" au niveau du fichier *.npmrc*.

#### .npmignore 

Ce fichier permet d'indiquer à npm quels fichiers ne doivent pas être inclus lorsque le package est publié sur le registre npm. Par défaut le code de ce fichier est le suivant : 
```ignore
src/
node_modules/
tsconfig.json
tsconfig.build.json
.gitignore
.npmrc
README.md
```

#### .npmrc

Fichier de configuration utilisé par npm pour définir le comportement du gestionnaire de paquets. Il permet de personnaliser des paramètres tels que le registre utilisé pour télécharger les packages, la gestion du SSL, le chemin du cache, la création du *package-lock.json*, l'authentification, ou encore des options réseau. On peut placer un *.npmrc* à plusieurs niveaux (global, utilisateur, projet), et npm combine ces fichiers pour déterminer la configuration finale. Dans un projet, le *.npmrc* local sert généralement à s'assurer que tous les développeurs utilisent les mêmes réglages pour installer ou publier des paquets.

La ligne *registry=https://registry.npmjs.org/* indique l'URL du registre npm à utiliser pour récupérer les packages. *strict-ssl=false* désactive la vérification stricte SSL, utile pour contourner certains problèmes de certificats. Enfin, *package-lock=true* force la création d'un fichier *package-lock.json* pour verrouiller les versions exactes des dépendances installées, garantissant ainsi des builds reproductibles.
```ini
registry=https://registry.npmjs.org/
strict-ssl=false
package-lock=true
```

❗  Lorsque npm exécute une commande comme npm install, il contacte le registre officiel (https://registry.npmjs.org/) via une connexion HTTPS sécurisée. Sur certains environnements — notamment Windows avec des proxys d'entreprise, des antivirus, ou des serveurs vieillissants — il peut y avoir un problème de validation SSL : certificats expirés, certificats auto-signés, ou chaîne de confiance incomplète. Dans ce cas, npm bloque ou tourne indéfiniment, incapable d'établir une connexion sécurisée. 

Une solution consiste à configurer npm pour assouplir cette vérification, par exemple en ajoutant dans le fichier .npmrc : strict-ssl=false. Cela permet à npm de continuer à fonctionner malgré les certificats problématiques, en attendant une configuration réseau correcte ou une mise à jour des certificats du poste ou du proxy. Cette option doit toutefois être vue comme un contournement, pas une solution définitive.

#### package.json

Ce fichier est le cœur d'un projet npm. Il décrit le nom, la version, les scripts, les dépendances, la licence, et les métadonnées du package. Il définit aussi les fichiers inclus dans le package publié (via "files"), les dépendances au runtime (dependencies), les dépendances pour le développement (devDependencies), ainsi que les peer dependencies si le package doit s'intégrer dans un écosystème particulier (comme React). C'est également ce fichier que npm install lit pour savoir quoi installer.

Ce fichier définit donc précisément comment fonctionne la librairie générée : il indique son point d'entrée JavaScript (main), son point d'entrée pour TypeScript (types), et précise que le projet utilise les modules ECMAScript (type: "module"). La section "*files*" restreint la publication au seul dossier dist, garantissant que seules les sources compilées sont embarquées dans le package final. Les scripts "*clean*", "*build*" et "*pack*" automatisent respectivement la suppression des artefacts, la compilation TypeScript et la génération du package .tgz. Les peerDependencies déclarent des bibliothèques nécessaires mais non incluses — comme axios, utilisé par défaut dans les clients REST générés par **Pacman** tandis que les devDependencies rassemblent les outils utiles uniquement lors du build (TypeScript, rimraf, etc.).

```json
{
  "name": "[Nom de l'application]",
  "version": "[1.0.0]",
  "description": "Librairie TypeScript fournissant des services REST et des models métier",
  "main": "dist/index.js",
  "module": "dist/index.js",
  "types": "dist/index.d.ts",
  "type": "module",
  "files": [
    "dist"
  ],
  "scripts": {
    "clean": "rimraf dist",
    "build": "tsc -p tsconfig.build.json",
    "pack": "npm pack"
  },
  "peerDependencies": {
    "axios": "^1.7.0"
  },
  "devDependencies": {
    "typescript": "^5.6.0",
    "axios": "^1.7.0",
    "rimraf": "^5.0.0"
  },
  "keywords": [                    
    "typescript",
    "react",
    "services",
    "models",
    "library"
  ],
  "license": "MIT"
}
```

#### tsconfig.build.json

Ce fichier est une variante de configuration TypeScript utilisée spécifiquement pour la compilation de build. Il complète ou étend un *tsconfig.json* principal et contient notamment les options de compilation pour produire le code final (outDir, module, target, etc.), les chemins ou patterns des fichiers à inclure/exclure, les réglages utilisés uniquement pour générer la version distribuée (dist/). Il sépare les options "de build" des options utilisées pour le développement (tests, IDE, tooling), ce qui permet un contrôle plus propre et plus fin de la compilation.

Utilisée exclusivement pour la phase de build, il surcharge certaines options afin de produire les artefacts destinés à la distribution : génération des fichiers JavaScript dans le répertoire dist, création des fichiers de déclaration TypeScript (.d.ts), et désactivation des sourcemaps pour alléger le package final. Il ne compile que le répertoire src, sans inclure d'autres fichiers potentiellement présents dans le projet. 
```json
{
  "extends": "./tsconfig.json",
  "compilerOptions": {
    "outDir": "dist",
    "declaration": true,
    "declarationMap": false,
    "sourceMap": false
  },
  "include": ["src"]
}
```

#### tsconfig.json

Le fichier de configuration principal de TypeScript. Il indique au compilateur quels fichiers inclure, comment les analyser, et comment générer le JavaScript final. 

On indique donc la cible JavaScript à générer (ES2020), le système de modules utilisé (ESNext), et active le support JSX pour React. Il impose également une résolution de modules compatible Node, active les règles strictes de compilation, et facilite l'interopérabilité avec les modules CommonJS (esModuleInterop). Des optimisations comme skipLibCheck accélèrent la compilation en évitant l'analyse des fichiers de définition externes. Enfin, baseUrl positionné sur *./src* simplifie les imports internes, et la section include précise que seuls les fichiers du dossier src doivent être pris en compte par le compilateur TypeScript.
```json
{
  "compilerOptions": {
    "target": "ES2020",
    "module": "ESNext",
    "jsx": "react-jsx",
    "moduleResolution": "node",
    "strict": true,
    "esModuleInterop": true,
    "skipLibCheck": true,
    "forceConsistentCasingInFileNames": true,
    "baseUrl": "./src"
  },
  "include": ["src"]
}

```

### 🔑 Sécurisation de la configuration

La sécurisation des données dans le fichier "*application.properties*" est essentielle car ce fichier contient souvent des informations sensibles comme des mots de passe, des clés d'API ou des identifiants de bases de données. Lorsqu'elles sont stockées en clair et embarquées dans l'application, ces données deviennent facilement accessibles en cas de fuite du code, d'accès non autorisé au serveur ou même simplement en décompressant le JAR. Cela expose le système à des risques majeurs tels que l'intrusion, la compromission de données ou l''usurpation de services. En externalisant et en protégeant ces informations (via des variables d'environnement, des fichiers sécurisés ou des solutions dédiées), on réduit fortement la surface d'attaque et on respecte les bonnes pratiques de sécurité, notamment le principe du moindre privilège et la séparation entre code et configuration sensible.    

Il est possible de sécuriser les données sensibles selon plusieurs méthodes (toujours avec pour exemple notre application "demo") : 

#### Les variables d'environnement

Le plus simple est, dans un premier temps, d'utiliser des variables d'environnement afin d'externaliser les données particulièrement sensibles de l'application. Pour ce faire, utiliser un ***PLACEHOLDER*** au niveau du fichier de configuration. Par exemple : 

```properties
# URL du serveur de stockage (par défaut : localhost:9000).
s3.url=${S3_URL}
# Identifiant de connexion.
s3.access-key=${S3_KEY}
# Mot de passe pour la connexion.
s3.secret-key=${S3_SECRET}
```

... puis, utiliser un script de lancement pour l'application (ligne de commande) : 

```bash
export S3_URL=http://localhost:9001
export S3_KEY=supersecret
export S3_SECRET=supersecret

java -jar demo.jar
```

Par ailleurs, il est possible, dans le cadre du développement, de spécifier la valeur par défaut si cette dernière n'est pas trouvée au niveau des variables d'environnement : 

```properties
# URL du serveur de stockage (par défaut : localhost:9000).
s3.url=${S3_URL:http://localhost:9001}
# Identifiant de connexion.
s3.access-key=${S3_KEY:supersecret}
# Mot de passe pour la connexion.
s3.secret-key=${S3_SECRET:supersecret}
```

#### Externaliser la configuration

Il est aussi nativement possible de sortir complètement la configuration de l'exécutable (ligne de commande) en spécifiant le chemin du fichier de configuration. Par exemple : 

```bash
java -jar demo.jar --spring.config.location=file:/etc/demo/config/
```

... avec cette fois dans dans le fichier "*application.properties*" : 

```properties
# URL du serveur de stockage (par défaut : localhost:9000).
s3.url=http://localhost:9001
# Identifiant de connexion.
s3.access-key=supersecret
# Mot de passe pour la connexion.
s3.secret-key=supersecret
```

#### Utiliser un coffre-fort

L'utilisation d'un coffre-fort comme HashiCorp Vault renforce considérablement la sécurité des données sensibles par rapport à un simple fichier "*application.properties*". Plutôt que de stocker des mots de passe ou des clés en clair (même externalisés), l'application récupère alors ces informations de manière sécurisée au moment de l'exécution, via des mécanismes d'authentification plus robustes et contrôlés. Des solutions comme Vault offrent des fonctionnalités avancées telles que la rotation automatique des secrets et la génération de credentials temporaires, ce qui limite fortement l'impact d'une éventuelle compromission. 

Pour rappel les applications générées par **Pacman** utilisent déjà la solution Vault. Il suffit alors d'activer son utilisation à l'aide du paramétrage suivant dans le fichier de configuration (on suppose que Vault est déjà installé au niveau du serveur... ne pas confondre la dépendance dans l'application pour communiquer avec le coffre-fort et l'installation du coffre-fort en lui même qui est hors périmètre de ce document) : 

```properties
# Activation ou désactivation du coffre-fort.
spring.cloud.vault.enabled=true
...
spring.cloud.vault.authentication=TOKEN
spring.cloud.vault.token=${VAULT_TOKEN}
```
Spring Boot var lire la variable d'environnement "*VAULT_TOKEN*", se connecter à Vault, appliquer les "policies" (ensemble de règles qui définissent qui peut accéder à quoi, et de quelle manière) liées au jeton.  Il faut alors configurer les informations nécessaires dans Vault (ligne de commande) : 

```bash
vault kv put secret/my-app/s3 \
  s3.url=http://localhost:9001 \
  s3.access.key=supersecret \
  s3.secret.key=supersecret
```

... et par la suite compléter le fichier de configuration en ajoutant les nouvelles données créés dans le coffre-fort  : 

```properties
s3.url=${s3.url}
s3.access-key=${s3.access.key}
s3.secret-key=${s3.secret.key}
```

Lancer l'application avec Vault (ligne de commande) :

```bash
export VAULT_TOKEN=root
java -jar demo.jar
```

❗ Cette solution est certes plus sécurisée mais toutefois fortement non recommandée car, si elle utilise un jeton qui peut être révoqué en cas de compromission, on ne fait encore que reporter la problématique, il sécurise les secrets principaux, mais il doit lui aussi être protégé. Par ailleurs, en production, il est strictement non recommandé d'utiliser le jeton"*root*" de Vault. Le jeton "*root*" donne tous les droits sur l'ensemble des secrets, des policies et des configurations de Vault, ce qui représente un risque majeur en cas de fuite ou de compromission. Même si l'on peut l'utiliser temporairement en développement pour tester ou configurer Vault, son utilisation en production expose l'intégralité des données et annihile tout contrôle de sécurité.

Il est donc plus prudent de passer sur un jeton dynamique, l'application fournit juste un "*role-id* et un "*secret-id*" (ou identité Kubernetes, ou IAM) et Vault génère un jeton temporaire à la volée, valable quelques minutes ou heures. 

La démarche à suivre est donc la suivante (serveur Vault actif) : 

Activer "*AppRole*" pour Vault (ligne de commande) :

```bash
vault auth enable approle
```

... créer une 'policy' pour Vault spécifique à l'application (ex : fichier demo-app-policy.hcl), ici cette règle indique le chemin autorisé : "*secret/data/demo-app/s3*" et interdit tous les autres chemins à la lecture. Le jeton ne peut faire que ce que la "*policy*" autorise :

```bash
path "secret/data/demo-app/s3" {
  capabilities = ["read"]
}
```

... créer un rôle "*AppRole*" et associer le rôle à la "*policy*", ici, le jeton est valide une heure, et même si il est renouvelé, sa durée de vie ne peut exceder quatre heures (ligne de commande) : 

```bash
vault write auth/approle/role/demo-app-role \
    token_policies="demo-app-policy" \
    token_ttl=1h \
    token_max_ttl=4h
```

... récupérer role-id et secret-id (ligne de commande) : 

```bash
vault read auth/approle/role/demo-app-role/role-id
vault write -f auth/approle/role/demo-app-role/secret-id
```
... stocker les secrets S3 dans Vault (ligne de commande) : 

```bash
vault kv put secret/my-app/s3 \
  s3.url=http://localhost:9001 \
  s3.access-key=supersecret \
  s3.secret-key=supersecret
```
... si "*role-id*" est stable et peut être distribué sans problème, "*secret-id*" est sensible et doit être stocké de façon sécurisée. La manière de le stocker dépend ici de l'environnement de production utilisé, il est possible d'utiliser des secrets Docker et les monter dans le conteneur, de définir un secret Kubernetes, de le stocker dans un fichier chiffré sur le serveur, etc... 

<div align="center">
  <img src="images/pcm-security-vault.png" alt="Vault" width="500">
</div>

Enfin, modifier la configuration Spring Boot ("*application.properties*"). Il faut alors ajouter les deux lignes "*spring.cloud.vault.app-role.role-id*" et "*spring.cloud.vault.app-role.secret-id*" qui ne sont pas générées par défaut.

```properties
spring.cloud.vault.authentication=APPROLE
# role-id + secret-id fournis à l'appli via variables d'env ou secrets
spring.cloud.vault.app-role.role-id=${VAULT_ROLE_ID}
spring.cloud.vault.app-role.secret-id=${VAULT_SECRET_ID}

s3.url=${s3.url}
s3.access-key=${s3.access-key}
s3.secret-key=${s3.secret-key}
```

## 📦 Gestion des imports 

Pour les projets Java, lors de chaque génération, ISD effectue en fin de cycle une passe sur l'ensemble des classes java afin d'effectuer une organisation automatique des imports. Il est par ailleur à rappeler que cette phase peut être évitée en positionnant la variable **project.debug.enabled** à la valeur '**true**'. ce qui permet de vérifier l'ensemble des imports qui ont été générés. 

```properties
  # Flag indiquant si la generation pour le projet fonctionne en mode debug (non par defaut)
  project.debug.enabled = false
```
La politique de **Pacman**  concernant les imports est la suivante : 

- Bien que la gestion des imports soit activée en fin de génération il est toujours préférable d'essayer d'écrire l'ensemble des imports afin d'éviter tout message indiquant un potentiel conflit qui doit être réglé manuellement par le développeur. C'est pour cette raison que la génération essaye d'écrire le maximum des imports en fonction de ce qui a été modélisé.

- Au niveau des générateurs, la gestion de imports est un sujet plus complexe qu'il n'y parait. La solution qui a été finalement adoptée (ratio : utilité / nombre de lignes de code) est de générer en 'brute force' un maximum d'imports utilisés ou non par la classe, quitte ensuite à faire supprimer tous les imports inutiles par le système d'organisation automatique des imports de l'IDE.

- Ceci implique (si le booléen de debbugage est positionné à '**true**') que de nombreux imports inutiles sont visibles dans la zone et que pareillement, des imports de classes génériques potentiellement inexistantes sont en erreur. Enfin de nombreux imports peuvent êtres en doublons (ou plus) selon la modélisation. Il est à noter que ceci est le comportement "normal" de **Pacman**. 

❗  Il est donc (encore une fois) normal que la majorité des classes soient en erreur si la génération est lancée avec le debbugage activé et ce dernier ne sert pratiquement qu'a cela : vérifier la bonne génération de l'ensemble des classes à importer par la classe en cours de génération. 

## 📁 Cas projet fournisseur

### 🛢 Génération de la persistance
---
Dans un premier temps l'objectif ici (et dans le cadre des deux prochains chapitres de premier niveau) n'est pas d'entrer dans toutes les subtilités de la modélisation et/ou de la génération associée mais de comprendre avec une première modélisation très simple, l'ensemble du fonctionnement et de voir les différentes classes générées par **Pacman** dans le cadre de l'architecture hexagonale. 

A ce niveau il n'aura donc qu'une seule entité afin d'éviter de polluer la compréhension générale par une modélisation plus complexe. 

#### Modélisation

Comme précité la modélisation sera à ce niveau très simple, gestion d'une personne avec un nom, un prénom et un âge.... La modélisation ressemble donc à ceci (dans un namespace appelé arbitrairement "referentiel")  : 

<img src="images/pcm-model-entity-1.png" alt="Modélisation entité" width="150">

Le paramétrage pour l'attribut nom : 

<div align="center">
  <img src="images/pcm-model-entity-2.png" alt="Modélisation entité">
</div>

Le paramétrage pour l'attribut prénom : 
<div align="center">
  <img src="images/pcm-model-entity-3.png" alt="Modélisation entité">
</div>

Le paramétrage pour l'attribut âge : 
<div align="center">
  <img src="images/pcm-model-entity-4.png" alt="Modélisation entité">
</div>

#### Génération

Dans l'explorateur de modèles, aller au niveau du projet de modélisation ***[nom de l'application]-model***, se positionner sur le fichier de modélisation des entités ***[nom de l'application].entity*** et par un clic droit, faire apparaitre le menu de génération **Pacman**. Sont présentés (à l'inverse des versions précédentes) uniquement les générateurs associés au type du fichier sur lequel le développeur s'est positionné. 

<div align="center">
  <img src="images/pcm-gen-entity-1.png" alt="Génération entité" width=600>
</div>

❗ Il est à noter que, avec la version 5 de **Pacman**,  les menus contextuels affichés dépendent maintenant  directement de la nature du fichier source. Ainsi, le fichier '.entity' n'aura que les générateurs qui concernent directement cette ressource.

On peut remarquer la présence d'un  "***Validation du diagramme de modélisation***". Quelle que soit la couche à générer, il est toujours possible de lancer directement le générateur désiré et celui-ci va automatiquement activer la validation du diagramme avant de se lancer. Si des erreurs sont détectées, il est alors possible d'aller voir le résultat de la validation au niveau de la vue dédiée à la validation (Rapport de validation). 

Par ailleurs il est aussi possible de lancer spécifiquement la validation du modèle afin de vérifier par avance si tout est correct. Si la validation est lancée en "standalone", et que le diagramme est valide, alors un message spécifique est affiché au développeur : 

<div align="center">
  <img src="images/pcm-gen-entity-2.png" alt="Génération entité" width=400>
</div>

Lancer successivement la génération des scripts SQL et de la couche de persistance...

Aucune classe n'a été générée au niveau de la couche métier ce qui est normal puisque l'entité appartient à la couche de persistance, la persistance étant gérée par l'infrastructure. Se reporter au niveau du projet serveur ***[nom de l'application]-server***, les scripts de création, de suppression et d'initialisation de la base de données sont disponibles soit : 

- au niveau du répertoire ***/src/main/resources/sql*** pour les scripts de création et de suppression de la base de données (développement et production).

  - create\_tables\_demo\_h2.sql
  - drop\_tables_demo\_h2.sql
 
- au niveau du répertoire ***/scr/test/resources*** pour les les scripts de création et d'initialisation de la base de données (tests unitaires).

  - create\_tables\_demo\_h2.sql
  - init\_tables\_demo\_h2.sql

Plusieurs remarques à ce stade : 

• Tous les scripts sont toujours sous la forme "***[create/drop/init]\_tables\_[nom de l'application]\_[type de base]***"

• Il existe autant de scripts que de bases de données déclarées au niveau du répertoire ***/src/main/resources/sql*** (pour les tests, seule la base H2 est utilisée)

• Le script de création H2 est aussi présent au niveau du répertoire  ***/scr/test/resources*** car très légèrement différent de celui utilisé pour la production (déclaration des contraintes pour les tests unitaires qui passent au niveau de l'initialisation des données).
 
• On peut voir dans les scripts la présence des champs supplémentaires qui ont été demandés dans le cadre du projet "demo".
  
```sql
/******************************************************************/
/* Base de donnees:      h2                                       */
/* Application:          demo                                     */
/* Date de creation:     07/05/2025 15:50:30                      */
/******************************************************************/

/******************************************************************/
/* Schema: SCH                                                    */
/******************************************************************/
create schema SCH;
    
/******************************************************************/
/* Sequences                                                      */
/******************************************************************/
create sequence SCH.TBL_PERSONNE_SEQ start with 1;
    
/******************************************************************/
/* TABLE : SCH.TBL_PERSONNE                                       */
/******************************************************************/
create table SCH.TBL_PERSONNE
(
  /* PK de la table SCH.TBL_PERSONNE */
  TBL_PERSONNE_ID NUMBER(19) not null,
  NOM VARCHAR(100) not null,
  PRENOM VARCHAR(100) not null,
  AGE NUMBER(10),
  XTOPSUP BOOLEAN not null DEFAULT 'false',
  XDMAJ TIMESTAMP not null,
  XUUID VARCHAR(36) not null,
  constraint TBL_PERSONNE_PK1_1 primary key (TBL_PERSONNE_ID)
);
    
comment on column SCH.TBL_PERSONNE.TBL_PERSONNE_ID is 'Clé primaire pour la table SCH.TBL_PERSONNE';
comment on column SCH.TBL_PERSONNE.NOM is 'Le nom de la personne. Cette donnée est obligatoire';
comment on column SCH.TBL_PERSONNE.PRENOM is 'Le prénom pour la personne. Cette donnée est obligatoire';
comment on column SCH.TBL_PERSONNE.AGE is 'L''age pour la personne, cette donnée est optionnelle';
```
   
• Au niveau du script d'initialisation pour les tests il est à noter que l'identifiant est initialisé à 1000 et non à 1 comme pour la séquence au niveau du script de création. Comme le développeur peut ajouter autant d'insertions que désirées dans le script, cela évite d'avoir des collisions de clés primaires lors de l'exécution des tests, entre les tuples qui sont enregistrés par le script d'initialisation et les tuples enregistrés programmatiquement dans le cadre des tests par les classes automatiquement générées par Pacman. 


```sql
insert into SCH.TBL_PERSONNE (TBL_PERSONNE_ID,NOM,PRENOM,AGE,XTOPSUP,XDMAJ,XUUID) values
(1000,'S','S',0,false,current_timestamp,'a81bc81b-dead-4e5d-abff-90865d1e13b1');
```
  
Au niveau des classes générées : 

➤ ***[package racine].infra*** : présence d'une nouvelle classe ***[Nom de l'application]EntityAbs***, cette classe est régénérée à chaque fois (possibilité de changement des données au niveau du fichier de configuration de **Pacman**). Elle contient et gère le cycle de vie des différents champs supplémentaires qui sont communs à l'ensemble des tables. Dans le cadre du projet "demo" comme il a été demandé de rajouter les champs "Xtopsup, Xdmaj et Xuuid" on les retrouve donc à ce niveau : 


```java
/** Indicateur de suppression logique. */
@Column(name = "xtopsup", nullable = false, length = 1)
protected Boolean xtopsup = false;

/** Date de mise à jour de la ligne. */
@Column(name = "xdmaj", nullable = false)
protected Instant xdmaj;

/** Identifiant unique universel. */
@Column(name = "xuuid", nullable = false, unique = true, updatable = false)
protected UUID xuuid;
```
    
❗ Il est à noter que cette classe est toujours générée, même en l'absence de champ supplémentaire. Par ailleurs, il est vrai que dans le cadre de **Pacman** on utilise l'héritage afin de factoriser les champs automatiques au niveau des entités (et dtos, xtos) ce qui dans une vision puriste de la programmation orientée objet n'est pas une bonne pratique. Il aurait pu être préférable de passer par de la composition, mais il ne faut pas oublier qu'il s'agit ici d'un générateur et que les entités générées n'auront jamais leur signature modifiable par le développeur lui-même (il n'y aura jamais la possibilité de rajouter une notion d'héritage ou d'implémentation). Ainsi la notion d'héritage a été préférée, car plus lisible au premier abord.
  
➤ ***[package racine].infra.entities.[nom du namespace]*** : implémentation de la ou des entités, dans le cas du projet "demo", il s'agit de l'entité "*PersonneEntityImpl*". Ici le générateur se contente de rajouter l'ensemble des annotations de persistance, encore une fois comme un indicateur de suppression logique a été demandé (*Xtopsup*) il est géré automatiquement par Spring Data. 
  
```java
@Entity
@Table(name = "TBL_PERSONNE", schema = "SCH")
@SequenceGenerator(name = "PERSONNE_SEQUENCE", sequenceName = "SCH.TBL_PERSONNE_SEQ", allocationSize = 1)
@SQLDelete(sql = "UPDATE SCH.TBL_PERSONNE SET xtopsup = true WHERE TBL_PERSONNE_ID = ?")
@SQLRestriction("xtopsup = false")
public class PersonneEntityImpl extends DemoEntityAbs {}
```

L'identifiant de l'entité est automatiquement créé et est associé à la séquence par le générateur (séquence aussi créée et initialisée dans le script SQL) : 

```java
/** Id. */
@Id
@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "PERSONNE_SEQUENCE")
@Column(name = "TBL_PERSONNE_ID", nullable = false)
private Long personne_id;
```
  
Chaque attribut est annoté pour que Spring Data puisse faire la liaison avec la couche de persistance (il est aussi possible de modifier par modélisation le nom de la colonne afin qu'il soit différent de celui de l'attribut au niveau de la classe java (voir plus loin)): 
  
```java
/** Le nom de la personne. Cette donnée est obligatoire. */
// Start of user code aee37c30f5d091a495526f636a3527bb
// End of user code
@Column(name = "NOM", nullable = false)
private String nom;

/** Le prénom pour la personne. Cette donnée est obligatoire. */
// Start of user code 209f4226d4ca0e91af3607674c06a9bc
// End of user code
@Column(name = "PRENOM", nullable = false)
private String prenom;

/** L'age pour la personne, cette donnée est optionnelle. */
// Start of user code 7d637d275668ed6d41a9b97e6ad3a556
// End of user code
@Column(name = "AGE", nullable = true)
private Integer age;
```
 
Chaque entité possède toujours deux constructeurs, un sans paramètre et un second avec l'ensemble des paramètres ce qui peut être utile avec certains lambdas d'initialisation si on désire peupler la base de données non pas par script mais programmatiquement.
  
➤ ***[package racine].infra.entities.repositories.[nom du namespace]*** : création du repository dédié à l'entité, sous la forme ***[nom de l'entité]Repository***. Il s'agit d'une interface vide (CRUD par défaut) pour les opérations basiques de récupération, sauvegarde, etc.... Lors de la génération, **Pacman** privilégie toujours l'utilisation d'un repository par rapport à celle de l'entity manager, car plus simple et plus lisible. Il reste juste au développeur de positionner ses requêtes JPQL au niveau de cette interface. Il est toutefois toujours possible pour le développeur de demander expressément l'utilisation de l'entity manager si besoin (voir plus loin).

```java
public interface PersonneRepository extends JpaRepository<PersonneEntityImpl, Long> {
   // Start of user code f0e770b82a09fdf18b21d0a4b108eef5
   // End of user code
}
```
Exemple de requête JPQL : 

```java
public interface PersonneRepository extends JpaRepository<PersonneEntityImpl, Long> {

  @Query("SELECT u FROM SCH.TBL_PERSONNE u WHERE u.active = true AND u.email LIKE %:emailPart%")
  List<User> findActiveUsersByEmailContaining(@Param("emailPart") String emailPart);
}
```

Un autre exemple de requête (les """  permettent d'écrire une chaîne de caractères sur plusieurs lignes sans avoir à concaténer des chaînes ou à échapper les retours à la ligne) : 

```java
public interface ContratRepository extends JpaRepository<ContratEntityImpl, Long> {
    @Query("""
	    select c
	    from ContratEntityImpl c
	    where c.personne_contrats.personne_id = :idPersonne
    """)
    List<ContratEntityImpl> findAllByPersonneId(@Param("idPersonne") Long idPersonne);
}
```

#### Tests

***[package racine]*** : Une classe utilitaire pour les tests a été automatiquement générée, il s'agit de la classe "***[Nom de l'application]TestsUtils***". Cette classe utilitaire regroupe des méthodes permettant de générer des valeurs aléatoires destinées au peuplement des données de test. Elle prend notamment en charge les principaux types numériques en produisant des valeurs volontairement limitées afin de réduire les risques de dépassement des capacités des colonnes en base de données. Ces méthodes facilitent la génération de données de test variées et permettent notamment d'éviter les conflits liés aux contraintes d'unicité lors de l'exécution répétée des tests.

En effet, l'utilisation de valeurs aléatoires répond également à une problématique liée aux contraintes d'unicité définies en base de données. En effet, les tests générés peuvent être exécutés plusieurs fois, voire créer plusieurs enregistrements au cours d'une même exécution. L'utilisation systématique de valeurs fixes peut alors provoquer des violations de contraintes d'unicité (index uniques ou clés candidates), empêchant l'insertion de nouveaux enregistrements. La génération de valeurs variables permet de réduire fortement ce risque de collision et de rendre les tests plus facilement réexécutables.

➤ ***[package racine].infra.adapters.[nom du namespace]*** : Des tests unitaires JUnit sont générés par défaut au niveau du package de test, avec pour chaque entité, une classe ***[nom de l'entité]RepositoryTestImpl***, dans le cadre de l'application "demo", il s'agit de la classe *PersonneRepositoryTestImpl*. Ces tests de base auto générés permettent de vérifier le bon fonctionnement des opérations CRUD pour la base de  données. 

Chaque classe de test récupère le "Repository" par le biais d'une injection par constucteur, on active le profil Spring pour les tests et on demande expressément la configuration issue de "***test.properties***" au lieu de celle de production "***application.properties***". Enfin on demande l'initialisation de la base de donnée avec la ligne "***initSql(dataSource);***" :

```java
@SpringBootTest
@ActiveProfiles("test")
@ExtendWith(SpringExtension.class)
@TestInstance(Lifecycle.PER_CLASS)
@TestPropertySource(locations = "classpath:tests.properties")
public class PersonneRepositoryTestImpl extends DemoTestAbs {
 
  /** Couche de persistance. */
  private final PersonneRepository personneRepository;

  /**
   * Constructeur avec injection de la couche de persistance.
   * 
   * @param personneRepository Le repository pour l'entité.
   * @param dataSource         La source de données à utiliser pour les tests.
   * @param entityManager      L'EntityManager utilisé pour manipuler la base de
   *                           données.
   */
   @Autowired
   PersonneRepositoryTestImpl(final PersonneRepository personneRepository, final DataSource   
      dataSource, final EntityManager entityManager) {
      this.personneRepository = personneRepository;
	  this.entityManager = entityManager;
	  initSql(dataSource);
   }
  etc...
}
```

❗ La demande expresse d'initialisation a été générée suite au constat d'effets de bord si on laissait Spring initialiser la base avec son propre cycle de vie.
  
Voici un exemple de test unitaire pour la persistance : 
  
```java
/**
 * Vérifie que l'entité personne est correctement récupérée par son identifiant.
 * 
 * @throws Exception Si une exception se produit pendant l'exécution du test.
 */
 @Test
 public void testFindById() throws Exception {

   Optional<PersonneEntityImpl> personne = personneRepository.findById(crudId);
   assertTrue(!personne.isEmpty(), "Aucune entité n'a ete recupérée");
   assertTrue(personne.get().getPersonne_id() == crudId, "L'entité recupérée n'est pas la bonne entité");

   // Start of user code 6ace50c02167250b08e7a5ea0d5e8720
   // End of user code
}
```
❗ Lors de l'exécution des tests JUnit, l'initialisation par défaut des données est volontairement limitée au strict nécessaire afin d'éviter de construire des ensembles de données trop complexes, notamment en raison des grappes d'entités liées entre elles par de nombreuses associations. Par exemple les relations bidirectionnelles ne sont pas initialisées ni traitées dans ces tests. 

Cette initialisation minimale est néanmoins suffisante pour vérifier la validité du code Hibernate généré (annotations, mappings et associations pris en charge), ainsi que sa cohérence avec le script SQL généré, notamment au niveau de la structure des tables, des colonnes, des clés primaires et des clés étrangères.

❗ Le développeur peut cependant compléter les initialisations générées en ajoutant ses propres traitements directement au niveau des balises de type "*user code*" prévues à cet effet. Il peut ainsi enrichir les données de test selon les besoins de son application, notamment en initialisant les associations et les relations qui ne sont pas prises en charge par l'initialisation minimale, comme justement, les relations bidirectionnelles ou les grappes d'entités associées. 

Si un champ est soumis à une contrainte d'unicité (ici par exemple le numéro de sécurité sociale), alors le code d'injection de la valeur par défaut fera appel à la classe utilitaire de test pour l'attribution de la valeur par défaut : 

```java
@Test
public void testCreate() throws Exception {

   PersonneEntityImpl personne = new PersonneEntityImpl();
   personne.setPrenom("S");
   personne.setNom("S");
   personne.setNumSecu(TestsBDDTestUtils.randomString());
   personne.setDateNaissance(LocalDate.now());

   personneRepository.save(entity1);
   this.crudIdRun = personne.getPersonne_id();

   assertNotNull(personne.getPersonne_id(), "L'entity creee devrait avoir une cle primaire renseignee");
}
```

❗❗ Avant de lancer les tests, ne pas oublier de demander (si cela n'a pas déjà été effectué au préalable) la génération des scripts SQL et éventuellement de supprimer le fichier d'initialisation, ne pas oublier que l'initialisation des tables est placée entre balises de type "*user code*". Pour ce faire, se positionner au niveau du fichier de modélisation de la couche de persistance ***[nom de l'application].entity*** et par clic droit, demander la génération : 

<img src="images/pcm-gen-entity-3.png" alt="Génération scripts SQL" width="600">

Un clic droit "***Run As/Junit Test***" sur la classe doit renvoyer le résultat suivant : 

<div align="center">
  <img src="images/pcm-test-entity-1.png" alt="Tests unitaires" width="300">
</div>

### 📏 Génération des règles de gestion
---
Il est possible de modéliser un ensemble de règles de gestion afin de générer des méthodes dont le corps doit par la suite être implémenté par les développeurs. Ces règles peuvent être fonctionnelles ou techniques, elles peuvent être hiérarchisées en catégories et sous-catégories, elles sont versionnées, etc... 

Les règles de gestion sont toutes centralisées au niveau du domaine (couche métier) puisqu'il s'agit par excellence d'une partie du code métier. Ces règles seront par la suite appelées au niveau de l'implémentation du service métier qui a été modélisé dans le diagramme SOA.

❗ Ne pas confondre règles de gestion et règles de calcul métier, ici les règles devraient êtres considérées comme des règles ou le seul retour possible est un booléen, ou ce que l'on teste est valide ou n'est pas valide.

Dans le cadre de l'application "demo", avec les informations dont on dispose, une règle très simple va être modélisée, vérifier que la personne est majeure. 

#### Modélisation

Se positionner au niveau de fichier de modélisation des "Requirements" : ***[nom de l'application].requirements*** et ajouter la règle (encore une fois, dans le cadre de ce document l'objectif n'est pas de montrer en détail l'utilisation du modeleur) : 

<img src="images/pcm-model-req-1.png" alt="Règle de gestion">

Puis se reporter au niveau du diagramme SOA pour attacher la règle de gestion au niveau de l'opération, grâce à la vue "***Linked Requirements***".

<div align="center">
  <img src="images/pcm-model-req-2.png" alt="Règle de gestion" width="500">
</div>

Une fois que la règle de gestion a été attachée à une opération, une clé jaune apparait alors au niveau de cette dernière afin de confirmer que l'opération à bien une ou plusieurs règles de gestion qui lui sont raccordées : 

<img src="images/pcm-model-req-3.png" alt="Règle de gestion">

#### Génération

Pour lancer la génération des règles de gestions, utiliser en premier le générateur disponible au niveau du fichier de modélisation pour les "Requirements", en l'occurrence le fichier ***[nom de l'application].requirements*** 

<div align="center">
  <img src="images/pcm-model-req-4.png" alt="Règle de gestion">
</div>

Pour l'instant, seule l'énumération contenant l'ensemble des règles de gestion est mise à jour au niveau du projet contenant les informations du domaine (***[nom de l'application]-domain***. Pour rappel cette énumération est située au niveau du package ***[package racine].services.requirements***

```java
/**
 * La personne doit être majeure 
 * RequirementVersionTest#testVersion_REQ_PERSONNE_AGE()
 */
REQ_PERSONNE_AGE("La personne doit etre majeure", "1");
```
Pour pouvoir utiliser cette nouvelle règle de gestion, il est maintenant nécessaire de passer à la génération de la couche de service avec le chapitre suivant.

### 🌐 Génération des services
---
C'est ici qu'est effectuée la plus grosse partie du travail de génération et que l'ensemble de la modélisation va permettre d'articuler le code autour de l'architecture hexagonale.

#### Modélisation

La modélisation des objets métier (DTO) est effectuée au niveau du fichier de modélisation (***[nom de l'application].soa***). Le plus simple (méthode conseillée lors de la première modélisation) est de sélectionner au niveau de la palette d'outils "***Namespace from Entity Namespace***" et de cocher l'ensemble des composants. 

Dans le cas de l'application "demo", le diagramme (encore une fois très simple) ressemble à ceci :

<img src="images/pcm-model-dto-1.png" alt="Tests unitaires" width="200">

Pareillement, deux opérations de type CRUD sont modélisées, une pour retourner une personne en fonction de l'identifiant et une pour retourner l'ensemble des personnes présentes dans la base de données. Encore une fois il s'agit pour l'instant, de se focaliser sur la manière dont **Pacman** génère les différentes classes et les articule en fonction de l'architecture hexagonale, plutôt que de faire de suite un exemple plus complexe. Il n'est pas non plus dans l'objectif de ce chapitre de détailler toutes les possibilités de modélisation.

<img src="images/pcm-model-soa-1.png" alt="Tests unitaires" width="200">

Dans cet exemple : 

- La version de l'application est laissée à la version par défaut soit 0.0.1
- L'uri racine est positionnée sur "*/api*".
- L'uri pour le service est "*/personnes*".
- L'uri pour la recherche par identifiant est "*/{id}*"
- Le service n'est pas sécurisé (accès libre).
- Dans le cas ou la personne n'est pas trouvée, une "fault" a été modélisée avec comme code de retour 404 (il est aussi possible de modéliser un 204).

❗ Lors de la définition d'endpoints REST avec Spring MVC, le nom d'un paramètre de chemin "*@PathVariable*" n'est pas pris en compte lors du routage des requêtes. Seule la structure de l'URI est utilisée pour déterminer la méthode à invoquer. 

Par exemple si on complexifie la modélisation pour ajouter des contrats et lier ces contrats à des personnes, et que l'on désire maintenant avoir deux services pour avoir respectivement le détail d'un contrat et la liste des contrats pour une personne donnée : 

Les mappings "*GET /contrats/{idContrat}*" et "*GET /contrats/{idPersonne}*" sont considérés comme strictement identiques, car ils correspondent tous deux au modèle : "*GET /contrats/{variable}*". 

Une requête telle que "*GET /contrats/14*" devient alors ambiguë et Spring lève une exception indiquant que plusieurs méthodes peuvent traiter la même URL (Ambiguous handler methods mapped). Pour éviter cette situation, chaque endpoint doit posséder une structure d'URI unique. Par exemple, la consultation d'un contrat par son identifiant peut être exposée via "*GET /contrats/{idContrat}*", tandis que la liste des contrats d'une personne sera préférablement exposée via GET "*/personnes/{idPersonne}/contrats*" ou, alternativement, via "*GET /contrats?idPersonne={idPersonne}*" ou encore "*/contrats/{idPersonne}/liste*". Cette approche garantit un routage non ambigu tout en respectant les bonnes pratiques de conception des API REST.

#### Génération 

Dans l'explorateur de modèles, aller au niveau du projet de modélisation ***[nom de l'application]-model***, se positionner sur le fichier de modélisation des entités ***[nom de l'application].soa*** et par un clic droit, faire apparaitre le menu de génération **Pacman** (Générateurs Cali). 

<div align="center">
  <img src="images/pcm-gen-soa-1.png" alt="Génération soa" width=600>
</div>

**Au niveau du projet du domaine (couche métier)** : 

• ***[package racine].domain.entities*** : Comme pour la couche de persistance, une classe parent est automatiquement générée pour les objets métiers. A l'inverse de la classe générée pour les entités, celle-ci ne contient aucune annotation et méthode pour gérer le cycle de vie des champs automatiques. Elle sert juste de conteneur pour mettre à disposition les différents attributs au niveau du DTO.

• ***[package racine].domain.entities.[nom du namespace]*** : Contient les implémentations des objets métier (le DTO) avec pour chaque objet une classe de type ***[nom du dto]DToImpl*** (ici *PersonneDtoImpl*). En plus des attributs et de leurs assesseurs, chaque objet métier généré contient automatiquement : 

  - Une méthode de validation pour les champs obligatoires ainsi que pour les champs qui ont des règles spécifiques issues de la modélisation (taille, pattern). 
  
```java
public PersonneDtoImpl validate() throws DemoValidationException {

	List<String> errors = new ArrayList<>();
	ValidatorUtils.checkMandatory("nom", nom, errors);
	ValidatorUtils.checkSize("nom", nom, 10, 30, errors);
	ValidatorUtils.checkMandatory("prenom", prenom, errors);

	if (!errors.isEmpty()) {
		throw new DemoValidationException(this, errors.toArray(new String[errors.size()]));
	}
	return this;
}
```

  - Une redéfinition de la méthode "*equals()*" 
  
```java
@Override
public boolean equals(Object obj) {
	if (this == obj) {
		return true;
	}

	if (!(obj instanceof PersonneDtoImpl)) {
		return false;
	}

	PersonneDtoImpl personne = (PersonneDtoImpl) obj;
	return Objects.equals(this.personne_id, personne_id)
			&& Objects.equals(this.nom, personne.nom) && Objects.equals(this.prenom, personne.prenom)
			&& Objects.equals(this.age, personne.age)
			&& Objects.equals(this.xtopsup, personne.xtopsup) && Objects.equals(this.xdmaj, personne.xdmaj)
			&& Objects.equals(this.xuuid, personne.xuuid);
}
```

  - Une redéfinition de la méthode "*hashCode()*" 
  
```java
@Override
public int hashCode() {
	return Objects.hash(this.personne_id, this.nom, this.prenom, this.age, this.xtopsup, this.xdmaj, this.xuuid);
}
```

  - Une redéfinition de la méthode "*toString()*" 
  
```java
@Override
public String toString() {
	return "PersonneDtoImpl { personne_id = " + this.personne_id
		+ "nom = " + this.nom + "prenom = " + this.prenom + "age = " + this.age
		+ "xtopsup = " + this.xtopsup + "xdmaj = " + this.xdmaj + "xuuid = " + this.xuuid + "}";
}
```

• ***[package racine].domain.port.adapters.[nom du namespace]*** : Contient les interfaces (ports) pour les services d'infrastructure (couche de persistance), avec pour chaque service modélisé une interface d'accès à l'implémentation (adapter). Il s'agit donc de l'accès au "*inbounds*", toutes les interfaces sont de type ***[nom du DTO]Provider***. 

❗ On parle ici de "Provider" car on considère que, pour la couche métier, l'accès à la couche de persistance est un service fourni. Par ailleurs à ce niveau le domaine n'a pas à savoir si la donnée provient d'une base de données, d'un fournisseur de mail, d'un fournisseur de services REST, etc... Cet accès est transparent à ce niveau, le métier sait uniquement qu'il peut récupérer des informations concernant l'entité qu'il est censé gérer, peu importe comment ces informations sont récupérées. 
 
On reprend ici l'ensemble des opérations modélisées au niveau du diagramme SOA.
    
```java
/**
 * Service de gestion des personnes.
 * 
 * @Author j.dupont
 */
 public interface GestionPersonnesProvider {
 
 /**
  * Cette méthode retourne la personne qui correspond à l'identifiant passé en
  * paramètre.
  * 
  * @param identifiant : L'identifiant pour la personne.
  *
  * @return Optional<PersonneDtoImpl> : La personne.
  */
  public Optional<PersonneDtoImpl> chercheParId(final Long identifiant);

  /**
   * Retourne la liste des personnes présentes en base.
   * 
   *
   * @return List<PersonneDtoImpl> : La liste de toutes les personnes présentes en base.
   */
   public List<PersonneDtoImpl> retourneTous();
}
```

• ***[package racine].domain.port.adapters.features.[nom du namespace]*** : Contient les interfaces (ports) pour l'appel des services métier par l'infrastructure, avec pour chaque service modélisé une interface d'accès à l'implémentation (adapter), ici le service REST. Il s'agit donc de l'accès au "*outbounds*", toutes les interfaces sont de type ***[nom du service]Service***. Avec la version actuelle de **Pacman**, ces interfaces on exactement le même code que l'interface pour l'accès au "Provider" de la couche de persistance (99% des cas d'utilisation).

• ***[package racine].domain.services.[nom du namespace]*** : Contient les implémentations des services métier (qui implémentent l'interface vue juste ci-dessus), avec pour chaque implémentation un service nommé ***[nom du service]ServiceImpl***.
  
```java
/**
 * Service de gestion des personnes.
 *
 * @Author j.dupont
 */
 // Start of user code 4a236703b9d5317c198dc3e3d6db3fc6
 @SuppressWarnings("unused")
 // End of user code
 @DomainService
 public class GestionPersonnesServiceImpl implements GestionPersonnesService {
  
   /** Règles de gestion associées. */
   private final GestionPersonnesRequirementImpl requirements = new GestionPersonnesRequirementImpl();
	  
   /** Le logger pour la classe. */
   private static final Logger LOG = LoggerFactory.getLogger(GestionPersonnesServiceImpl.class);
	  
   /** Interface de persistance. */
   private final GestionPersonnesProvider gestionPersonnesProvider;
	  
   // Start of user code 2234954db9958848e5c5f1c19fe4a482
   // End of user code
	  
   /**
    * Constructeur avec injection de la persistance.
    */
	public GestionPersonnesServiceImpl(final GestionPersonnesProvider gestionPersonnesProvider) {
	  this.gestionPersonnesProvider = gestionPersonnesProvider;
	}
	  
	/**
	 * Cette méthode retourne la personne qui correspond à l'identifiant passé en
	 * paramètre.
	 * 
	 * @param identifiant : L'identifiant pour la personne.
	 *
	 * @return Optional<PersonneDtoImpl> : La personne.
	 */
	 // Start of user code ea90c22bb8cac819a5c286613bb46870
	 // End of user code
	 @Override
	 public Optional<PersonneDtoImpl> chercheParId(final Long identifiant) {
	  
		// Appel des exigences en provenance de la modélisation
	    // Start of user code 1804fe669db8e4489d6be56c814e9b1d
	     
		// End of user code
		
		Optional<PersonneDtoImpl> personne = this.gestionPersonnesProvider.chercheParId(identifiant);

		// Start of user code 1f02d896fb99cca181e0d94fc20b42f2
		// End of user code
		 
		 return personne;
	 }

	 /**
	  * Retourne la liste des personnes présentes en base.
	  * 
	  *
	  * @return List<PersonneDtoImpl> : La liste des personnes présentes en base.
	  */
	  // Start of user code 0cef7902fd0827c082758b681c5b9e44
	  // End of user code
	  @Override
	  public List<PersonneDtoImpl> retourneTous() {

		// Appel des exigences en provenance de la modélisation
		// Start of user code b3cd801bacaa8215ea8b99cd493f3c64
		// End of user code

		List<PersonneDtoImpl> personnes = this.gestionPersonnesProvider.retourneTous();

		// Start of user code fc7467f7f1fb6f5cccd57590429003e4
		// End of user code

		return personnes;
    }
  }
```

Il s'agit de la classe "centrale" pour la manipulation des objets de l'application, afin d'être prise en compte par Spring, la classe est annoté "***@DomainService***": 
  
  - Par le bais de son interface "*GestionPersonnesService*", ce service est appelable par le service REST de l'infrastructure.
  - Par le biais de l'interface "*GestionPersonnesProvider*" (et l'injection dans le constructeur de son implémentation), ce service est capable d'appeler l'infrastructure pour avoir accès à la couche de persistance. Comme l'implémentation du fournisseur de persistance est au niveau de l'infrastructure, mais que son interface est définie au niveau du domaine, le domaine n'a pas à connaitre l'infrastructure et n'a donc aucune dépendance Maven sur le projet ***[nom de l'application]-server*** 
 
Par ailleurs, une classe ***[nom du service]RequirementsImpl*** est aussi automatiquement générée (même si aucune règle de gestion n'a été préalablement modélisée, dans ce cas le corps est vide). Cette classe contient l'ensemble des règles qui ont été attachées au service. Comme dans le cas de l'application "demo" une règle concernant le contrôle de l'âge a été préalablement positionnée sur l'opération, le code généré par défaut pour cette classe est donc le suivant : 

```java
public class GestionPersonnesRequirementImpl {

	/**
	 * La personne doit être majeure.
	 */
	@Requirement(RequirementsEnum.REQ_PERSONNE_AGE)
	// Start of user code 1b38da379e5345c55bdffa8f819e2607

	public void exigenceREQ_PERSONNE_AGE() {

		throw new DemoNotImplementedException(
				"La règle de gestion : La personne doit être majeure n'a pas été implémentée.");
	}

	// End of user code

	// Start of user code 5b1f0e7b5b1a0ffc337957baef521227
	// End of user code
}
```
C'est au développeur d'implémenter le code pour la règle de gestion (on peut par ailleurs constater que c'est la totalité de la méthode qui est positionnée entre balises de type "*user code*" car le générateur ne peut connaitre par avance les paramètres entrants et sortants pour la règle de gestion. Ainsi dans le cas (très simple) de la précédente modélisation l'implémentation pourrait être la suivante : 

```java
public boolean exigenceREQ_PERSONNE_AGE(final PersonneDtoImpl personne) {
   return personne.getAge() >= 18;
}
```

Ou encore : 

```java
public void exigenceREQ_PERSONNE_AGE(final PersonneDtoImpl personne) {
   if (personne.getAge() < 18) {
      throw new RuntimeException("La personne doit avoir plus de 18 ans");
   }
}
```
Pour intégrer la règle de gestion, c'est encore une fois au développeur de coder l'appel à l'emplacement désiré au sein de l'implémentation de son service (avant ou après l'appel selon la règle) et d'effectuer les actions nécessaires en fonction du retour de ladite règle. 

Par exemple : 

```java
@Override
@Requirement(value = { RequirementsEnum.REQ_PERSONNE_AGE })
public PersonneDtoImpl chercheParId(final Long identifiant) {

   // Appel des exigences en provenance de la modélisation
   // requirements.exigenceREQ_PERSONNE_AGE();

   // Start of user code 1804fe669db8e4489d6be56c814e9b1d
   // End of user code

   PersonneDtoImpl personne = this.gestionPersonnesProvider.chercheParId(identifiant);

   // Start of user code 1f02d896fb99cca181e0d94fc20b42f2
   // On lance diretement l'exception qui va effectuer un traitement particulier 
   // si la personne retournée n'est pas majeure
   requirements.exigenceREQ_PERSONNE_AGE(personne);
   // End of user code

   return personne;
}
```

Ou encore : 

```java
// Start of user code 1f02d896fb99cca181e0d94fc20b42f2
if (!requirements.exigenceREQ_PERSONNE_AGE(personne)) {
   // On ajoute un message indiquant que la personne retournée n'est pas majeure....
}
// End of user code
```

Voici donc un bref schéma récapitulatif qui permet de mieux appréhender l'ensemble de traitements lors de l'appel d'un service métier : 
  
<div align="center">
  <img src="images/pcm-gen-soa-2.png" alt="Génération soa" width=600>
</div>

 • ***[package racine].domain.port.adapters.stub.[nom du namespace]*** (TESTS) : Au niveau des tests unitaires, le domaine doit pouvoir fonctionner en totale autonomie (il ne s'agit pas ici de tests d'intégration mais bien de tests métier). Dans cette optique une classe bouchon (stub) ***[nom du service]StubImpl*** est automatiquement générée pour chaque entité afin de remplacer la couche de persistance. Par défaut, toutes les méthodes renvoient une "***NotImplementedException***". C'est au développeur d'implémenter son propre jeu de test.

```java
@StubService
public class GestionPersonnesProviderStubImpl implements GestionPersonnesProvider {
   
   /**
    * Cette méthode retourne la personne qui correspond à l'identifiant passé en 
    * paramètre.
    * 
    * @param identifiant : L'identifiant pour la personne.
    *
    * @return Optional<PersonneDtoImpl> : La personne.
    */ 
   @Override
   public Optional<PersonneDtoImpl> chercheParId(final Long identifiant) {

	// Start of user code 3526af85e72642a68569bcae02d07e77
	throw new DemoNotImplementedException(
			"Le test n'a pas été implémenté pour le stub : GestionPersonnesServiceImpl");

	// End of user code
  }
  etc...
}
```

❗ Le stub implémente toujours la même interface que l'implémentation de production, afin d'être pris en compte par Spring, il est annoté "***@StubService***".     
   
• ***[package racine].domain.services.[nom du namespace]*** (TESTS) : Contient les classes Junit de test métier ***[nom du service]ServiceTestImpl*** pour les services. Chaque service bénéficie de sa propre classe de test. Non implémentée par défaut, c'est au développeur de réaliser le codage nécessaire pour effectuer l'ensemble de ses propres tests métier.
   
```java
@ExtendWith(GestionPersonnesServiceParamResolver.class)
public class GestionPersonnesServiceTestImpl {

   @Test
   public void chercheParId(final GestionPersonnesServiceImpl gestionPersonnes) {

	// Start of user code 3526af85e72642a68569bcae02d07e77

	throw new DemoNotImplementedException(
			"Le test n'a pas été implémenté pour le service : GestionPersonnesServiceImpl");

	// End of user code
   }
   etc...
}
```

•  ***[package racine].domain.services.resolvers.[nom du namespace]*** (TESTS) : Contient les classes de résolution ***[nom du service]ParamResolver*** pour les Stubs de chaque service dans le cadre des tests. Il s'agit d'une petite classe technique qui permet à JUnit d'injecter le Stub à la place du fournisseur initial ("Provider") de la couche d'accès à la persistance.

**Au niveau du projet du serveur (couche infrastructure)** : 

C'est au niveau du projet infrastructure que se situe la plus grande partie du code généré. Vont être générés, les services REST, les services de persistance (pour la majorité un accès à la base de données) et les différentes couches techniques qui permettent la communication et le partage des objets métier entre les différentes couches (surplus de code inhérent à l'architecture hexagonale). Comme vu précédemment, il a été décidé pour plus de lisibilité, de séparer la couche "globale" infrastructure en deux : infrastructure et application.

• ***[package racine].infra.adapters.[nom du namespace]*** : Contient l'ensemble des classes pour l'implémentation des services de persistance. Chaque service métier bénéficie de son service de persistance ***[nom du service]JpaProviderImpl*** qui lui permet de coder ses accès à la base de données, grâce au "Repository" qui a été généré au niveau de la demande de génération de la couche de persistance (voir plus haut) et qui est automatiquement injectée dans le service. La classe est annotée "***@AdapterService***" pour être prise en compte par Spring.
  
```java
@AdapterService
public class GestionPersonnesJpaProviderImpl implements GestionPersonnesProvider {

	 // Start of user code 2129864a49adcaa3a812f92be467bf4e
	 // End of user code

	 /** Gestionnaires de persistance disponibles. */
	 final PersonneRepository personneRepository;

	 /**
	  * Constructeur.
	  */
	  @Autowired
	  public GestionPersonnesJpaProviderImpl(final PersonneRepository personneRepository) {

		this.personneRepository = personneRepository;

		// Start of user code 2e3e969fd52202f4f94ef7456a361c15
		// End of user code
	  }
	etc...
}
```

❗ A ce niveau dans l'application, il aurait été possible de simplement positionner une annotation "***@Service***" ou "***@Component***" puisque l'infrastructure est sous Spring mais il a été noté des effets de bord avec les couches de test, et de manière générale, il a été considéré comme plus homogène que l'ensemble des couches aient des annotations spécifiques projet, mais enregistrée auprès de Spring.
  
❗ Bien noter le commentaire "Gestionnaires..disponibles", en effet, par défaut **Pacman** va prendre le gestionnaire spécifiquement dédié à l'entité, mais si des relations avec d'autres entités sont trouvées, les gestionnaires de ces entités référencées sont alors eux aussi récupérés et mis à disposition.
  
Chaque implémentation d'opération modélisée est découpée en deux méthodes, la méthode d'accès, qui implémente celle de l'interface et qui est chargée des opérations de copie entre les objets, et la méthode d'invocation qui contient l'appel à la couche de persistance. Comme toujours (lorsque la modélisation ne permet pas d'effectuer la totalité de la génération), la méthode d'invocation renvoie toujours une exception de type "***NotImplementedExcption***".
  
```java
  /**
	 * Cette méthode retourne la personne qui correspond à l'identifiant passé en
	 * paramètre.
	 * 
	 * @param identifiant : L'identifiant pour la personne.
	 *
	 * @return Optional<PersonneDtoImpl> : La personne.
	 */
	@Override
	public Optional<PersonneDtoImpl> chercheParId(final Long identifiant) {

		// Start of user code 3526af85e72642a68569bcae02d07e77
		// End of user code

		Optional<PersonneEntityImpl> entity = chercheParId_invoke(identifiant);
		if (entity.isPresent()) {
			return Optional.of(PersonneMapper.toDto(entity.get()));
		}
		return Optional.empty();
	}

	/**
	 * Cette méthode retourne la personne qui correspond à l'identifiant passé en
	 * paramètre.
	 * 
	 * @param identifiant : L'identifiant pour la personne.
	 *
	 * @return Optional<PersonneDtoImpl> : La personne.
	 */
	private Optional<PersonneEntityImpl> chercheParId_invoke(final Long identifiant) {

		// Start of user code 0d7aeafd27536987cf0cf491de14ca07

		throw new DemoNotImplementedException("La méthode 'chercheParId' n'a pas été implémentée");

		// End of user code
	}

	/**
	 * Retourne la liste des personnes présente en base.
	 * 
	 *
	 * @return List<PersonneDtoImpl> : La liste des personnes présentes en base.
	 */
	@Override
	public List<PersonneDtoImpl> retourneTous() {

		// Start of user code 1f82841b68b9a27af5cfcf572412847c
		// End of user code

		return retourneTous_invoke().stream().map(o -> PersonneMapper.toDto(o)).collect(Collectors.toList());
	}

	/**
	 * Retourne la liste des personnes présentes en base.
	 * 
	 *
	 * @return List<PersonneDtoImpl> : La liste des personnes présentes en base.
	 */
	private List<PersonneEntityImpl> retourneTous_invoke() {

		// Start of user code ac726b97d06e0252fbb02a99667258b7

		throw new DemoNotImplementedException("La méthode 'retourneTous' n'a pas été implémentée");

		// End of user code
	}
```
  
Dans le cas spécifique de l'application "demo" et selon la modélisation effectuée, il s'agit pour ces deux opérations de simples opérations de type CRUD, il est donc possible de réaliser très simplement l'implémentation suivante pour les deux méthodes d'invocation : 
  
```java
private Optional<PersonneEntityImpl> chercheParId_invoke(final Long identifiant) {

	// Start of user code 0d7aeafd27536987cf0cf491de14ca07
	return this.personneRepository.findById(identifiant);
	// End of user code     
}
	
private List<PersonneEntityImpl> retourneTous_invoke() {

	// Start of user code ac726b97d06e0252fbb02a99667258b7
	return this.personneRepository.findAll();
	// End of user code
}
```

• ***[package racine].infra.entities.mappers.[nom du namespace]*** : Au niveau de l'implémentation de la couche de persistance ***[nom du service]JpaProviderImpl*** il a été possible de voir que la classe faisait appel à une méthode de mappeur (en locurrence "*PersonneMapper.toDto(o)*"). Ce package contient l'ensemble des mappeurs qui permettent pour chaque entité, la recopie des données vers un objet métier et celle de l'objet métier vers l'entité. Ceci est effectué à l'aide des deux méthodes implémentées : "***toDto(..)***" et "***toEntity()***". 
 
Chaque mappeur contient un code très simple qui permet cette copie, voici par exemple le code pour la création de l'objet métier, il s'agit du code le plus complet car la seule méthode à effectuer consiste à la recopie des champs automatiques (pour rappel, les champs automatiques ne redescendent pas et ne montent pas plus haut que la couche métier) : 
  
```java
public static PersonneDtoImpl toDto(final PersonneEntityImpl entity) {
	if (null == entity) {
		return null;
	}
	PersonneDtoImpl dto = new PersonneDtoImpl();

	try {

		dto.setPersonne_id(entity.getPersonne_id());
		dto.setNom(entity.getNom());
		dto.setPrenom(entity.getPrenom());
		dto.setAge(entity.getAge());
		dto.setXtopsup(entity.getXtopsup());
		dto.setXdmaj(entity.getXdmaj());
		dto.setXuuid(entity.getXuuid());

		// Start of user code 856cc109a8cab6eb0a3676613acc6f8f
		// End of user code

	} catch (Exception e) {
		throw new DemoMapperException("Impossible de mapper la classe : PersonneDtoImpl");
	}
	return dto;
}
```

❗ Dans le cas du mapping d'un DTO vers un objet de la couche de persistance (Entity), il est possible selon la modélisation utilisateur que certaines données n'existent pas au niveau de la couche de persistance. En effet, un objet de la couche métier peut avoir des attributs qui ont été rajoutés au niveau de sa définition dans le fichier "*.soa*" et qui n'existent donc pas au niveau de l'entité, de même il est possible qu'une nouvelle référence soit appliquée entre plusieurs objets métier. 

Dans ce cas, ces attributs (ou références) sont considérés obligatoirement comme des champs calculés et doivent avoir la métadonnée "*COMPUTED*" (ceci est contrôlé lors de la validation du modèle). Lors de la génération de la couche de mapping, ces champs sont alors positionnés au niveau des balises de type "*user code*" et sont initialisés avec la valeur "*null*" par défaut. Libre au développeur de positionner le code adéquat pour renseigner ces données. Afin de ne pas oublier ces initialisations, un "*TODO*" est automatiquement positionné sur chaque ligne à traiter, il est alors possible de consulter la liste du reste à faire au niveau de la vue "*Tasks*".

Il est par ailleurs tout à fait recommandé de ne pas initialiser ces champs au niveau de la couche de mapping mais plutôt au niveau de la couche métier dans le projet "***[Nom de l'application]-domain***". Libre au développeur de positionner son code la ou il le souhaite...

```java
try {
    dto.setCommune_id( entity.getCommune_id());
    dto.setVersion(entity.getVersion());
    dto.setMaj(entity.getMaj());
    dto.setCode(entity.getCode());
    dto.setLibelle(entity.getLibelle());
    dto.setPaysCode(entity.getPaysCode());
    dto.setRegionCode(entity.getRegionCode());
    dto.setDeptCode(entity.getDeptCode());
        
    // Start of user code 71449f91c18802e1e99374941eb51e45
    dto.setDept_departements(DeptMapper.toDto(null));// TODO Champ calculé à initialiser.
    // End of user code
        
} catch (Exception e) {
    throw new PackappliMapperException("Impossible de mapper la classe : CommuneDtoImpl");
}
```

Bien, noter par ailleurs que cette distinction n'existe pas au niveau des mappeurs "*dto<->xto*" puisque le xto s'appuie obligatoirement sur l'objet métier et qu'enfin, rien n'est écrit au niveau du mapping "*dto->entity*" puisque par définition le champ n'existe pas au niveau de la couche de persistance.
       
• ***[package racine].app.adapters.controllers.[nom du namespace]*** : Contient les points d'entrée (sous forme de services REST dans le cas de **Pacman**) pour les différents service ("*outbounds*" au niveau de l'architecture REST). Chaque service ***[nom du service]ControllerImpl*** fait appel à  l'interface en provenance du domaine ***[nom du service]Feature*** dont l'injection de l'implémentation est effectuée dans le constructeur par le framework Spring : 
  
```java 
@Controller
@RequestMapping("/v0/api/personnes")
@Tag(name = "GestionPersonnes", description = "Service de gestion des personnes.")
// Start of user code 5279f4e79131b3bfeb4c9f26a960106d
// End of user code
class GestionPersonnesControllerImpl {

	/**
	 * Interface service métier.
	 */
	private final GestionPersonnesService gestionPersonnes;

	/**
	 * Constructeur.
	 */
	@Autowired
	public GestionPersonnesControllerImpl(final GestionPersonnesService gestionPersonnes) {
		this.gestionPersonnes = gestionPersonnes;
	}
}
```
  
Le code est ici standard et ne mérite pas d'explication particulière. L'URI est ici branchée sur "*/v0/api/personnes*" selon les différents éléments de modélisation (pour la version on prend toujours uniquement le numéro majeur précédé de la lettre "v"). Au niveau des opérations modélisées, le générateur passe toujours par un monteur pour la réponse, ce qui permet à la fois d'avoir l'ensemble du code d'appel entièrement généré et de laisser la possibilité au développeur de rajouter des informations supplémentaires au niveau des balises de type "*user code*". La description Open Api est, elle aussi, automatiquement générée.

Pour la première opération de recherche par identifiant, comme il est possible de ne pas avoir d'enregistrement et qu'une "*fault*" a été modélisée, cela permet d'avoir un message personnalisé en cas d'erreur fonctionnelle. 
  
❗ La documentation Open Api a été volontairement retirée du code généré afin de limiter le nombre de lignes et, dans un premier temps, se focaliser uniquement sur l'appel des différents services.
   
```java 
/**
 * Cette méthode retourne la personne qui correspond à l'identifiant passé en
 * paramètre.
 * 
 * @param identifiant : L'identifiant pour la personne.
 *
 * @return Optional<PersonneDtoImpl> : La personne.
 */
// Start of user code ea90c22bb8cac819a5c286613bb46870
// End of user code
@GetMapping(value = "/{id}", produces = "application/json;charset=utf8")
public ResponseEntity<PersonneXtoImpl> chercheParId(@PathVariable(name = "id", required = true) Long identifiant) {

	ResponseEntity.BodyBuilder responseBuilder = ResponseEntity.status(200);

	// Start of user code 3526af85e72642a68569bcae02d07e77

	// End of user code

	return this.gestionPersonnes.chercheParId(identifiant).map(o -> responseBuilder.body(PersonneMapper.toXto(o)))
			.orElseThrow(() -> new DemoNotFoundException(404, "La personne n'a pas été trouvée."));
}

/**
 * Retourne la liste des personnes présentes en base.
 * 
 *
 * @return List<PersonneDtoImpl> : La liste des personnes présentes en base.
 */
// Start of user code 0cef7902fd0827c082758b681c5b9e44
// End of user code
@GetMapping(produces = "application/json;charset=utf8")
public ResponseEntity<List<PersonneXtoImpl>> retourneTous() {

	ResponseEntity.BodyBuilder responseBuilder = ResponseEntity.status(200);

	// Start of user code 1f82841b68b9a27af5cfcf572412847c

	// End of user code

	return responseBuilder.body(this.gestionPersonnes.retourneTous().stream().map(o -> PersonneMapper.toXto(o))
			.collect(Collectors.toList()));
}
```
   
❗ Il est à remarquer que les objets métier ne sont jamais envoyés au client, il sont avant recopiés dans des objets sérialisés de type ***[nom du dto]XtoImpl***.

• ***[package racine].app.entities.mappers.[nom du namespace]*** : Contient les mappeurs pour effectuer les conversions entre les objets métier et les objets sérialisés. Le code est similaire à celui des mappeurs de la couche d'infrastructure.

• ***[package racine].app.entities.[nom du namespace]*** : Contient la liste des objets sérialisés qui seront envoyés vers ou en provenance du client. A noter simplement qu'il est possible à ce niveau de positionner des annotations spécifiques JSON afin de masquer des champs, spécifier un nom particulier pour l'attribut, etc...
  
```java
/** Le nom de la personne. Cette donnée est obligatoire. */
// Start of user code aee37c30f5d091a495526f636a3527bb
@JsonProperty("nom")
// End of user code
private String nom;
```
• ***[package racine].[nom de l'application]TestConfig*** (TESTS) : Classe de configuration pour les tests d'intégration au niveau serveur. Cette classe contient l'ensemble des filtres pour pouvoir basculer entre les tests effectués avec l'aide de la base de données embarquée H2 ou des bouchons (Stubs) qui permettent justement de se passer de cette dernière de de spécifier un jeu de données particulier pour des tests ponctuels. 

Par défaut le code de cette classe est le suivant (le corps est vide, il s'agit juste de positionner l'ensemble des annotations de configuration pour la prise en compte des classes de persistance) : 

```java
@TestConfiguration
@ComponentScan(basePackages = { "fr.demo" }, includeFilters = {
		@ComponentScan.Filter(type = FilterType.ANNOTATION, classes = { DomainService.class, StubService.class, AdapterService.class }) }, excludeFilters = {
		@ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = {}) })
public class DemoTestConfig {
}
```
Avec ce code, on demande au framework Spring de prendre en compte les annotations du domaine pour le scan des différentes classes à injecter et par ailleurs, une liste de classes à exclure est mise à disposition par le biais du mot-clé : ***excludeFilters***. Cette liste de classe est automatiquement générée par **Pacman** et, après génération, sont présents l'ensemble des Stubs (bouchons). Par défaut tous les tests sont automatiquement joués avec la base de données. 

Dans le cas du projet d'exemple, comme il n'y a qu'un seul service de modélisé, c'est le bouchon ***GestionPersonnesProviderStubImpl*** qui est évincé de l'injection. Comme Spring ne trouve plus qu'une seule classe éligible, il va injecter uniquement la classe pour la couche de persistance JPA, à savoir : ***GestionPersonnesJpaProviderImpl***.

```java	
excludeFilters = {
	    @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = {
		GestionPersonnesProviderStubImpl.class }) })
```
Si le développeur souhaite basculer sur le (ou les) bouchon(s), il suffit alors de modifier la liste et de remplacer la classe bouchon par son homologue, la classe de gestion de la persistance JPA.

❗ A noter que cette classe est recréée à chaque demande de génération pour la couche soa, pour l'instant il n'a pas été considéré comme justifié de positionner des balises de type 'user code'. A voir dans le futur si ce besoin s'avère nécessaire.

#### Tests

• ***[package racine].app.adapters.[nom du namespace]*** : Contient la liste des classes de test d'intégration pour chaque service REST. Chaque classe ***[nom du service]ServiceTestImpl*** permet de lancer le serveur et d'effectuer un appel REST avec des informations par défaut. Suite à la génération, on vérifie si le code de retour du service est bien celui attendu et le test est alors validé. Le développeur, à l'aide des balises de type "*user code*" peut toujours ajouter à sa guise autant d'éléments que nécessaires pour complexifier ses propres cas de test. 

A l'aide de l'annotation "***@TestPropertySource***" on demande à Spring de prendre le fichier de configuration "***test.properties***" au lieu de la configuration de production "***application.properties***", on demande le chargement et l'initialisation de la base de données. Toujours de la même manière, les différentes ressources sont injectées par le biais du constructeur.
  
```java
@AutoConfigureMockMvc
@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@TestPropertySource(locations = "classpath:tests.properties")
public class GestionPersonnesServiceTestImpl extends DemoTestAbs {

	/**
	 * Instance de {@link MockMvc} pour effectuer des requêtes HTTP simulées dans
	 * les tests.
	 */
	private MockMvc restHelper;

	/**
	 * Instance de {@link GestionPersonnesProvider} qui est utilisée pour gérer les
	 * opérations de persistance au niveau des tests.
	 */
	@SuppressWarnings("unused") // Pour l'instant.
	private GestionPersonnesProvider provider;

	/**
	 * Instance de {@link ObjectMapper} utilisée pour gérer les opérations de
	 * conversion entre une entité et json.
	 */
	ObjectMapper objectMapper;

	/**
	 * Constructeur.
	 */
	@Autowired
	GestionPersonnesServiceTestImpl(final DataSource dataSource, final GestionPersonnesProvider provider,
			final MockMvc restHelper, final ObjectMapper objectMapper) {

		this.provider = provider;
		this.objectMapper = objectMapper;
		this.restHelper = restHelper;
		initSql(dataSource);
	}
  etc...
}
```

A partir du moment ou la génération de la couche de service a été effectuée, il est possible (après avoir implémenté le code de la couche de persistance au niveau de la classe ***[nom du service]JpaProviderImpl***) d'attaquer directement les tests d'intégration qui permettent de valider la globalité de la chaine. 

❗ Il est important de noter que si les tests sont lancés alors que l'implémentation de la classe de persistance n'a pas encore été effectuée, les tests renvoient (au niveau JUnit) un retour positif mais le détail des tests est, quant à lui, négatif :  

<img src="images/pcm-test-soa-1.png" alt="Tests d'intégration">

Cela est du à la présence par défaut de l'annotation "***@Disabled("En attente de l'implémentation de la couche de persistance")***" positionnée par défaut sur chaque test. Ne pas oublier d'enlever cette annotation une fois que les tests sont implémentés. A voir si cette annotation sera conservée dans le future, mais cela évite d'être en erreur sur un serveur d'intégration continue alors qu'en fait, la chaine est valide (sur 90% du code que l'on désire tester) hormis une simple problématique de récupération des données non encore implémentée (ce qui en soit n'est pas considéré comme une erreur). 

Cela est donc laissé au choix des développeurs qui peuvent, suite à la première génération, supprimer de suite cette annotation s'ils désirent que les tests soient en erreur.

Au niveau des tests, comme précisé ci-dessus et par défaut, le code généré pose juste la structure d'appel de base et vérifie simplement si le code de retour du service est bien celui attendu. Si cela est le cas, le test est alors considéré comme validé.

```java
@Test
// Start of user code b9016888c594d13644084667286bfe9c
@Disabled("En attente de l'implémentation de la couche de persistance")
// End of user code
public void retourneTous() throws Exception {

	// Start of user code bd802d7d3e35db7077c719c62b551092
	// End of user code

	/** Le statut attendu suite au test. */
	int expectedStatus = 200;

	restHelper.perform(get("/v0/api/personnes").contentType("application/json"))

			// Start of user code 6446dd56a2bc98c406960c0c3f2f9d1a
			// End of user code

			.andExpect(status().is(expectedStatus));
}
```
❗ Dans le cas de recherche par identifiant, afin d'éviter une complexité technique au niveau des générateurs (à ce niveau il n'est plus possible (complexe) de distinguer la clé primaire pour l'objet métier), ce champ est donc initialisé à 0L comme tout champ de type "Long". Or pour rappel, au niveau des scripts d'initialisation la valeur de la clé primaire comment à 1000L pour éviter les collisions avec les éventuels ajouts de tuples par le développeur. Il ne faut donc pas oublier de positionner la valeur "manuellement" à 1000L sous peine de faire échouer le test avec une exception de type "***NotFoundException***". 

<img src="images/pcm-test-soa-3.png" alt="Tests d'intégration">

C'est donc au développeur d'ajouter l'ensemble des attendus nécessaires pour compléter et consolider le test de base (si nécessaire). Une fois la couche de persistance complétée, les tests doivent êtres positifs.  

<img src="images/pcm-test-soa-2.png" alt="Tests d'intégration">

### Génération du peuplement de la base 

Dans la cas d'un projet fournisseur de services, il est possible de peupler automatiquement la base de données avec des informations de type "Random" mais cohérentes et lisibles pour le développeur. Cette fonctionnalité peut être utilisée pour : 

- La facilitation des phases de développement et de test de l'application.

- Le développement de projets de démonstration avec une base H2 embarquée.

- Le développement d'un projet de type fronted appelant la librairie. Le développeur peut ainsi avoir des données à afficher dans ses écrans en cours de développement, sans pour autant avoir à installer une base de données externe et la peupler "à la main". 

#### Génération

Dans l'explorateur de modèles, aller au niveau du projet de modélisation ***[nom de l'application]-model***, se positionner sur le fichier de modélisation des entités ***[nom de l'application].entity*** et par un clic droit, faire apparaitre le menu de génération **Pacman** (Générateurs Cali). 

<div align="center">
  <img src="images/pcm-gen-entity-4.png" alt="Génération population entity" width=600>
</div>

• ***[package racine].infra*** : En supplément de la classe abstraite pour l'ensemble des entités et des classes de gestion pour le côté transactionnel, une nouvelle classe **[Nom de l'application]DbPopulateImpl** est générée. Cette classe est activée au lancement du serveur si la propriété "**spring.populate.faker.enabled**" (au niveau du fichier de configuration **application.properties**) est activée avec la valeur "**true**".

Pour chaque entité une méthode est créé, avec en paramètres les autres entités si l'objet traité est une grappe d'objets plus ou moins complexe. 

```java
PersonneEntityImpl personnePopulate() {
	PersonneEntityImpl personne = new PersonneEntityImpl();

    // Liste des attributs à recopier dans la zone réservée.

	// personne.setNom(faker.lorem().characters(5, 20));
	// personne.setPrenom(faker.lorem().characters(5, 20));
	// personne.setTel(faker.lorem().characters(5, 20));
	// personne.setMail(faker.lorem().characters(5, 20));
	// personne.setVille(faker.lorem().characters(5, 20));
	// personne.setCodePostal(faker.lorem().characters(5, 20));
	// personne.setLogin(faker.lorem().characters(5, 20));
    ...
    
    // personne.setPersonne_aPourDemarches(new
	// HashSet<>(randomElements(demarcheList,nbRelations)));
	
	// Start of user code cf79eb27d3d3d239876f4f42e3789192
	
	personne.setNom(faker.lorem().characters(5, 20));
	personne.setPrenom(faker.lorem().characters(5, 20));
	personne.setTel(faker.lorem().characters(5, 20));
	personne.setMail(faker.lorem().characters(5, 20));
	personne.setVille(faker.lorem().characters(5, 20));
	personne.setCodePostal(faker.lorem().characters(5, 20));
	personne.setLogin(faker.lorem().characters(5, 20));
	...
	
	// End of user code

	return personne;
}
```

❗ Pour le peuplement des références, l'initialisation repose sur la génération de données aléatoires et leur persistance en base de données au moyen des repositories associés aux entités. La séparation entre la création des entités et l'établissement de leurs relations permet notamment de limiter les risques de récursivité lors de la construction des objets.

Le processus d'initialisation se déroule en plusieurs étapes :

- **Préparation des données** : création d'un ensemble d'entités préalables, stockées en mémoire afin de constituer un réservoir de données utilisables pour établir les relations entre les entités.

- **Génération des entités** : création des entités à enregistrer, avec des valeurs générées aléatoirement pour leurs attributs.

- **Établissement des relations** : les relations peuvent être renseignées à partir des entités disponibles dans le réservoir, en tenant compte des contraintes du modèle de données.

- **Persistance** : enregistrement des entités générées au moyen des repositories de persistance.

Le jeu de données est constitué au démarrage de l'application, avant la création des entités destinées à être enregistrées en base de données.

Pour chaque type d'entité du modèle, un ensemble de "**nbDefaultEntitiesStock**" instances est généré et conservé en mémoire dans des listes dédiées. Ces instances constituent un réservoir d'entités de référence dans lequel les méthodes de génération peuvent puiser pour établir les relations entre les objets.

```java
/** Nombre de lignes à créer dans la base de données. */
private final int nbEntities = 10;

/** Nombre de lignes pour le stock dans lequel piocher les relations. */
private final int nbDefaultEntitiesStock = 50;

/** Nombre d'entités à enregistrer pour chaque relation. */
private final int nbRelations = 5;
```

La variable "**nbEntities**" indique le nombre d'occurrences à enregistrer pour chaque entité et la variable "**nbRelations**" permet de définir le nombre d'occurrences à enregistrer pour chaque entité qui est en relation avec une autre entité. 

Chaque liste est alimentée indépendamment des autres. Les entités sont créées sans renseigner leurs relations, afin de disposer d'objets préalablement construits et de limiter les risques de récursivité lors de la génération des données.

Lors de la création des entités destinées à être enregistrées, les relations peuvent être établies en sélectionnant aléatoirement une ou plusieurs entités dans les listes correspondantes. Une même entité du réservoir peut ainsi être associée à plusieurs entités générées. Les sélections étant indépendantes, une même entité peut également être sélectionnée plusieurs fois pour une même relation.

Le nombre d'entités présentes dans le réservoir est indépendant du nombre d'entités à enregistrer en base de données. Il permet de disposer d'un ensemble suffisamment large de références pour diversifier les associations entre les objets générés (ici par exemple pour constituer un stock d'adresses et de démarches).


```java
private void listEntitiesPopulate() {
   IntStream.range(0, nbDefaultEntitiesStock).forEach(i -> {
      adresseList.add(adressePopulate());
      demarcheList.add(demarchePopulate());
   });
}
```

Ce jeu de données constitue un stock intermédiaire destiné à la génération des relations. Il ne correspond pas directement aux données enregistrées en base de données : seules les entités explicitement transmises aux repositories sont persistées.

L'idée et le but de la génération est donc au départ, d'avoir un code de base qui compile et activable immédiatement : 

```java
@PostConstruct
public void populate() {
   if (!populateEnabled)
      return;

   IntStream.range(0, nbEntities).forEach(i -> {
   
    // personneRepository.save(personnePopulate());

	// Start of user code f1399e649e5189a1b6ddbc2110423d17
	
	personneRepository.save(personnePopulate());
	
	// End of user code

	// Start of user code e679aa86ca55b033b965ba72500dbe92
	// End of user code
   });
}
```

Ainsi dans une relation (0,\*) entre une *personne* et ses démarches, une *personne* a une liste de démarches, et ( pour le bidirectionnel Hibernate ), une *démarche* porte sur instance de *personne*. 
Il est possible d'enregistrer une personne sans démarche en laissant le code par défaut. 

Puis on peut enregistrer la démarche pour la personne nouvellement crée en copiant le code en commentaire de la manière suivante ...

```java
PersonneEntityImpl personne = new PersonneEntityImpl();

// Start of user code cf79eb27d3d3d239876f4f42e3789192

personne.setNom(faker.lorem().characters(5, 20));
personne.setPrenom(faker.lorem().characters(5, 20));
personne.setTel(faker.lorem().characters(5, 20));
personne.setMail(faker.lorem().characters(5, 20));
personne.setVille(faker.lorem().characters(5, 20));
personne.setCodePostal(faker.lorem().characters(5, 20));
personne.setLogin(faker.lorem().characters(5, 20));

personne.setPersonne_aPourDemarches(new HashSet<>(randomElements(demarcheList,nbRelations)));
	
// End of user code

return personne;
```

❗ Encore une fois, il est important de comprendre que les générateurs de code ne peuvent pas, à eux seuls, produire un code entièrement finalisé pour le peuplement de la base de données. En effet, l'utilisation d'Hibernate avec des relations bidirectionnelles entre les entités peut entraîner des références circulaires lors de la création et de la persistance des objets. Chaque entité peut alors référencer une autre entité qui, à son tour, référence la première, provoquant une boucle infinie lors du parcours des relations. 

Cette situation peut notamment conduire à une "*StackOverflowError*". Une intervention humaine reste donc nécessaire pour maîtriser le parcours des relations, contrôler les opérations de persistance et garantir un peuplement fiable de la base de données. Il reste donc un travail potentiellement important (selon la taille de la modélisation) afin de finaliser le code de peuplement pour la base.

Cependant, tout l'intérêt de ce générateur (par rapport à un script SQL) est de pouvoir afficher facilement des données compréhensibles pour l'utilisateur, même en phase de développement ou pour des démonstrations. Il est par ailleurs nécessaire de modifier le code par défaut afin de coller au code métier. Pour cela se reporter aux différentes fonctionnalités de la librairie DataFaker.


#### Tests

- Bien vérifier que la variable "**spring.populate.faker.enabled**" est à la valeur "**true**".

- Démarrer le serveur.

### ➕ Gestion des champs automatiques
---
Il a été brièvement évoqué la notion de champs automatiques précédemment (au niveau de la modélisation des entités) mais l'objectif de ce paragraphe est d'entrer plus en profondeur dans la classe de gestion pour l'ensemble de ces champs. A chaque demande de génération de la couche de persistance, c'est la classe ***[package racine].infra.[nom de l'application]EntityAbs*** qui est recréée et qui centralise la gestion des champs automatiques. A chaque demande de génération pour la couche de service, c'est la classe ***[package racine].domain.entities.[nom de l'application]EntityAbs*** qui est recréée et qui centralise les attributs pour mise à disposition au niveau des différents objets métier.

#### Champs prédéfinis

Comme précité; il existe trois types de champs automatiques "prédéfinis" qui sont respectivement les champs : 

- **Xtopsup** : gère la suppression logique des entités dans le cas ou la base de données ne doit pas permettre la suppression physique des informations. Cet indicateur, sous la forme d'un booléen, est piloté automatiquement par Spring Data à l'aide des annotations suivantes au niveau de chaque entité : 
```java
@SQLDelete(sql = "UPDATE SCH.TBL_PERSONNE SET xtopsup = true WHERE TBL_PERSONNE_ID = ?")
@SQLRestriction("xtopsup = false")
```
  ❗ Ces annotations sont pour l'instant positionnées au niveau de chaque entité et non au niveau de la classe parent (commune à l'ensemble des entités) afin d'apporter plus de flexibilité si toutefois une entité échappe à cette règle. A voir si plus tard cela est véritablement utile et si cette solution est toujours pérenne.

- **Xdmaj** : La dernière date de mise à jour pour l'entité, il s'agit d'un indicateur standard sous forme de Timestamp.

- **Xuuid** : Un identifiant unique universel pour l'entité. Il est à noter que cette identifiant ne doit jamais être modifié par la suite, hors il existe toutefois un "*setter*" pour cet attribut (sinon il est impossible d'effectuer les mappings entre entités et objets de transfert). Cepandant, afin d'assurer l'immutabilité de cet attribut, il est considéré comme non modifiable au niveau JPA.
  
```java	
/** Identifiant unique universel. */
@Column(name = "xuuid", nullable = false, unique = true, updatable = false)
protected UUID xuuid;
```
Toutes les autres types de champs (String, Long, Boolean, etc...) sont (comme vu au niveau du formulaire de création), ajoutables en tant que champs automatiques à l'ensemble des entités.

❗ Pour rappel, les champs automatiques sont des champs destinés à la couche de persistance, ils sont donc présents au niveau des entités et des objets métier uniquement, mais ne sont jamais transférés au niveau des services REST (la seule exception à la règle étant l'identifiant unique universel). Ainsi au niveau des mappeurs, la seule recopie globale se situe dans la copie de l'entité vers le dto afin de mettre à disposition de l'objet de transfert ces informations et de rendre possibles les traitements internes métier se basant sur ces informations.

#### Cycle de vie

L'initialisation de ces champs est centralisée au niveau de la classe de définition des champs automatiques et sont gérés avec les annotations "***@PrePersist***"  et/ou "***@PreUpdate***". L'annotation "*@PrePersist*" est appelée uniquement lors de la création du tuple dans la base de données, "*@PreUpdate*" est appelé lors des demandes de mise à jour (totale ou partielle).

Par exemple : 

```java
@PrePersist
public void prePersist() {
   // Start of user code c68eaf37cb78a1bd3a58dc7e563107ed
   this.xuuid = UUID.randomUUID();
   this.xtopsup = false;
   // End of user code
}
```

❗ Si l'écriture est automatique pour les champs *Xtopsup* et *Xuuid*, dans le cas ou d'autres champs sont ajoutés, ne pas oublier de les initialiser correctement avec les valeurs désirées ou de les mettre à jour dans l'une de ces deux méthodes sous peine d'avoir des erreurs (valeur nulle) à la création du tuple dans la base de données.
  
Il est possible de vouloir désactiver cette initialisation automatique dans le cadre de traitements spécifiques ou de tests (c'est d'ailleurs le cas pour le test unitaire sur le contrôle d'insertion de l'ensemble des attributs en base de données cf : "***testAllFieldsInserted()***"). La classe contient donc un indicateur de demande de désactivation pour l'initialisation de ces champs, cet indicateur est non persistant pour la couche de persistance : 
  
```java
@Transient
private boolean disableAutoInit;
```
  
Et fait le véritable code généré (avec ce contrôle supplémentaire) pour "***@PrePersist***" (et "***@PreUpdate***") est du type : 
  
```java
@PrePersist
public void prePersist() {
    if (!this.disableAutoInit) {
      // Start of user code c68eaf37cb78a1bd3a58dc7e563107ed
      setXtopsup(false);
      setXdmaj(Instant.now());
      setXuuid(UUID.randomUUID());
     // End of user code
  }
}
```
  
Avant d'effectuer le traitement ou le test, simplement demander au niveau de l'entité, la désactivation des annotations et renseigner "manuellement" les différents attributs de l'entité à l'aide du code suivant : 
  
```java
PersonneEntityImpl personne = new PersonneEntityImpl();
personne.setDisableAutoInit(true);
personne.setXtopsup(true);
personne.setXdmaj(Instant.now().truncatedTo(....);
personne.setXuuid("axd125fg.......");
```
  
L'avantage de cet attribut est qu'il est positionnable au niveau d'un seul traitement alors que l'utilisation de profils (***@ActiveProfile***) est, quant à elle, disponible uniquement au niveau de la classe de traitement. Mais encore une fois, cet attribut peut fonctionner en collaboration avec l'utilisation de profils.
  
❗ Note : Les objets de transfert et les objets de sérialisation (pour les services REST) ont eux aussi leur classe parent, mais épurée selon le type de l'objet (DTO ou XTO). Cette classe est regénérée au moment de la demande de génération de la couche de services et a volontairement le même nom ***[nom de l'application]EntityAbs*** afin de bien rappeler qu'il s'agit avant tout d'attributs spécifiques à l'entité et non au DTO.

### 🔑 Gestion de la sécurité
---
Par défaut, la sécurité des services REST est toujours activée, il est en effet considéré que tout service devrait à priori être sécurisé. Toutes les classes concernant la gestion de la sécurité sont situées au niveau du package suivant : ***[package racine].app*** dans le projet d'infrastructure.  

La configuration de la sécurité pour l'ensemble de l'application se nomme : ***[nom de l'application]SecurityConfig*** et son code par défaut est le suivant : 
```java
@Configuration
@EnableWebSecurity
class DemoSecurityConfig {
    @Bean
    @Order(150)
    public SecurityFilterChain tokenFilterChain(HttpSecurity http) throws Exception {
       return http.cors(Customizer.withDefaults()).csrf(csrf -> csrf.disable())
	      .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
	      .authorizeHttpRequests(request -> {
           request.requestMatchers("/**").permitAll().anyRequest().permitAll();
	   }).build();
    }
}
```

Pour l'instant on peut constater que toutes les URIs sont en accès libre ce qui semble contredire la précédente affirmation mais la sécurité est quant à elle bien enclanchée, même si dans le cadre de la modélisation les développeurs ne veulent sécuriser aucun service ! 

❗ Avec les options prises pour **Pacman** quelle que soit la sécurité modélisée  (*Http*, *ApiKey*, etc...) le service va attendre un jeton de type JWT. Si cela fait partie intégrante de la norme pour *Oauth2*, c'est une décision qui a été prise dans le cadre de l'utilisation d'une sécurité de type *Http* ou *Apikey*. Dans ces deux derniers cas, un service d'obtention du jeton est automatiquement généré sur le point de terminaison : "***/token***".

#### Modélisation

Dans le cadre de l'application "demo" l'exemple ici donné va être la modélisation d'une sécurité de type Open Id Connect (sécurité de type *Oauth2* la plus courante pour les applications importantes). La sécurité se modélise toujours au niveau du composant dans le diagramme de modélisation SOA. Ceci s'effectue au niveau de l'onglet "*Security Schemes*" dans les propriétés du composant. 

❗ Il est à noter que, dans la version actuelle de **Pacman** il est pour l'instant impossible de modéliser plusieurs sécurités au niveau du composant. 

<div align="center">
  <img src="images/pcm-model-security-1.png" alt="Gestion de la sécurité">
</div>

Une fois la première étape de saisie effectuée, effectuer une double-clic sur la ligne de définition de la nouvelle sécurité qui est apparue et dans la nouvelle fenêtre, simplement renseigner l'URI pour le serveur d'authentification  (il est à noter que dans le cadre d'une sécurité de type OIDC, le flow est automatiquement vérouillé à "*AUTHORIZATION CODE*"). Le nom de la sécurité est, quant à lui, totalement libre afin d'être explicite pour les développeurs.

<div align="center">
  <img src="images/pcm-model-security-2.png" alt="Gestion de la sécurité" width="400">
</div>

Enfin, il est possible de renseigner si besoin les "*Scopes*" nécessaires en effectuant un double-clic sur le "*Flow*" et en renseignant pour chaque "*Scope*" les rubriques "*Name*" et "*Description*".

<div align="center">
  <img src="images/pcm-model-security-3.png" alt="Gestion de la sécurité" width="800">
</div>

Une fois le schéma de sécurité défini, se positionner au niveau des différents services et ajouter la sécurité, soit directement au niveau du service, soit plus spécifiquement au niveau des différentes opérations qui ont été modélisées (si par exemple une des opérations ne doit pas être sécurisée). Pour ce faire, se positionner sur l'onglet "*Security*" et ajouter la sécurité désirée.

<div align="center">
  <img src="images/pcm-model-security-4.png" alt="Gestion de la sécurité">
</div>

Une clé rouge (ou orange si c'est le service qui a été sécurisé dans sa globalité) doit alors apparaitre au niveau de chaque opération afin de confirmer que désormais, l'opération est soumise à validation d'un jeton de sécurité.

<img src="images/pcm-model-security-5.png" alt="Gestion de la sécurité">

Il est aussi possible d'ajouter si besoin des métadonnées supplémentaires de permission au niveau des différentes opérations afin de spécifier un (ou des) rôle(s) pour donner accès au service. Se positionner au niveau de l'opération et au niveau de l'onglet "*Metadatas*" et sélectionner selon le besoin les métadonnées "***PERMISSION***", "***PERMISSION\_OR***" et "***PERMISSION\_AND***"

<div align="center">
  <img src="images/pcm-model-security-6.png" alt="Gestion de la sécurité" width="500">
</div>

Pour ces annotations, le corps est important, il convient donc de supprimer la description de la métadonnée qui est positionnée par défaut dans le corps et de la remplacer par le rôle désiré pour l'obtention de la permission d'accès. Ici par exemple, il est nécessaire que l'utilisateur ait le rôle "*ADMIN*" ou "*READ*".

<div align="center">
  <img src="images/pcm-model-security-7.png" alt="Gestion de la sécurité">
</div>

#### Génération

La demande de génération est de type "SOA", toutes les informations concernant la sécurisation des services REST sont donc analysés et générées au moment de la demande de génération pour la couche de service. Suite à la génération, le nouveau code pour la classe de configuration de la sécurité devient donc le suivant : 

```java
@Bean
@Order(150)
public SecurityFilterChain tokenFilterChain(HttpSecurity http) throws Exception {
return http.cors(Customizer.withDefaults()).csrf(csrf -> csrf.disable())
	.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
	.authorizeHttpRequests(request -> {

	/**
	 * Gestion de la sécurité pour les apis de santé, spécifications OpenAPI, etc...
	 */
	request.requestMatchers(whiteListPaths).permitAll()

	/** Liste des uris non sécurisées. */
    
	/** Liste des uris sécurisées avec un rôle spécifique. */

	// Start of user code f93dcfaeb3f3471dffb8f1981854aebe
	// End of user code

	/** Par défaut, tout le reste est sécurisé. */
	.anyRequest().authenticated();
})
.oauth2ResourceServer(
	oauth2 -> oauth2.bearerTokenResolver(new DemoJwtTokenResolver())
	.jwt(Customizer.withDefaults()))
	.exceptionHandling(Customizer.withDefaults()).build();
}
``` 

Ce nouveau code appelle quelques explications : 

• La ligne d'autorisation a été modifiée et prend maintenant une variable nommée "***whiteListPaths***". Cette variable est injectée un peu plus haut dans le code à l'aide des lignes suivantes : 

```java
@Value("${security.whitelist.paths}")
private String[] whiteListPaths;
``` 
Grâce à cette injection, la variable va prendre automatiquement le contenu du paramètre "***security.whitelist.paths***" présent dans le fichier de configuration de l'application "***application.properties***". Par rappel (et par défaut) la valeur de ce paramètre est le suivant : 

```properties
# ----------------------------------------------------------------------------------------------
# LISTE DES URIS NON SECURISEES
# ----------------------------------------------------------------------------------------------
# Ne pas oublier de reporter les modifications issues des rubriques precedentes 
security.whitelist.paths=/swagger-ui/**,/api-docs/**,/actuator/**
```

Ce qui permet donc d'éviter de sécuriser ces différentes ressources...
 
• Pour toutes les URIs qui ne sont pas sécurisées, une ligne par URI est ajoutée sous la rubrique "Liste des uris non sécurisées". 

Il s'agit d'une ligne du type : 

```java
/** Liste des uris non sécurisées. */
.requestMatchers("/v0/personnes/xxx").permitAll()
```

❗ Il est donc particulièrement important de bien réfléchir à la hiérarchie de ses URIs afin d'éviter d'avoir des trous de sécurité et d'ouvrir une URI qui serait en amont d'une URI qui, elle, est sécurisée. 
  
• Si des métadonnées de permission avaient été positionnées (comme l'option avait été vue précédemment au niveau de la modélisation), sous la rubrique "Liste des uris sécurisées avec un rôle spécifique" des lignes supplémentaires auraient été ajoutées, ligne de type :  

```java
/** Liste des uris sécurisées avec un rôle spécifique. */
.requestMatchers("/v0/personnes/{id}").hasAnyRole("ROLE_ADMIN", "ROLE_TOTO")    
```

• Pour récupérer le jeton JWT, un "Resolver" est codé au niveau de la classe de configuration de la sécurité (afin de centraliser l'ensemble du code de sécurité au niveau de cette classe). Cette méthode va par défaut, toujours rechercher le jeton au niveau de l'en-tête avec comme clé de propriété : "***Authorization***", ce qui est la norme. 

En cela, cette méthode ne rajoute rien de plus à l'implémentation par défaut, sauf qu'au niveau de la modélisation et dans le cadre des sécurités de type *Http* ou *ApiKey*, il est possible de choisir le mode de passage différent pour ce jeton. Cette méthode va donc, en fonction de la modélisation, éventuellement ajouter une recherche au niveau de la query, des cookies, etc... (la recherche dans l'en-tête est toujours privilégiée).
  
Le code par défaut pour cette méthode est le suivant : 
 
```java
@Bean
public BearerTokenResolver jwtTokenResolver() {
	return new BearerTokenResolver() {
 @Override
 public String resolve(HttpServletRequest request) {
       /** Recherche dans l'en-tête, le plus courant (toujours présent). */
       String authHeader = request.getHeader("Authorization");
       if (authHeader != null && authHeader.startsWith("Bearer ")) {
          return authHeader.substring(7);
       }
       return null; // Aucun jeton trouvé.
	}
  }; 
}
```
  
• Afin de pouvoir décoder le jeton JWT, un décodeur est mis à disposition de la configuration de sécurité. Toutes les lignes pour cette méthode sont entre balises de type "*user code*" afin que le développeur puisse ajouter, modifier, supprimer et surtout vérifier la présence de toutes les demandes d'informations attendues au niveau du jeton.  

```java
@Bean
public JwtDecoder jwtDecoder() {
    // Start of user code 7115a832499feae23171aafa8601602f
      
	SecretKeySpec secretKey = new SecretKeySpec(this.jwtKey.getBytes(), 0, this.jwtKey.getBytes().length,
				"HmacSHA256");
	NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(secretKey).macAlgorithm(MacAlgorithm.HS256).build();

	/** Validation issuer. */
	OAuth2TokenValidator<Jwt> withIssuer = JwtValidators.createDefaultWithIssuer("http://votre-application");

	/** Validation subject. */
	OAuth2TokenValidator<Jwt> withSubject = jwt -> {
	String subject = jwt.getSubject();
	return (subject != null && !subject.isBlank()) ? OAuth2TokenValidatorResult.success()
			: OAuth2TokenValidatorResult.failure(new OAuth2Error("jeton non valide", "Manque le sujet", null));
	};

	/** Validation audience. */
	OAuth2TokenValidator<Jwt> withAudience = jwt -> {
	List<String> audience = jwt.getAudience();
	return (audience != null && audience.contains("votre-audience")) ? OAuth2TokenValidatorResult.success()
			: OAuth2TokenValidatorResult
				.failure(new OAuth2Error("jeton non valide", "Audience invalide", null));
	};

	OAuth2TokenValidator<Jwt> validator = new DelegatingOAuth2TokenValidator<>(withIssuer, withSubject, withAudience);

	decoder.setJwtValidator(validator);

	// End of user code
      
    return decoder;
}
```

• Au niveau de la couche d'infrastructure, si les développeurs veulent accéder aux différentes informations contenues dans le jeton, une classe utilitaire ***[nom de l'application]CurrentJwtTokenHelper*** est aussi disponible et appelable directement au niveau de n'importe quelle partie de code.

• Quelle que soit le type de sécurité, au niveau des applications générées par **Pacman**, cela se soldera toujours par le décodage d'un jeton de type JWT. 

Si la sécurité est de type "*ApiKey*" ou "*Http*", quelques ajouts de code sont alors effectués au niveau de la classe de gestion de la sécurité, comme par exemple, la mise à disposition de l'encodeur JWT qui va se baser sur une clé symétrique contenue dans le fichier "***application.properties***", la mise en place automatique d'une URI "***/token***" pour l'obtention du jeton, etc... 

```java
@Bean
@Order(1)
public SecurityFilterChain authFilterChain(HttpSecurity http) throws Exception {
   return http.cors(Customizer.withDefaults()).csrf(csrf -> csrf.disable())
      .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
      .securityMatcher("/token")
      .authorizeHttpRequests(auth -> {
      auth.anyRequest().authenticated();
   })
   .exceptionHandling(Customizer.withDefaults())
   .httpBasic(basic -> basic.authenticationEntryPoint(authEntryPoint))
   .build();
}
```
  
De même une classe supplémentaire de création du jeton est générée au niveau du package ***[package-racine].app***, il s'agit de la classe ***[nom de l'application]JwtTokenService*** qui va permettre de créer le jeton JWT. Enfin un service ***[nom de l'application]JwtTokenControllerImpl*** est aussi automatiquement généré au niveau du package ***[nom de l'application].app.adapters.controllers***. 
  
Ce service est le point d'entrée (toujours sous le point de terminaison "***/token***") pour obtenir ledit jeton, et ceci en échange d'un couple de données d'identification, généralement un identifiant et un mot de passe. Le code du contrôleur est le suivant : 

```java
@Controller
@RequestMapping("/token")
public class DemoJwtTokenControllerImpl {

  /** Décodeur pour le jeton jwt. */
  private final DemoJwtTokenService jwtService;

  public DemoJwtTokenControllerImpl(DemoJwtTokenService jwtService) {
 	this.jwtService = jwtService;
  }

  @PostMapping
  public ResponseEntity<?> authenticate(Authentication authentication) {

	 // Start of user code 29748a05013c1ae3bc50822d509ea36e
	 String token = this.jwtService.generateToken(authentication);
	 return ResponseEntity.status(200).body(token);
	 // End of user code
  }
}
```
Le développeur peut alors ajouter l'ensemble de son code personnalisé afin de décoder les informations d'authentification (balises de type "*user code*") et fournir le jeton à l'aide du service qui a été injecté.
  
• De manière générale (et même si aucune modélisation de sécurité n'a encore été effectuée), on constate (ce qui est aussi la résultante des précédents points) la présence des lignes suivantes : 

```java
.oauth2ResourceServer(oauth2 -> oauth2
    .bearerTokenResolver(jwtTokenResolver)
    .jwt(Customizer.withDefaults()))
    .exceptionHandling(Customizer.withDefaults())
    .build();
```
Spring Boot n'a pas nativement de système de décodage des jetons JWT, il convient donc d'utiliser celui qui est fourni par les ressources pour la gestion *OAuth2*. C'est pourquoi *OAuth2* sera toujours présent au niveau de la classe de configuration de la sécurité, même si la sécurité demandée est de type *Http* ou *ApiKey*.

❗ Le mécanisme d'authentification HTTP Basic est désormais utilisé de manière exceptionnelle et n'est plus le mécanisme d'authentification privilégié.

Les éléments de configuration associés sont néanmoins conservés afin de maintenir la compatibilité avec les cas nécessitant encore ce mode d'authentification. Dans ce contexte, les générateurs ne procèdent pas actuellement à l'épuration automatique du code lié à HTTP Basic, ceci afin de ne pas les complexifier avec de nombreuses structures conditionnelles.

Le maintien de ce support pourra d'ailleurs être réévalué ultérieurement, en fonction des besoins et de l'évolution des configurations de sécurité. Le code java devient alors (remplace le code précédent): 

```java
.httpBasic(basic -> basic
  .authenticationEntryPoint(authEntryPoint))
  .build();
```

❗ Un point d'extension UserDetailsService est généré afin de permettre au développeur de personnaliser, si nécessaire, la gestion des utilisateurs dans Spring Security.

Le code fourni par défaut constitue uniquement un exemple et peut être remplacé par une implémentation adaptée aux besoins de l'application (utilisateurs en mémoire, base de données, service externe, etc.).

Ce point d'extension n'est pas requis pour l'authentification OAuth2 ou OpenID Connect. Il est néanmoins disponible dans tous les modes de sécurité afin de permettre une personnalisation de la gestion des utilisateurs lorsque l'application en a besoin. Par contre il est justement utile dans le cadre d'une authentification de type Http puisu'il permet ici au développeur de gérer son authentification.

```java
@Bean
public UserDetailsService users() {

    // Start of user code 9bc65c2abec141778ffaa729489f3e87

    UserDetails user = User.builder().username("user")
        .password(passwordEncoder()
        .encode("password"))
        .roles("admin").build();

    return new InMemoryUserDetailsManager(user);
    // End of user code
}
```

Le code étant entre balises "*user code*" il est bien entendu possible d'utiliser un accès base de données, un coffre fort, etc... ceci, afin de récupérer l'ensemble des informations nécessaires à l'authentification utilisateur.

#### Librairie SSO du ministère

Le Backend For Frontend (BFF) est, à la base, une couche intermédiaire (design-pattern) entre un frontend et les services backend. Le BFF se charge d'appeler les services nécessaires, d'assembler et de transformer les données, et de ne retourner que les informations utiles au frontend. Cela permet au frontend de se concentrer uniquement sur l'affichage et l'expérience utilisateur.

Ainsi, le BFF permet (entre autres) de :

- cacher les services internes (services ou micro-services),
- centraliser l'authentification,
- appliquer les règles d'accès,
- découpler (encore plus) le frontend et le backend métier.

Si, pour l'ensemble du processus d'authentification, le développeur a coché la rubrique "*Utilisation librairie SSO du ministère*" au niveau de la création du projet (ou si la variable "*project.sso.auth.enabled*" a été directement modifiée avec la valeur "*true*" au niveau du fichier "*project.properties*"), les générateurs **Pacman** vont alors directement utiliser la couche développée par les services du ministère des armées.

❗ Cette couche "prend la main" sur la modélisation initiale de la gestion de la sécurité et utilise donc le design-pattern "*Backend For Frontend*".

La librairie SSO du ministère est conçue pour :

- Un environnement ministériel.
- Une sécurité forte.
- Aucune d'exposition de jeton côté navigateur.
- Une centralisation de la sécurité côté backend.

Cette librairie effectue donc une autoconfiguration et s'appuie sur l'ensemble des paramètres  précédemment vus au niveau du paragraphe concernant les différents fichiers de configuration de l'application.

❗ De manière plus générale, se reporter aux différentes documentations internes ministère pour l'utilisation et le paramétrage détaillé de l'authentification par le biais de cette librairie.

Voici un rapide (non exhaustif) schéma explicatif sur le processus de connection pour la librairie (qui s'appuie dans tous les cas sur le processus standard de l'authentification Oauth2 et sur une mise en oeuvre spécifique de Spring Security) : 

<div align="center">
  <img src="images/pcm-minarm-sso-authentication.png" alt="Minarm authentification">
</div>

❗ Il est possible de définir d'autres "*SecurityFilterChain*" qui peuvent coexister avec celle des services d'authentification du ministère, il est alors nécessaire de les définir avec un ordre d'exécution plus petit (par exemple 100). Pour information l'ordre d'éxécution pour la chaîne BFF est positionné à 200.

❗ La seule chose à retenir est qu'avec ce modèle d'authentification, le navigateur ne manipule jamais directement les jetons OAuth2. Après la connexion de l'utilisateur sur le SSO Keycloak, Spring Security échange le "*authorization code*" contre des jetons côté backend uniquement, puis crée une session HTTP serveur associée à l'utilisateur authentifié. 

Le backend envoie alors au navigateur un cookie de session (ex. JSESSIONID) qui ne contient qu'un identifiant opaque. À chaque requête suivante, le navigateur renvoie automatiquement ce cookie, ce qui permet au backend de retrouver la session, le contexte de sécurité et l'identité de l'utilisateur, sans transmettre d'informations sensibles au client. Le frontend agit donc comme un simple consommateur d'API, sans connaissance des jetons ni de la logique OAuth2.

Cette approche présente plusieurs avantages par rapport à une gestion OAuth2 dite « classique » côté client (SPA avec JWT par exemple). Elle est beaucoup plus sécurisée, car aucun jeton n'est exposé au navigateur, ce qui élimine les risques de vol par XSS ou par inspection du stockage local. Elle simplifie également le code frontend, qui n'a pas à gérer le cycle de vie des jetons (stockage, rafraîchissement, expiration). Enfin, elle s'intègre naturellement aux mécanismes de sécurité des SI sensibles (comme ceux des environnements ministériels), en centralisant toute la logique d'authentification et de contrôle d'accès côté backend, avec une maîtrise complète des sessions, des invalidations et des règles de sécurité.

➡️ Dans cette architecture, le frontend n'a strictement rien à implémenter en matière d'authentification OAuth2. Il ne gère ni jeton, ni rafraîchissement, ni stockage de "*credentials*". Toute la mécanique d'authentification est prise en charge automatiquement par le backend via Spring Security et la librairie du ministère des armées. Le navigateur renvoie ensuite ce cookie à chaque requête sans intervention du front, qui peut consommer les APIs sécurisées comme des endpoints HTTP classiques.

Par ailleurs, bien que ces trois classes soient générées automatiquement lors de la création du projet, elles sont toutefois présentées au niveau de ce chapitre car elles sont spécifiques à l'utilisation de la librairie SSO interne. Ces classes permettent d'introduire un comportement applicatif spécifique lors de l'authentification de l'utilisateur. Elles offrent au développeur un point d'extension pour implémenter les différentes règles métier et les traitements fonctionnels nécessaires à la validation de l'accès à l'application. 

Ces classes sont au niveau du projet "***[Nom de l'application]-server***". Comme toujours il est possible de rajouter l'ensemble du code nécessaire à l'intérieur des zones délimitées par les balises de type "*user code*" : 

- "***[package racine].app/[Nom de l'application]KeycloackHandler***" : Manipule l'interface "***[Nom de l'application]SsoUserService*** afin de récupérer l'ensemble des informations de l'utilisateur connecté. Si un squelette est proposé par défaut, c'est au dévelopeur d'ajouter le code nécessaire pour appliquer l'ensemble de ses propres règles applicatives.

  ```java
  @Configuration
  class DemoAppKeycloackHandler {
      @Bean
      @Qualifier("mycoLoginSuccessHandlerExtra")
      AuthenticationSuccessHandler loginSuccessHandler(DemoAppSsoUserService userService) {
          return (req, res, auth) -> {
              var current = userService.getCurrentUser();
              
              // Start of user code 031e0a965ce78208b44b47340jkhp854lm
              // End of user code
          };
      } 
  }
  ```

- "***[package racine].infra/[Nom de l'application]SsoUserService***" : interface générique pour l'obtention d'un utilisateur.

  ```java
  public interface DemoAppSsoUserService {
      Object getCurrentUser(); 
  }
  ```

- "***[package racine].infra/[Nom de l'application]SsoUserServiceImpl***" : implémentation du service pour l'obtention de l'interface utilisateur, c'est ici que le développeur peut ajouter l'ensemble des informations nécessaire pour la gestion d'un utilisateur authentifié.

  ```java
  @Service
  public class DemoAppSsoUserServiceImpl implements DemoAppSsoUserService {
      @Override
      public Object getCurrentUser() {
          // Start of user code 031e0a965ce78208b44b47340128ed45
          return null;
          // End of user code
        
          // Start of user code 16c013eeefb39788076fc17cb6d909e0
          // End of user code
      }
  }
```

#### Tests

Il est alors possible d'effectuer de nouveaux test (avec Swagger UI par example) afin de vérifier que l'appel est désormait sécurisé et que toute tentative d'accès non authorisé se soldera par un code de type 401 ou 403.

❗ Dans le cas de l'utilisation de l'interface Swagger UI, et d'une sécurité de type Oauth2, il est important de comprendre que **tous** les points de terminaison doivent être valides, ce qui signifie que **le serveur d'authentification doit exister et être en état de fonctionnement**. dans le cas contraire, le service ne sera pas considéré comme sécurisé et l'icône avec le cadena ne sera pas affichée.

Dans le cas de l'utilisation de la librairie d'authentification du ministère, il est aussi possible d'utiliser un navigateur (le plus simple) et de saisir l'URL suivante : 

```shell
http://localhost:8081/oauth2/authorization/keycloak
```

- Ici, "*localhost:8081*" est bien évidemment un exemple à modidier selon le nommage du serveur avec le port associé. 

- Pour rappel et comme vu plus haut, en Spring Security, on peut donner n'importe quel nom à "*registrationId*" dans l'URL : "*http://localhost:8081/oauth2/authorization/\{**registrationId**\}*". Ce nom sert uniquement à identifier la configuration côté Spring. Par convention, on met généralement le même nom que Keycloak (si on utilise un serveur Keycloack). A modifier éventuellement selon le besoin.

Il est aussi possible de saisir l'URL d'un service sécurisé quelconque, par exemple : 

```shell
http://localhost:8081/v1/api/monService
```

On doit alors arriver sur la mire de connexion pour le serveur SSO, il suffit de rentrer le login et le mot de passe pour l'utilisateur (l'utilisateur enregistré au niveau du serveur SSO) : 

<div align="center">
  <img src="images/pcm-minarm-sso-keycloack.png" alt="Serveur Keycloack">
</div>

Une fois la mire d'authentification passée, l'utilisateur doit alors être automatiquement routé vers la page initialement demandée. Pour rappel (si le développeur est juste en phase de développement du backend et que le frontend est encore inexistant), il faut alors modifier le fichier de configuration "*application.properties*" afin de renseigner l'URL sur laquelle le serveur doit retourner une fois l'authentification réussie : 

```properties
project.frontend.uri=[URL complète du service backend]
```

### 🥋 Génération des tests fonctionnels d'API

#### Architecture hexagonale

L'un des objectifs fondamentaux de l'architecture hexagonale est de préserver l'indépendance du domaine métier vis-à-vis des technologies et des frameworks utilisés dans le reste de l'application. Cette indépendance doit également être prise en compte dans la stratégie de test, même si elle ne s'applique pas exactement de la même manière au code métier et au code de test. Le domaine ne doit connaître ni JUnit, ni Karate, ni Spring, ni aucun autre framework utilisé pour vérifier son comportement : ses services doivent pouvoir être instanciés et exécutés avec de simples classes Java, en s'appuyant sur les ports définis par le domaine et sur les implémentations qui leur sont fournies. 

En revanche, les tests peuvent parfaitement utiliser des frameworks spécialisés, à condition que leurs dépendances restent confinées à leur propre périmètre et ne contaminent pas le code métier. Dans cette logique, JUnit peut servir à lancer les tests Java, tandis que Karate peut être utilisé pour décrire des scénarios fonctionnels à l'aide de fichiers `.feature`, alimentés par des données JSON. 

Ces outils constituent des choix techniques destinés à faciliter l'écriture, l'exécution et la restitution des tests. Ils ne font pas partie du domaine et ne doivent pas conditionner son fonctionnement. Ces dépendances sont acceptables puisqu'elles se situent dans la partie chargée de l'exécution des tests. Si Karate devait être remplacé ultérieurement, le runner et le dispositif de description ou d'exécution des scénarios devraient être adaptés, mais les services métier, les ports et les règles fonctionnelles devraient pouvoir rester inchangés. 

Il serait techniquement possible d'ajouter une abstraction supplémentaire pour isoler davantage le framework de test, mais cette précaution n'est pas automatiquement nécessaire : multiplier les interfaces et les couches uniquement pour anticiper un éventuel remplacement de l'outil risquerait d'ajouter de la complexité sans apporter de bénéfice concret. L'objectif n'est donc pas de supprimer toute dépendance technique, ce qui serait irréaliste, mais de maîtriser leur emplacement et leur sens. Les dépendances vers les frameworks doivent rester à la périphérie, tandis que le domaine conserve son autonomie. 

#### Le framework Karaté

Dans une architecture moderne exposant des API, les tests unitaires ne suffisent généralement pas à garantir le bon fonctionnement global du système. Même si chaque composant pris isolément peut fonctionner correctement, les erreurs apparaissent souvent au niveau des différentes interactions entre plusieurs services. C'est pour répondre à ce besoin que les tests fonctionnels et d'intégration plus poussés d'API deviennent essentiels. Ils permettent de valider un comportement réel de bout en bout, en simulant des appels HTTP proches de ceux effectués par des clients ou d'autres services, et en vérifiant non seulement les réponses, mais aussi les effets produits sur le système.

Dans ce contexte, Karate a été adopté comme framework de test. Karate est basé sur une approche hybride combinant le langage Gherkin (Given / When / Then) et un moteur d’exécution directement intégré au runtime Java via la JVM. Karate s'inscrit dans la même famille d'outils que Cucumber, à savoir les frameworks BDD (Behavior Driven Development), mais il s'en distingue fortement dans son approche technique et son positionnement. Là où Cucumber repose sur une séparation stricte entre la spécification écrite en Gherkin et le code d’exécution en Java (les "step definitions"), Karate adopte une philosophie beaucoup plus intégrée : les scénarios Gherkin sont directement exécutables sans avoir à écrire de "glue code". 

Cette différence réduit considérablement la complexité de mise en œuvre et de maintenance des tests. De plus, alors que Cucumber est un framework générique pouvant s'adapter à tout type de test mais nécessitant une implémentation manuelle de la logique, Karate est spécialisé dans les tests d'API HTTP et fournit nativement des fonctionnalités avancées pour les appels REST, les assertions JSON, la gestion des données et l'exécution parallèle. En comparaison, Cucumber est plus flexible mais plus verbeux et moins orienté “API testing out-of-the-box”, tandis que Karate privilégie la productivité et la simplicité pour les tests d'intégration et fonctionnels de services web.

Au niveau du projet serveur "***[Nom de l'application]-server***" une seule classe (par défaut très simple) est généré au niveau du squelette pour le projet, dans le package : "*/src/test/java/[Package racine]*". Elle permet d'activer le framework Karate et de lancer les différents tests sur un port aléatoire (plus simple si présence de tests concurrents).

```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class DemoApiTestRunner {

    @LocalServerPort
    int port;
    
    @Test
    void runAllTests() {
       System.setProperty("baseUrl", "http://localhost:" + port);
 
	   // Start of user code f6f504bb0d9f3d7a8554b1bf4cb1dc7c
	   Runner.path("classpath:features").outputCucumberJson(true).parallel(1);
	   // End of user code
    }
}
```

#### Création des tests (couche infra)

Tous les tests sont donc à positionner au niveau du projet "***[Nom de l'application]-server***" dans le répertoire "*/src/test/resources/features*". Chaque test doit être écrit en "*Gherkin*" et chaque fichier de test doit avoir l'extension "*.feature*". Par défaut un simple test de ping est généré à la création du projet, ce test se présente sous la forme suivante : 

```gherkin
Feature: Disponibilité de l'application
Scenario: L'application est accessible
  
  * def baseUrl = karate.properties['baseUrl']
  Given url baseUrl
  When method get
  Then status 404
```

#### Initialisation des données

L'annotation "*@Sql*" permet d'exécuter automatiquement un ou plusieurs scripts SQL avant le lancement des tests. Dans cet exemple, le fichier "*initialisation.sql*" est exécuté avant la méthode "*runAllTests()*", ce qui permet d'initialiser la base de données avec un jeu de données connu et reproductible. Cette approche est particulièrement adaptée aux tests fonctionnels nécessitant un état de base maîtrisé (création de données de référence, nettoyage des tables, insertion d’objets métier, etc.). 

Si besoin positionner cette ligne d'initialisation entre les balises de type "*user code*" prévues à cet effet. Comme au niveau JUnit, la méthode "*runAllTests*" est considérée comme la seule et unique méthode de test, le script est exécuté une seule fois, indépendamment du nombre de fichiers "*.feature*".

Les scripts SQL sont généralement placés dans le répertoire "*src/test/resources/datasets*".

```java
@Sql("/datasets/initialisation.sql")
@Test
void runAllTests() {
   ...    
}
```

#### Centralisation de tests communs

Dans un projet de tests fonctionnels, certaines opérations ou configurations sont souvent communes à plusieurs scénarios. Afin d'éviter la duplication de code dans les différents fichiers "*.feature*", il est recommandé de centraliser ces traitements dans des scénarios Karate réutilisables. Cette approche améliore la lisibilité des tests, facilite leur maintenance et garantit un comportement cohérent sur l'ensemble de la suite de tests fonctionnels.

Par exemple, dans de nombreux projets, les API exposées par l'application sont protégées par un mécanisme d'authentification (JWT, OAuth2, session, API key, etc.). Les tests fonctionnels doivent donc envoyer automatiquement les informations d'authentification nécessaires à chaque requête HTTP. Afin d'éviter la duplication du code d'authentification dans tous les fichiers "*.feature*", il est recommandé de centraliser cette logique dans un scénario Karate partagé. Cette approche permet de mutualiser la récupération du jeton, de simplifier la maintenance des tests et de garantir un comportement homogène sur l'ensemble des scénarios fonctionnels.

- Créer un scénario dédié à l'authentification :

```gherkin
Feature: Authentification
Scenario: Récupération du jeton JWT

  Given url baseUrl
  And path 'v0/auth/login'
  And request
  """
  {
    "login": "admin",
    "password": "admin"
  }
  """
  When method POST
  Then status 200
  * def authToken = response.token
```

- Créer un scénario commun à l'ensemble des tests (par exemple "*common.feature*") : 

```gherkin
Feature: Configuration commune
Scenario:

  * def auth = callonce read('classpath:features/auth.feature')
  * header Authorization = 'Bearer ' + auth.authToken
```

- Intégrer le scénario commun dans l'ensemble des autres scénarios : 

```gherkin
Feature: API Personnes - Liste des personnes
Background:

    * def baseUrl = karate.properties['baseUrl']
    * call read('classpath:features/common.feature')

    Given url baseUrl

Scenario: Vérifier que la liste contient 200 personnes
    Given path 'v0/personnes'
    When method GET
    Then status 200
    And match response == #[200]
```

#### Résultat des tests (reporting)

Les tests sont à lancer comme des simples tests JUnit et doivent retourner des logs de ce type (dans le cas du test généré par défaut, on attend un 404 puisque les tests sont lancés alors que rien n'a encore été modélisé): 

```bash
2026-05-11 11:08:43 - o.s.web.servlet.DispatcherServlet - Completed 404 NOT_FOUND
---------------------------------------------------------
feature: classpath:features/ping.feature
scenarios:  1 | passed:  1 | failed:  0 | time: 0,3894
---------------------------------------------------------

2026-05-11 11:08:43 - com.intuit.karate.Suite - <<pass>> feature 1 of 1 (0 remaining) classpath:features/ping.feature
Karate version: 1.4.1
======================================================
elapsed:   2,60 | threads:    1 | thread time: 0,39 
features:     1 | skipped:    0 | efficiency: 0,15
scenarios:    1 | passed:     1 | failed: 0
======================================================
```

Par ailleurs un reporting au format "*.html*" est aussi disponible au niveau du projet "***[Nom de l'application]-server***" dans le répertoire "*/target/karate-reports/karate-summary.html*". Si les tests sont lancés plusieurs fois, un nouveau répertoire est alors créé à chaque fois, avec comme suffixe la date et l'heure d'exécution des tests :

<img src="images/pcm-test-soa-4.png" alt="Reporting Karate">

#### Exemple de scénario complexe

Voici, à titre purement indicatif, un exemple de test plus poussé : 

```gherkin
Feature: Gestion d'un document dans le système
Scenario: Création, récupération et suppression d'un document

  # URL de base
  * def baseUrl = karate.properties['baseUrl']

  # =========================
  # 1. Création du document
  # =========================
  Given url baseUrl + '/documents'
  And request
    """
    {
      "name": "rapport-test.pdf",
      "type": "PDF",
      "size": 1024
    }
    """
  When method post
  Then status 201
  And match response.id != null
  * def documentId = response.id

  # =========================
  # 2. Vérification de création
  # =========================
  Given url baseUrl + '/documents/' + documentId
  When method get
  Then status 200
  And match response.name == "rapport-test.pdf"
  And match response.type == "PDF"

  # =========================
  # 3. Mise à jour du document
  # =========================
  Given url baseUrl + '/documents/' + documentId
  And request
    """
    {
      "name": "rapport-test-v2.pdf",
      "type": "PDF",
      "size": 2048
    }
    """
  When method put
  Then status 200
  And match response.name == "rapport-test-v2.pdf"

  # =========================
  # 4. Vérification après update
  # =========================
  Given url baseUrl + '/documents/' + documentId
  When method get
  Then status 200
  And match response.size == 2048

  # =========================
  # 5. Suppression du document
  # =========================
  Given url baseUrl + '/documents/' + documentId
  When method delete
  Then status 204

  # =========================
  # 6. Vérification suppression
  # =========================
  Given url baseUrl + '/documents/' + documentId
  When method get
  Then status 404
```

#### La couche métier (domaine)

De même, au niveau du domaine (couche métier), une classe de configuration est générée dans le package "*/src/test/java/[Package Racine]*". Cette classe (par défaut très simple) à un code tout à fait similaire à celui de la couche d'infrastructure et à les mêmes objectifs, à savoir activer le framework Karate et lancer les différents tests sur un port aléatoire.

```java        
void runTests(final String featuresPath, final String scenarioName) {

   System.out.println("========================================");
   System.out.println(" Tests fonctionnels du domaine");
   System.out.println(" Scénarios : " + featuresPath);
   System.out.println("========================================");

   var builder = Runner
      .path(featuresPath)
      .outputHtmlReport(true)
      .outputCucumberJson(true);

   if (scenarioName != null) {
      builder.scenarioName(scenarioName);
   }
   SuiteResult results = builder.parallel(1);
}
```

A la différences des tests pour la couche d'infrastrcuture, cette méthode est appelée soit par la ligne de commande soit par le bais de l'IDE Eclipse avec l'aide des annotations Junit : 

```java
@Test
void runAllTests() {
    runTests("classpath:features", null);
}
	
public static void main(String[] args) {
    String featuresPath = args.length > 0 ? args[0] : "classpath:features";
    String scenarioName = args.length >= 2 ? args[1] : null;
    runTests(featuresPath);
}
```

Dans une architecture hexagonale, la couche métier constitue le cœur de l'application. Elle porte les règles de gestion et orchestre les opérations métier, indépendamment des technologies utilisées pour accéder aux données, exposer des services ou communiquer avec des systèmes externes.

Dans le cadre des tests fonctionnels, les dépendances techniques doivent être remplacées par des implémentations dédiées aux tests. Il devient alors possible de vérifier le comportement métier sans démarrer une base de données, déployer une API ou solliciter un système externe.

❗ L'objectif n'est plus de tester les implémentations techniques réelles, mais uniquement de vérifier que les services métier respectent leur contrat fonctionnel. Les tests fonctionnels de la couche métier ne doivent pas être réservés aux développeurs. Ils ont vocation à être utilisés par les équipes fonctionnelles tout au long du cycle de vie du projet, depuis la phase de développement jusqu'à la validation des comportements métier.

Pour répondre à cet objectif, le dispositif de test doit permettre de définir et d'exécuter des scénarios sans nécessiter la maîtrise du code Java ni le déploiement de l'application complète.

L'objectif est de disposer d'un dispositif unique de tests fonctionnels, utilisable par les deux populations, plutôt que de maintenir des tests spécifiques aux développeurs et d'autres réservés aux fonctionnels.

Les développeurs restent donc responsables de l'implémentation du dispositif d'exécution, des adaptateurs de test et du raccordement aux opérations métier. Les équipes fonctionnelles contribuent à la définition des scénarios, des jeux de données et des résultats attendus.

Cette séparation permet aux équipes fonctionnelles de travailler au niveau du comportement métier, sans dépendre de la connaissance des détails d'implémentation.

Le dispositif doit donc distinguer :

- Le code d'exécution et les adaptateurs, maintenus par les développeurs.
- Les scénarios fonctionnels, élaborés et maintenus conjointement ou par les équipes fonctionnelles.
- Les jeux de données et les résultats attendus, modifiables indépendamment du code.
- La configuration d'exécution, permettant de lancer les tests dans différents environnements.

La génération permet donc la création de scénarios pour chaque service au niveau du package "*/src/test/resources/feature*". 

Chaque service possède son propre fichier de type "*.feature*". 

Chaque fichier se présente sous la forme suivante (on reprend ici notre projet "*demo*" avec les deux opérations : "*retourneTous*" et "*chercheParId*"):  

```gherkin
Feature: Service personnes
    
  Scenario: retourneTous
    * print '--- Service métier : retourneTous ---'
    
    # Chargement des données d'entrée
    * def externalData = karate.properties['test.data.dir']
    * def dataFileName = 'personnes.yaml'
    * def dataFile = externalData ? 'file:' + externalData + '/' + dataFileName : 'classpath:data/' + dataFileName
    * def data = read(dataFile)
    
    # Initialisation du service métier
    * def Test = Java.type('fr.demo.domain.services.karate.testdomain.PersonnesServiceTestImpl')
    * def test = new Test()
    
    # Exécution du service métier
    * def result = test.retourneTous(data.retourneTous)
    
    # Vérification du résultat
    * match result != null
    # TODO : compléter les assertions selon le comportement attendu
    # Start of user code 76901942dcec873b8d69280745538a96
    # End of user code

  Scenario: chercheParId
    * print '--- Service métier : chercheParId ---'
    
    # Chargement des données d'entrée
    * def externalData = karate.properties['test.data.dir']
    * def dataFileName = 'personnes.yaml'
    * def dataFile = externalData ? 'file:' + externalData + '/' + dataFileName : 'classpath:data/' + dataFileName
    * def data = read(dataFile)
    
    # Initialisation du service métier
    * def Test = Java.type('fr.demo.domain.services.karate.testdomain.PersonnesServiceTestImpl')
    * def test = new Test()
    
    # Exécution du service métier
    * def result = test.chercheParId(data)
    
    # Vérification du résultat
    * match result != null
    # TODO : compléter les assertions selon le comportement attendu
    # Start of user code d5213483b134a09f890e250679f635e0
    
    # End of user code
```

Chaque service étant dans l'obligation de retourner quelque chose, le début de la vérification de la sortie est aussi automatiquement généré par **Pacman** : 

```gherkin
# Vérification du résultat
* match result != null
```

Par contre c'est ensuite au développeur (ou aux fonctionnels) de compléter les attendus à l'intérieur des balises de type "*user code*".

En parallèle, chaque service dispose d'un squelette pour le fichier d'injection des données, situé au niveau du package : "*/src/test/resources/data*". Ce fichier est au format "*.yaml*" et par défaut ne contient les rubriques suivantes (une par opération de service) :  

```yaml
retourneTous:
   # Start of user code 76901942dcec873b8d69280745538a96
   [données en sortie]
   [données en entrée]
   # End of user code

chercheParId:
   # Start of user code 213b153cf17e81eda9f6b8b67f005368
   [données en sortie]
   [données en entrée]
   # End of user code
```

❗ Les fichiers "*.yaml*" ne sont volontairement pas générés dans leur version finale. Ils constituent une trame initiale qui doit être complétée et adaptée manuellement avant de pouvoir être utilisée pour les tests. En effet, il est impossible de déterminer à l'avance le nombre exact d'occurrences nécessaires pour les listes, les valeurs précises à renseigner. 

Par ailleurs, ces fichiers peuvent également être produits par un autre outil, avec des conventions de nommage différentes. Enfin, il est aujourd'hui facile de la générer à l'aide d'une IA, en fonction des besoins spécifiques de chaque projet. Il est donc préférable de laisser leur développement finalisé à la charge de l'utilisateur, ceci afin de conserver la souplesse nécessaire et d'éviter de générer des fichiers incomplets ou inadaptés.

Les générateurs produisent toutefois une première ébauche des structures de données nécessaires aux tests Karate. Les fichiers générés constituent une base de travail destinée à illustrer la structure attendue et à faciliter la mise en place des tests. Ils ne peuvent toutefois pas garantir des données directement exploitables dans tous les contextes. Il appartient donc au développeur de compléter, modifier et finaliser les données générées en fonction des besoins spécifiques des scénarios de test et des contraintes métier de l'application.

❗ Comme toujours, dans le cadre de la génération des données de test, les relations entre DTO doivent être développées avec précaution. En effet, les entités peuvent présenter des relations bidirectionnelles, dans lesquelles chaque objet référence à son tour l'objet d'origine. Le développement systématique de toutes les références entraînerait encore une fois, une récursion infinie. 

Pour éviter ce problème, **Pacman** développe les objets associés nécessaires tout en limitant le parcours aux DTO déjà rencontrés. Les références vers des objets déjà parcourus peuvent ainsi être représentées uniquement par leur identifiant, ce qui permet de conserver la cohérence des associations sans dupliquer inutilement les données ni créer de cycles dans la structure YAML générée. Libre au développeur de compléter le fichier "*.yaml*" en collaboration avec les fonctionnels.

Voici un exemple de modélisation complétée pour montrer une structure générée plus importante (la sortie est toujours donnée en premier): 

<div align="center">
   <img src="images/pcm-test-soa-6.png" alt="Tests Karaté" width="600">
</div>

```yaml
getPersonnes:
   - personne_id:
     numeroFiscal: ""
     profession: ""
     revenuAnnuel: 
     situationFamiliale: ""
     nom: ""
     prenom: ""
     dateNaissance: ""
     aPourAdresse:
       - adresse_id:
         rue: ""
         ville: ""
         codePostal: ""
     aPourDossiers:
       - dossier_id:
         reference: ""
         statut: ""
     organisme_id:
```

❗ Lorsque l'opération possède des paramètres d'entrée, qu'il s'agisse de DTO ou de types primitifs, leurs données sont ajoutées à la suite du bloc "*----- entrées -----*". Pour les DTO, la structure YAML reprend le nom du paramètre comme clé principale et détaille ses attributs.  

Par ailleurs, un fournisseur de test ("*provider*") est automatiquement généré. Pour rappel le "*provider*" est le service d'infrastructure représentant la couche de persistance pour le service métier. Ici il s'agit donc d'un fournisseur de persistance destiné à servir de bouchon pour les tests fonctionnels du domaine. 

Cette classe "*[Nom du service]ProviderTestImpl*" contient par défaut le code généré suivant : 

```java
@Override
public List<PersonneDtoImpl> retourneTous() {
    // Start of user code 76901942dcec873b8d69280745538a96
    return null;
    // End of user code
}

@Override
public PersonneDtoImpl chercheParId(final Long personne_id) {
    // Start of user code 213b153cf17e81eda9f6b8b67f005368
    return null;
    // End of user code
}
```

Pour les mêmes raisons que celles évoquées avec le fichier de données, c'est au développeur de coder l'interfaçage (toujours entre les balises de type "*user code*".

L'autre classe générée "*[Nom du service]ServiceTestImpl*", quant à elle, constitue le point d'entrée des scénarios Karate vers le service métier testé. Elle permet d'invoquer les opérations métier à partir des données fournies par les scénarios, sans exposer directement les détails techniques de conversion des données YAML vers les objets Java attendus par le domaine. 

Cette classe "*[Nom du service]ServiceTestImpl*" assure notamment :

- L'initialisation du service métier à tester avec le "*provider*" dédié aux tests.
- La récupération des paramètres d'entrée transmis par les scénarios.
- La conversion de ces paramètres vers les types attendus par les opérations métier.
- L'appel des opérations du service métier.
- Le retour des résultats aux scénarios Karate, afin qu'ils puissent être vérifiés.

Elle joue ainsi le rôle d'adaptateur entre le format des données de test et les interfaces du domaine métier. Dans le cadre de ce paragraphe on identifiera par la suite cette classe comme étant un adaptateur.

Le fournisseur dédié aux tests est simplement injecté dans le service initialement à tester avec le code suivant au niveau du constructeur de l'adaptateur : 

```java
public PersonnesServiceTestImpl() {
    this.provider = new PersonnesServiceProviderTestImpl();
    this.service = new PersonnesServiceImpl(provider);
}
```

Et pour chaque opération du service est générée une méthode :

```java
public List<PersonneDtoImpl> retourneTous(final Map<String, Object> data) {

	@SuppressWarnings("unchecked")
	final List<Map<String, Object>> params = (List<Map<String, Object>>) data.get("retourneTous");
	
    // Start of user code 76901942dcec873b8d69280745538a96
    // End of user code

    return this.service.retourneTous();
}
	
public Optional<PersonneDtoImpl> chercheParId(final Map<String, Object> data) {

    Long idPersonne = null;
    
    @SuppressWarnings("unchecked")
    final List<Map<String, Object>> params = (List<Map<String, Object>>) data.get("chercheParId");

    // Start of user code d5213483b134a09f890e250679f635e0
    // End of user code

    return this.service.chercheParId(idPersonne);
}
```

Map<String, Object> : une Map est une structure qui associe une clé à une valeur. Ici, les clés sont des String correspondant aux noms des propriétés définies dans le YAML, et les valeurs sont des objets Java (Object) pouvant être de différents types : chaînes, nombres, booléens, listes, dtos ou autres maps.

Ici un extrait pour la récupération de la liste (retourneTous), on ne présente que la partie de mapping pour une personne, hors de tout contexte de boucle :  

```java
PersonneDtoImpl personne = new PersonneDtoImpl();
personne.setPersonne_id(((Number) data.get("personne_id")).longValue());
personne.setNom((String) data.get("nom"));
personne.setPrenom((String) data.get("prenom"));
personne.setAge(((Number) data.get("age")).intValue());
personne.setNumeroFiscal((String) data.get("numeroFiscal"));

etc...
```

Le fonctionnement général est donc le suivant : 

- Lecture du fichier YAML et convertion de son contenu en objets Java au niveau de l'adaptateur.

- Initialisation du fournisseur de persistance qui simule l'accès aux données sans dépendre de l'infrastructure réelle.

- Initialisation du service métier à tester qui est instancié avec ce fournisseur, conformément à l'architecture hexagonale.

- Le scénario Karate appelle l'adaptateur qui transmet la demande au service métier. Celui-ci délègue le traitement au fournisseur via l'interface métier.

- Le résultat obtenu remonte du fournisseur vers le service métier, puis vers l'adaptateur, qui le retourne au scénario Karate.

- Karate compare le résultat obtenu avec les valeurs attendues définies dans le scénario et valide ou signale l'échec du test.

❗ Le fichier YAML permet de définir principalement deux types de données : les données d'entrée utilisées pour exécuter une opération et les données de sortie utilisées pour simuler la réponse du fournisseur.

- Données d'entrée : elles décrivent les paramètres nécessaires à l'opération testée. Elles sont lues depuis le fichier YAML, puis converties en objets Java au niveau de l'adaptateur, avant d'être transmises au service métier.

- Données de sortie : elles décrivent les données que le fournisseur de test doit retourner en réponse à une opération. Elles sont également lues et converties au niveau de l'adaptateur, mais doivent ensuite être transmises au fournisseur afin que celui-ci puisse simuler la réponse attendue.

La transmission des données de sortie nécessite donc un mécanisme spécifique. En effet, l'interface métier définit uniquement les opérations que tout fournisseur doit obligatoirement implémenter. Elle n'a pas vocation à imposer une méthode supplémentaire dédiée à la configuration des tests, car cette fonctionnalité ne relève pas du contrat métier.

Pour éviter de modifier cette interface, le mécanisme retenu consiste très simplement à transmettre la Map directement à l'implémentation du fournisseur de test, au moyen d'une méthode spécifique "*setData()*". 

Ainsi dans le cas de l'opération "*retourneTous()*" on aurait un extrait de code du type :

```java
public List<PersonneDtoImpl> retourneTous(final Map<String, Object> data) {

   @SuppressWarnings("unchecked")
   final List<Map<String, Object>> params = (List<Map<String, Object>>) data.get("retourneTous");
		
   // Start of user code 76901942dcec873b8d69280745538a96

   traitement de la boucle...
      PersonneDtoImpl personne = new PersonneDtoImpl();
      personne.setPersonne_id(((Number) params.get("personne_id")).longValue());
      personne.setNom((String) params.get("nom"));
      personne.setPrenom((String) params.get("prenom"));
      personne.setAge(((Number) params.get("age")).intValue());
      personne.setNumeroFiscal((String) params.get("numeroFiscal"));
      
      ... ajout de chaque personne à la liste
      personnes.add(personne);

   ... à la sortie de boucle transfert des données au fournisseur.
   Map<String, Object> personnesMap = new HashMap<>();
   personnesMap.put("personnes", personnesMap);
   this.provider.setData(personnesMap);

   // End of user code

   return this.service.getPersonnes();
}
```

Et le fournisseur récupère l'ensemble des données : 

```java
@Override
public List<PersonneDtoImpl> retourneTous() {

    // Start of user code 76901942dcec873b8d69280745538a96
    
    return (List<PersonneDtoImpl>) this.data.get("personnes");

    // End of user code
}
```

❗ L'exemple donné est ici simpliste et dans le cadre de tests fonctionnels ne sert strictement à rien mais il pemet simplement de montrer l'ensemble de l'architecture. Il est évident que, dans le cadre de tests fonctionnels, l'objectif est uniquement de vérifier le bon fonctionnement du code présent dans la partie métier ci-dessous (ici il n'y a pas de code fonctionnel puisqu'on se contente de retourner une liste de personnes, mais on aurait pu imaginer des règles métier qui complètent les données, etc...) :

```java
@Override
public List<PersonneDtoImpl> getPersonnes() {
    List<PersonneDtoImpl> personnes = this.personnesProvider.getPersonnes();
    return personnes;
}
```

Le schéma suivant donne un aperçu de l'enchaînement des différentes étapes du test fonctionnel : 
    
<div align="center">
   <img src="images/pcm-test-soa-5.png" alt="Tests Karaté" width="800">
</div>

Une fois le domaine compilé, les tests fonctionnels peuvent être exécutés afin de vérifier le comportement des services métier à partir des scénarios Karate et des jeux de données définis dans les fichiers YAML.

Lors de l'activation du profil Maven "*tests-fonctionnels*"  (cf. Déploiement de l'application), un fichier au format "*.zip*" est généré automatiquement dans le répertoire "*/target*" du projet "***[Nom de l'application]-domain***". Cette archive constitue le livrable à transmettre aux testeurs fonctionnels. Elle regroupe l'ensemble des éléments nécessaires à l'exécution des tests, sans nécessiter de disposer du projet Eclipse ou de son environnement de développement.

L'archive contient :

- Le JAR exécutable "***[Nom de l'application]-[Version]-tests-fonctionnels.jar***" : il contient le domaine, le moteur Karate, le runner et les ressources nécessaires à l'exécution des scénarios.

- Le répertoire "***/features***" : il regroupe les fichiers "*.feature*" décrivant les scénarios de tests fonctionnels.

- Le répertoire "***/data***" : il contient les fichiers de données utilisés par les scénarios, notamment les fichiers aux format "*.yaml*".

- Le script "***[Nom de l'application]-tests-fonctionnels.bat***" : il facilite le lancement des tests en ligne de commande sous Windows.


Le testeur peut ainsi extraire l'archive dans le répertoire de son choix, adapter si nécessaire les données ou les scénarios, puis lancer les tests à l'aide du script fourni. Les tests peuvent également être exécutés directement à partir du JAR, en utilisant les paramètres prévus pour indiquer les emplacements des fichiers de fonctionnalités et de données.

Pour exécuter un scénario en particulier tapper la commande suivante (le jar spécifique est toujours  construit avec le suffixe "-tests-fonctionnels") : 

```bash
java -Dtest.data.dir="C:/mes-tests/data" -jar demo-domain-0.0.1-SNAPSHOT-tests-fonctionnels.jar "C:/mes-tests/features/personnes.feature" -- retouneTous
```

Cette commande se décompose comme suit :

- '***java***' : lance la machine virtuelle Java.

- '***-Dtest.data.dir="C:/mes-tests/data"***' : définit la propriété système test.data.dir, qui indique le répertoire contenant les fichiers de données YAML utilisés par les scénarios. Dans cet exemple, le fichier "*personnes.yaml*" est recherché dans "*C:/mes-tests/data*".

- '***-jar demo-domain-0.0.1-SNAPSHOT-tests-fonctionnels.jar***' : exécute le JAR autonome contenant les classes de tests et leurs dépendances.

- '***"C:/mes-tests/features/personnes.feature"***' : indique le fichier Karate contenant les scénarios fonctionnels à exécuter pour le service concerné.

- '***--retourneTous***' : désigne le scénario à sélectionner dans le fichier "*.feature*".

Pour lancer tous les scénarios : 

```bash
java -Dtest.data.dir="C:/mes-tests/data" -jar demo-domain-0.0.1-SNAPSHOT-tests-fonctionnels.jar "C:/mes-tests/features"
```

Pour les utilisateurs qui ne souhaitent pas lancer les tests fonctionnels depuis la ligne de commande, un script Windows "*"[Nom de l'application]-tests-fonctionnels.bat*" est donc également fourni avec l'archive. Ce script permet de lancer les tests fonctionnels de manière interactive, sans avoir à saisir manuellement la commande Java.

Son fonctionnement est simple :

1. Configuration : les chemins et paramètres peuvent être renseignés directement dans la zone CONFIGURATION située au début du fichier "*.bat*". Par exemple, si le chemin du JAR, le répertoire des fichiers "*.feature*" et celui des données YAML sont déjà renseignés dans le script, l'utilisateur n'aura pas à les saisir au lancement. Le script passe automatiquement à la question suivante uniquement pour les paramètres laissés vides. Cela permet notamment de conserver une configuration permanente et de ne renseigner que le fichier "*.feature*" ou le scénario à exécuter selon les besoins.

2. Sélection des tests : il est possible de lancer l'ensemble des tests, de sélectionner un fichier "*.feature*" particulier ou encore de cibler un scénario précis.

3. Confirmation : avant l'exécution, le script affiche la configuration retenue ainsi que la commande Java qui sera exécutée. L'utilisateur peut alors confirmer ou annuler le lancement.

4. Exécution : les tests sont lancés et le résultat de l'exécution est affiché à la fin.

```bash
Chemin du JAR executable :
> C:\Tests\demo-domain-0.0.1-SNAPSHOT-tests-fonctionnels.jar

Repertoire des fichiers .feature :
> C:\Tests\features

Repertoire des fichiers YAML :
> C:\Tests\data

Fichier .feature (Entree = tous les tests) :
> personnes.feature

Nom du scenario (Entree = tous les scenarios) :
> retourneTous

============================================================
CONFIGURATION DES TESTS FONCTIONNELS
============================================================
JAR              : C:\Tests\demo-domain-0.0.1-SNAPSHOT-tests-fonctionnels.jar
Fichiers feature : C:\Tests\features
Donnees YAML     : C:\Tests\data
Fichier execute  : C:\Tests\features\personnes.feature
Scenario         : retourneTous
============================================================

Commande executee :
java -Dtest.data.dir="C:\Tests\data" -jar "C:\Tests\demo-domain-0.0.1-SNAPSHOT-tests-fonctionnels.jar" "C:\Tests\features\personnes.feature" -- "retourneTous"

Confirmer le lancement ? (O/N) :
    
```

À l'issue de l'exécution des tests fonctionnels, Karate génère automatiquement des rapports détaillés permettant de consulter les résultats des scénarios exécutés, notamment les tests réussis, les éventuelles erreurs et les étapes en échec. 

Ces rapports sont disponibles dans le répertoire "*/target/karate-reports*" du répertoire depuis lequel les tests sont exécutés. Le fichier "*karate-summary.html*" constitue le rapport de synthèse principal et peut être ouvert directement dans un navigateur Web pour consulter le bilan de l'exécution.

### 🧩 Génération des relations
    
Dans ce chapitre, est abordé la gestion des relations dans l'outil de modélisation, en présentant les différents types de relations supportées (association simple    , bidirectionnelle, réflexive, etc.) ainsi que leurs variantes cardinalitaires. Pour chaque type de relation, est détaillé la manière dont elle peut être exprimée dans le modèle ainsi que le code généré automatiquement par l'outil, tant du point de vue des scripts SQL que de la configuration JPA. 

L'objectif est de fournir une vue claire et pratique des possibilités offertes, tout en mettant en lumière les impacts concrets de chaque choix de modélisation sur le code qui est produit. 

Ici deux entités seront modélisées, avec toujours pour noms respectifs, simplement A et B.

❗ Attention dans ce chapitre, à ne pas confondre bidirectionnel au sens JPA et bidirectionnel au sens de la modélisation. Ce n'est pas parceque le développeur doit tirer une relation bidirectionnelle (appelée telle qu'elle au niveau de l'outil de modélisation) que l'on désire au niveau JPA attaquer la relation dans les deux sens (bidirectionnel au sens JPA). La nécessité du bidirectionnel au sens JPA sera à étudier selon les éventuels futurs besoins au niveau des générateurs **Pacman**.

❗ Au niveau des scripts SQL, ne sont pour l'instant affichées que les créations de table afin de rapidement visualiser les différentes relations. Ne sont donc pas présentés les indexs et contraintes inhérentes à la création de ces relations.

❗❗ Une association entre deux entités est habituellement représentée par une relation accompagnée d'une cardinalité à chaque extrémité, chacune exprimant une contrainte différente. 

Toutefois, avec la modélisation Obeo, dans le cadre des relations unidirectionnelles, une seule cardinalité est affichée, tandis que la navigation de la relation indique le sens dans lequel s'effectue la référence. Cette navigation permet notamment d'identifier l'entité qui porte la clé étrangère.

**Selon le type de cardinalité**, il convient donc de distinguer  : 

- La cardinalité, qui définit les règles d'association entre les entités.

- La navigation, qui précise le sens de la référence et permet de déterminer où positionner la clé étrangère dans le modèle de données. 

#### Relation (1)/(0,1)

<img src="images/pcm-model-relation-1.png" alt="Relations">

La seule différence selon que la cardinalité soit à 1 ou à (0,1) consiste en la présence de "*not null*" au niveau de la clé étrangère pour l'entité A. **La navigabilité étant dirigée vers l'entité B, c'est l'entité A qui récupère la clé étrangère**.

Le code SQL généré est donc le suivant : 

```sql
create table A
(   
  /* PK de la table A */
  A_ID NUMBER(19) not null,
  ATTRIBUTEA VARCHAR(100) not null,
  /* FK vers la table B */
  B_ID NUMBER(19) not null,
  constraint A_PK1_1 primary key (A_ID)
);

create table B
(
  /* PK de la table B */
  B_ID NUMBER(19) not null,
  ATTRIBUTEB VARCHAR(100),
  constraint B_PK1_1 primary key (B_ID)
);
```
Au niveau des classes Java, on retrouve une relation de type ***@ManyToOne*** au niveau de l'entité A (**Pacman** n'utilise pas les relations ***@OneToOne***). Même si cela n'est pas exclusif dans le sens de la base de données et que cela n'est pas intuitif, du point de vue métier, la cardinalité (0,1) peut cependant, être exprimée avec *@ManyToOne*, c'est le choix qui a été effectué pour le générateur **Pacman**.

En effet, *@ManyToOne* est plus courant et mieux optimisé dans les moteurs JPA/Hibernate. Il est chargé plus efficacement, et les jointures SQL sont plus simples. Si à terme la relation devait évoluer vers (0,\*), *@ManyToOne* s'adapte sans pour autant casser le schéma. Par ailleurs, *@OneToOne* impose généralement une contrainte UNIQUE sur la colonne de jointure, ce qui peut poser des problèmes de performances si mal indexé, surtout sur de grandes tables.

Entité A : 

```java
@ManyToOne(fetch = FetchType.EAGER)
@JoinColumn(name = "B_ID", referencedColumnName = "B_ID", nullable = true)
private BEntityImpl b;
```

#### Relation (0,\*)/(1,\*)

<img src="images/pcm-model-relation-2.png" alt="Relations">

Ce qui correspond dans un modèle typé Meurise à : 

<img src="images/pcm-model-relation-2b.png" alt="Relations">

Ici, **avec la navigabilité dirigée vers B, c'est l'entité B qui récupère la clé étrangère pour pointer sur l'entité A**.

La relations se traduit par un ***@OneToMany*** au niveau de l'entité B et un ***@ManyToOne*** au niveau de l'entité A qui récupère une liste de B. Par défaut, *@OneToMany* sans *mappedBy* crée une relation unidirectionnelle avec une jointure explicite. Dans un modèle bidirectionnel, il est courant d'utiliser *mappedBy* dans A, et un *@ManyToOne* dans B. Cela permet à JPA de comprendre que la relation est gérée par B (le côté possédant la clé étrangère).

```sql
create table A
(
  /* PK de la table A */
  A_ID NUMBER(19) not null,
  ATTRIBUTEA VARCHAR(100) not null,
  constraint A_PK1_1 primary key (A_ID)
);
        
create table B
(
  /* PK de la table B */
  B_ID NUMBER(19) not null,
  ATTRIBUTEB VARCHAR(100),
  /* FK vers la table A (Relation) */
  A_ID NUMBER(19),
  constraint B_PK1_1 primary key (B_ID)
);
```

Entité A (relation inverse pour hibernate) : 

```java
@OneToMany(fetch = FetchType.EAGER, mappedBy = "relation")
private List<BEntityImpl> b_relation;
```

Entité B (relation initialement modélisée) : 

```java
@ManyToOne
@JoinColumn(name = "A_ID", nullable = false)
private AEntityImpl a_relation;
```

❗ Au niveau de l'attribut, il a été retenu le nom de l'entité et de la relation plutôt que le nom de l'entité car cela semble plus simple à comprendre au niveau des assesseurs et respecte mieux la volontée du modèle.

❗ Il est particulièrement important de ne pas utiliser ce type de relation pour modéliser une véritable relation bidirectionnelle (0,\*) ou (1,\*). En effet, deux relations (0,\*) ou (1,\*) ne sont pas générées par **Pacman** de la même manière qu'une relation bidirectionnelle, et cela entrainera des effets de bords non désirés. Un des effets principaux étant simplement que l'on va perdre une relation (\*) au niveau d'une des deux entités. 

<img src="images/pcm-model-relation-6.png" alt="Relations">

#### Relation réflexive (1)/(0,1)

<img src="images/pcm-model-relation-3.png" alt="Relations">

Ici la relation réflexive est annotée ***@ManyToOne***, de même que pour une relation (1)(0,1) entre deux entités. La seule différence est que la clé étrangère prend le nom de la relation (avec toujours "*_ID*" comme suffixe).

```sql
create table A
(
  /* PK de la table A */
  A_ID NUMBER(19) not null,
  ATTRIBUTEA VARCHAR(100) not null,
  /* FK vers la table A */
  RELATIONA_ID NUMBER(19),
  constraint A_PK1_1 primary key (A_ID)
);
```
Entité A : 

```java
@ManyToOne(fetch = FetchType.EAGER)
@JoinColumn(name = "RELATIONA_ID", referencedColumnName = "A_ID", nullable = true)
private AEntityImpl relationA;
```

#### Relation réflexive (0,\*)/(1,\*)

Comme pour les relations bidirectionnelles, une table de liaison est automatiquement créée, cette table prend pour nom la concaténation du nom de la table et du nom de la relation. Chaque nom est séparé par un underscore. Bien noter cependant que le nom de l'attribut au niveau de la classe est bien le nom de la relation.

<img src="images/pcm-model-relation-4.png" alt="Relations">

```sql
create table A_RELATIONA
(
  A_ID NUMBER(19) not null,
  A_RECURSIVE_ID NUMBER(19) not null,
  constraint A_RELATIONA_PK2_1 primary key (A_ID, A_RECURSIVE_ID)
);
```
Entité A : 

```java
@ManyToMany(fetch = FetchType.EAGER, targetEntity = AEntityImpl.class)
@JoinTable(name = "A_RELATIONA", joinColumns = @JoinColumn(name = "A_ID"), inverseJoinColumns = @JoinColumn(name = "A_RECURSIVE_ID"))
private List<AEntityImpl> relationA;
```

#### Relation bidirectionnelle (0,\*)/(1,\*)

❗ Il est impossible avec **Pacman** d'avoir des relations bidirectionnelles avec la navigabilité dans les deux sens, il est donc nécessaire après avoir tiré la relation bidirectionnelle entre deux entités, de supprimer une des deux navigabilités. 

❗ Ici peut importe la navigabilité à supprimer, il s'agit plus d'une problèmatique technique liée aux générateurs **Pacman**.

Cette relation utilise l'annotation ***@ManyToMany*** soit au niveau de l'entité A, soit au niveau de l'entité B, selon la navigabilité qui a été initialement modélisée. Ici la navigabilité est pointée sur B, c'est donc l'entité A qui prend la relation. Par ailleurs, une table de liaison est automatiquement générée avec la concaténation du nom de la table et celui de la relation (dépend de la navigabilité). Les deux noms sont séparés par un underscore. Bien noter par contre que le nom de l'attribut au niveau de l'entité est celui de la relation (dépend aussi du sens de la navigabilité).

<img src="images/pcm-model-relation-5.png" alt="Relations">

```sql
create table A_RELATIONB
(
  A_ID NUMBER(19) not null,
  B_ID NUMBER(19) not null,
  constraint A_RELATIONB_PK2_1 primary key (A_ID, B_ID)
);
```
Entité A : 

```java
@ManyToMany(fetch = FetchType.EAGER, targetEntity = BEntityImpl.class)
@JoinTable(name = "A_RELATIONB", joinColumns = @JoinColumn(name = "A_ID"), inverseJoinColumns = @JoinColumn(name = "B_ID"))
private Set<BEntityImpl> relationB;
```
❗ On peut aussi noter que dans le cadre des relations bidirectionnelles *@ManyToMany*, **Pacman** utilise des *Set* et non des *List* pour le stockage des collections. Cela est préconisé avec JPA car un *Set* garantit l'unicité des éléments, ce qui est cohérent avec le modèle relationnel sous-jacent (en base de données, une table de jointure pour une relation *@ManyToMany* n'a pas de doublons.). En outre, JPA (notamment avec Hibernate) traite les *Set* de manière plus simple et plus performante. Enfin le *Set* n'a pas d'ordre, il correspond naturellement à ce que fait la base de données (pas d'ordre garanti dans une table de jointure).

#### Relation (0,\*)/(1,\*) et objets métier 

Dans un modèle de persistance tel qu'Hibernate/JPA, il est naturel de représenter les relations entre entités sous forme d'objets imbriqués : un objet A contient une liste de B, et chaque B contient une référence vers A. Ces relations bidirectionnelles sont utiles pour la navigation interne, la gestion de la cohérence, le cache et les fonctionnalités ORM. 

Mais ce modèle n'est absolument pas adapté à être exposé tel quel dans les DTO/XTO utilisés par les API et  la couche de service. La raison principale est qu'un graphe bidirectionnel crée des cycles  que l'on peut supporter côté JPA, mais qui deviennent ingérables dès que l'on quitte le monde ORM.

En effet, lorsque l'on construit des DTO, le rôle n'est plus de représenter des entités persistantes, mais de produire une structure de données stable, simple, prévisible et sérialisable. Les DTO doivent être "plats", orientés transport, sans comportement implicite ni navigation cyclique. 

Si un DTO B contient un DTO A, qui lui-même contient une liste de DTO B, on produit alors immédiatement une boucle infinie : la sérialisation JSON part en récursion infinie, les mappers se ré-appellent indéfiniment et finissent en StackOverflowError, et les outils de documentation (OpenAPI, Swagger) refusent le modèle car il n'est pas acyclique.

Les générateurs **Pacman** vont donc "aplatir" les relations dans les DTO. Cela signifie qu'ils vont remplacer les objets liés par leurs identifiants simples (dans le cas des références inverses uniquement) : un DTO de B ne contient pas un objet A, mais simplement l'identifiant de A (comme pour la base de données). Cette approche élimine complètement les cycles, clarifie la structure réseau, simplifie les tests, stabilise la sérialisation et rend le contrat d'API plus explicite.   

Ainsi découpler la couche de transport des contraintes de la couche de persistance permet de faire en sorte que le modèle exposé par l'API ne soit plus un reflet brut du modèle Hibernate (c'est aussi un pilier de l'architecture hexagonale et du DDD), mais une vue volontairement simplifiée, non réflexive et optimisée pour l'échange de données.

<img src="images/pcm-model-relation-2.png" alt="Relations">

L'impact direct est le suivant : au niveau du mappeur DTO <-> Entity il est nécessaire de retransformer l'identifiant de l'entité A en instance de A (uniquement avec son identifiant, cela est suffisant pour Hibernate).

```java
public static BEntityImpl toEntity(final BDtoImpl dto) {

   ...
   
   BEntityImpl entity = new BEntityImpl();
   try {
      entity.setB_id(dto.getB_id());
      ....

     // Référence inverse jpa.
     ADtoImpl a = new ADtoImpl();
     a.setA_id(dto.getA_id());
     entity.setA_relationB(AMapper.toEntity(a));

   } catch (Exception e) {
      throw new Demo_dsfr_restMapperException("Impossible de mapper la classe : RequestDemoEntityImpl");
   }
   return entity;
}
```

Les mappeurs DTO <-> XTO quant à eux ne font que copier l'identifiant de l'entité pour la "back reference" : 

```java
dto.setB_id(xto.getB_id());
dto.setAttribute1(xto.getAttribute1());
dto.setA_id(xto.getA_id());

ou :

xto.setB_id(dto.getB_id());
xto.setAttribute1(dto.getAttribute1());
xto.setA_id(dto.getA_id());
```

#### Relations : swagger-ui

Les références réflexives des DTO sont correctement décrites dans les schémas OpenAPI générés par **Pacman**, au moyen de références "*$ref*" vers les composants correspondants. Toutefois, Swagger UI présente actuellement une limitation dans la génération automatique des exemples JSON : lorsqu'il rencontre une référence réflexive, il peut la représenter à tort par une chaîne de caractères ("*string*"), alors que la propriété correspond à un objet ou à une collection d'objets. Ce comportement a été identifié comme un défaut dans le projet Swagger UI (issue #10524).

Pacman ne doit pas pallier cette limitation en générant artificiellement des exemples JSON explicites pour chaque opération REST. Une telle solution alourdirait inutilement le code généré et introduirait une responsabilité qui ne relève pas du générateur. De même, l'application de correctifs spécifiques à Swagger UI n'est pas retenue, car elle imposerait de maintenir une version modifiée d'un composant tiers et de reproduire cette maintenance lors de chaque déploiement.

En conséquence, Pacman conserve les schémas OpenAPI conformes et les références réflexives telles qu'elles sont définies dans le modèle. L'affichage des exemples automatiques reste sous la responsabilité de Swagger UI. Ce point pourra être réexaminé lorsqu'une version officielle intégrera une correction de ce défaut.

#### Relations : stratégies d'exposition

Lorsqu'un service REST expose un objet métier, il doit également définir la manière dont les relations de cet objet sont représentées dans les données retournées. En effet, une référence vers un autre objet peut être exposée de plusieurs manières selon le choix d'une intégration directe de l'objet référencé dans la réponse, ou en ne retournant que son identifiant (par exemple). Ce choix a des conséquences importantes sur la structure des données échangées avec les consommateurs de l'API.

La représentation sous forme d'objet permet de fournir directement les informations associées à une relation, sans obliger le consommateur à effectuer un nouvel appel pour obtenir cet objet. En revanche, elle peut conduire à des réponses volumineuses, notamment lorsque les objets exposés possèdent eux-mêmes de nombreuses relations. À l'inverse, la représentation par identifiant limite le contenu de la réponse et laisse au consommateur la responsabilité de récupérer les informations associées lorsqu'il en a besoin. Elle permet également de maîtriser plus finement les données exposées par l'API.

Il n'existe donc pas de représentation universellement adaptée à toutes les situations : le choix dépend du rôle de l'opération, des informations attendues par son consommateur et du niveau de détail nécessaire pour répondre au besoin métier. Une même relation peut ainsi légitimement être exposée sous forme d'objet dans une opération et sous forme d'identifiant dans une autre.

À ce stade, Pacman privilégie une stratégie d'exposition des références consistant à exposer les objets associés directement dans la représentation de l'objet principal, plutôt que de systématiquement remplacer les références par leurs identifiants.

L'objectif est de proposer une représentation des données lisible et exploitable par les consommateurs de l'API, tout en conservant une structure cohérente avec le modèle métier.

Cette approche constitue un choix initial de conception. Elle ne préjuge pas de la stratégie qui sera retenue à terme.

### 🔧 Documentation Open Api
---
Lors de la génération de la couche de services, outre l'ensemble du code à éxécuter, la documentation Open Api est aussi créée automatiquement afin de pouvoir générer un fichier Swagger et être lue  (notamment) par l'interface "Swagger-ui". Cette documentation (par le biais d'annotations), est générée à trois niveaux :

- La documentation générale concernant l'ensemble des informations relatives à l'application.
- La documentation spécifique pour l'appel de chaque service (les différentes opérations modélisées).
- La documentation pour chaque objet sérialisé, en entrée ou en sortie.

❗ Noter que lorsque l'on parle ici de service, il s'agit de service au sens global du terme, un service est modélisé avec des opérations, mais par rapport au client, une seule opération est aussi un service qui est fourni par le fournisseur de service, à ce niveau tout est service...

#### Documentation générale

Toutes les informations concernant la documentation générale de l'application (ainsi que celles concernant la sécurité) est à modéliser au niveau du composant dans le fichier de modélisation ***[nom de l'application].soa***, principalement au niveau de l'onglet "***Exposition***".

<div align="center">
  <img src="images/pcm-swagger-soa-1.png" alt="Open Api">
</div>

❗ Il n'est possible de modéliser qu'un seul composant au niveau du diagramme soa, toute velléité pour modéliser plusieurs composant se soldera par une alerte au niveau de la validation du diagramme.

Une fois la demande de génération de la couche de services effectuée, toutes les informations globales sont centralisées au niveau de la classe (au niveau de l'infrastructure) ***[package racine].app.[nomde l'application]OpenApiConfig***. Cette classe n'est pas destinée à avoir un corps, seules les annotations de type Open Api sont présentes. 

Par exemple : 

```java
/**
 * Configuration de la documentation OpenAPI pour ce composant.
 * 
 * Cette classe déclare la configuration générale de l'API pour Springdoc. Elle
 * permet de définir les métadonnées principales de la documentation Swagger,
 * telles que le titre, la version, la description, les informations de contact,
 * les termes de licence et d'utilisation.
 *
 * Aucun code métier ou logique n'est présent ici, uniquement des déclarations
 * d'annotations à but documentaire.
 *
 * @see io.swagger.v3.oas.annotations.OpenAPIDefinition
 * @see io.swagger.v3.oas.annotations.info.Info
 * @see org.springframework.context.annotation.Configuration
 */
@Configuration
@OpenAPIDefinition(info = @Info(title = "referentiel", version = "3.0.3", 
	description = "Cette API permet de gérer les personnes.", 
	termsOfService = "https://demo.com/terms/", 
	contact = @Contact(name = "Support Technique", email = "support@demo.com", url = "https://demo.com/support"), 
	license = @License(name = "Apache 2.0", url = "http://www.apache.org/licenses/LICENSE-2.0.html")))
class DemoOpenApiConfig {
}
```
#### Documentation des services

La documentation pour les différents services est, quant à elle, accrochée à chaque opération qui a été modélisée, il n'y a pas de champ supplémentaire spécifique à saisir, toutes les informations sont récupérées à partir de la modélisation nécessaire (si correctement remplie) pour faire fonctionner un service (avec ses opérations). Cette documentation (toujours sous forme d'annotations) ressemble à ceci (on reprend le précédent exemple de code pour l'opération  "*chercheParId(...)*") mais cette fois avec la documentation Open Api :
```java
@GetMapping(value = "/{id}", produces = "application/json;charset=utf8")
@Operation(operationId = "chercheParId", 
    description = "Cette méthode retourne la personne qui correspond à l'identifiant passé en paramètre."
    , tags = {"GestionPersonnes" }, parameters = {
		@Parameter(name = "id", description = "L'identifiant pour la personne."
		, required = true, in = ParameterIn.PATH, example = "") })
@ApiResponses(value = {
    @ApiResponse(responseCode = "200", description = "OK", content = @Content(mediaType = "application/json", 
                           schema = @Schema(implementation = PersonneXtoImpl.class))),
    @ApiResponse(responseCode = "404", description = "La personne n'a pas été trouvée.") })
public ResponseEntity<PersonneXtoImpl> chercheParId(@PathVariable(name = "id", required = true) Long identifiant) {
....
}
```
#### Documentation pour les objets sérialisés

Au niveau des objets de type "XTO", seule l'annotation "***@Schema***" permet de rajouter une description pour chaque attribut (et au niveau de l'objet) : 
```java
@Schema(description = "Une personne pour l'application de démo")
public class PersonneXtoImpl implements Serializable {
   ...
}
```

```java
/** Le nom de la personne. Cette donnée est obligatoire. */
// Start of user code aee37c30f5d091a495526f636a3527bb
@JsonProperty("nom")
// End of user code
@Schema(description = "Le nom de la personne. Cette donnée est obligatoire.")
private String nom;
```
#### Affichage et tests

Il est ainsi possible (après lancement de l'application), d'utiliser l'outil open source Swagger UI qui permet d'afficher et de tester visuellement une API décrite avec Swagger/OpenAPI, ceci, directement dans un navigateur web. Swagger UI va lire le fichier de spécification et le transformer en une interface web qui permet :

- De naviguer dans les endpoints de l'API (groupés par ressource).
- De voir les paramètres, le corps des requêtes ainsi que les réponses attendues.
- D'exécuter des requêtes HTTP directement via les formulaires interactifs.

<div align="center">
  <img src="images/pcm-swagger-soa-2.png" alt="Open Api">
</div>

### 📐 Génération avancée
---
#### Mise à disposition de l'entity manager

Au niveau de la couche de persistance, pour l'accès à la base de données, il est préconisé de passer par la notion de "Repository". Spring Data fournit en effet  une abstraction très pratique pour la plupart des opérations CRUD et les requêtes simples ou modérément complexes. Cependant, il existe certains cas où il est préférable (ou nécessaire) d'utiliser directement l'EntityManager. Par exemple :

- Effectuer plusieurs opérations dans une seule transaction, avec un contrôle fin sur le flush, clear, ou l'ordre des opérations.
- Utiliser des requêtes dynamiques ou avec critères très complexes.
- Optimiser les performances (batchs, fetch tuning, etc.).
- Faire des utilisations avancées de Lock, Hints, FlushMode, etc...
- Contourner la gestion automatique par Spring Data.

Il est donc possible de demander expressément au générateur d'effectuer l'injection de l'Entity Manager. Comme, au niveau de la modélisation, il s'agit d'une information qui concerne la persistance, il est nécessaire d'agir au niveau de l'entité en positionnant la métadonnée "***ENTITY_MANAGER***". Cette métadonnée n'a pas besoin de corps, il est donc possible de supprimer ou non le commentaire associé lors de l'affectation de la métadonnée.

<div align="center">
  <img src="images/pcm-model-adv-entity-1.png" alt="Entity manager" width="500">
</div>

Visualisation de la métadonnée associée à l'entité "*Personne*" :

<img src="images/pcm-model-adv-entity-2.png" alt="Entity manager">

❗ Le résultat ne sera visible par contre, qu'au moment de la demande de génération de la couche de service puisque la classe d'implémentation de la persistance *[nom du service]JpaProvider* est générée uniquement lors de la création de la couche SOA. Par contre, tout service qui detecte l'utilisation de cette entité (en entrée ou en sortie) va automatiquement bénéficier d'un paramètre supplémentaire au niveau de son constructeur pour injecter et mettre à disposition du développeur l'Entity Manager. Ainsi, dans le cadre de l'application "demo", le code de la classe "*GestionPersonnesJpaProviderImpl*" devient : 

```java
@AdapterService
public class GestionPersonnesJpaProviderImpl implements GestionPersonnesProvider {

	// Start of user code 2129864a49adcaa3a812f92be467bf4e
	// End of user code

	/** Le gestionnaire de persistance de jpa. */
	final EntityManager entityManager;

	/** Gestionnaires de persistance disponibles. */
	final PersonneRepository personneRepository;

	/**
	 * Constructeur.
	 */
	@Autowired
	public GestionPersonnesJpaProviderImpl(final PersonneRepository personneRepository, EntityManager entityManager) {

		this.personneRepository = personneRepository;
		this.entityManager = entityManager;

		// Start of user code 2e3e969fd52202f4f94ef7456a361c15
		// End of user code
	}
	etc...
}
```

#### Utilisation du lazy loading    

Par défaut, dans les relations, toute entité référencée est automatiquement chargée en "EAGER", ainsi, si une entité référence une autre entité qui référence elle même une autre entité, etc... toute la grappe va être chargée et renvoyée au niveau du service REST. Il existe cependant de nombreux cas ou le chargement paresseux peut être préférable. **Pacman** met donc à disposition une métadonnée qui peut s'appliquer aux références entre les entités. 

Si on rajoute une entité au niveau de la modélisation déjà existante (par exemple, une personne habite à une ou plusieurs adresses), le diagramme devient le suivant : 

<img src="images/pcm-model-adv-entity-3.png" alt="Entity manager">

Il est alors possible de sélectionner le lien qui effectue la référence et de lui affecter la métadonnée "***FETCH_LAZY***". 

<div align="center">
  <img src="images/pcm-model-adv-entity-4.png" alt="Entity manager" width="500">
</div>

❗ Cela n'est pas montré au niveau de ce document, mais il est évident que la modification a aussi été reportée au niveau de la couche SOA avec rajout du DTO et de la relation associée.

Cette métadonnée n'a pas besoin de corps, il est donc possible pour le développeur de supprimer ou non la description pour la métadonnée.

<img src="images/pcm-model-adv-entity-5.png" alt="Entity manager" >

Au niveau du code généré, un nouvel attribut pour la classe "*PersonneEntityImpl*" est créé, avec le code suivant : 

```java
@OneToMany(fetch = FetchType.LAZY, mappedBy = "personne")
private List<AdresseEntityImpl> habite;
```
Sans annotation le code aurait simplement été du type (par défaut) : 

```java
@OneToMany(fetch = FetchType.EAGER, mappedBy = "personne")
private List<AdresseEntityImpl> habite;
```
Par contre une différence majeure est visible au niveau des mappeurs d'infrastructure, au niveau de la recopie de la liste, le mappeur vérifie auparavant si l'entité référencée est toujours pilotable par JPA. Cela évite de demander le chargement lors de la recopie des objets, recopie encore une fois inhérente à l'architecture hexagonale. 

Le code devient alors le suivant : 

```java
public static PersonneDtoImpl toDto(final PersonneEntityImpl entity) {
	if (null == entity) {
		return null;
	}
	PersonneDtoImpl dto = new PersonneDtoImpl();
	try {

		dto.setPersonne_id(entity.getPersonne_id());
		dto.setNom(entity.getNom());
		dto.setPrenom(entity.getPrenom());
		dto.setAge(entity.getAge());
		dto.setHabite(Hibernate.isInitialized(entity.getHabite())
				? entity.getHabite().stream().map(o -> AdresseMapper.toDto(o)).collect(Collectors.toList())
				: new ArrayList<AdresseDtoImpl>());
		dto.setXtopsup(entity.getXtopsup());
		dto.setXdmaj(entity.getXdmaj());
		dto.setXuuid(entity.getXuuid());

		// Start of user code 856cc109a8cab6eb0a3676613acc6f8f
		// End of user code

	} catch (Exception e) {
		throw new DemoMapperException("Impossible de mapper la classe : PersonneDtoImpl");
	}
	return dto;
}
```
#### Utilisation de cascade

En JPA (Java Persistence API), l'attribut cascade est utilisé pour propager automatiquement certaines opérations (comme persist, merge, remove, etc.) d'une entité parent vers ses entités enfants associées via une relation (@OneToMany, @ManyToOne, @OneToOne, @ManyToMany).

Pour rappel, les différentes valeurs possibles de propagation pour cet attribut sont :

| **Valeur** | **Description** | **Opérations couvertes** |
|------------------------|------------------------------|-------------------------------------|
| `CascadeType.ALL`       | Applique toutes les opérations de persistance | `PERSIST`, `MERGE`, `REMOVE`, `REFRESH`, `DETACH` |
| `CascadeType.PERSIST`   | Propage l'opération de persistance  | `PERSIST` |
| `CascadeType.MERGE`     | Propage l'opération de fusion  | `MERGE` |
| `CascadeType.REMOVE`    | Propage l'opération de suppression  | `REMOVE`  |
| `CascadeType.REFRESH`   | Propage l'opération de rafraîchissement  | `REFRESH`      |
| `CascadeType.DETACH`    | Propage l'opération de détachement  | `DETACH`             |


Si besoin, il est possible d'ajouter le paramètre "*Cascade*" dans le cadre du chargement des relations. Se positionner sur la relation et rajouter une métadonnée "***CASCADE***". Ici le corps de la métadonnée est important, supprimer la description et renseigner le type de "*Cascade*" désiré.

<div align="center">
  <img src="images/pcm-model-adv-entity-7.png" alt="Cascade" width="500">
</div>

Une fois la demande de génération de la couche de persistance effectuée, le code des relations devient alors : 

- Pour ***PersonneEntityImpl*** : 
 
```java
@OneToMany(fetch = FetchType.EAGER, cascade = CascadeType.PERSIST, mappedBy = "personne")
private List<AdresseEntityImpl> habite;
```
- Pour ***AdresseEntityImpl*** : 

```java
@ManyToOne()
@JoinColumn(name = "PERSONNE_ID", nullable = false)
private PersonneEntityImpl personne;
```

Il est bien entendu possible au niveau de la métadonnée, de rentrer plusieurs valeurs séparées par une virgule, par exemple "*PERSIST, MERGE, DETACH*" donnera à la génération : 

```java
@OneToMany(fetch = FetchType.EAGER, cascade = {CascadeType.PERSIST, CascadeType.MERGE, CascadeType.DETACH}, mappedBy = "personne")
private List<AdresseEntityImpl> habite;
```

#### Utilisation des transactions

Il est possible de positionner des transactions soit directement au niveau de l'infrastructure pour la couche de persistance, soit au niveau plus général de la couche métier. Dans le cas de la couche d'infrastructure, des balises de type "*user code*" permettent de positionner l'annotation "***@Transactionnal***" de JPA au niveau de la classe ***[nom du service]JpaProviderImpl*** : 

```java
// Start of user code 488633ccb55331e8e15a31ef0159efbc
@Transactional
// End of user code
private PersonneEntityImpl sauvegarde_invoke(final PersonneDtoImpl personne, etc....) {
   // Start of user code 0d7aeafd27536987cf0cf491de14ca07
   opération 1
   opération 2
   etc...
   // End of user code
}
```

Comme précité, il est aussi possible de poser l'annotation plus haut au niveau de la couche métier sur la classe ***[nom du service]ServiceImpl***, soit directement sur la totalité de la classe : 

```java
// Start of user code 4a236703b9d5317c198dc3e3d6db3fc6
@Transactionnal
// End of user code
@DomainService
public class GestionPersonnesServiceImpl implements GestionPersonnesService {
   etc...
}
```
soit au niveau d'une ou plusieurs opérations : 

```java
// Start of user code ea90c22bb8cac819a5c286613bb46870
@Transactionnal
// End of user code
@Override
@Requirement(value = { RequirementsEnum.REQ_PERSONNE_AGE })
public PersonneDtoImpl sauvegarde(final PersonneDtoImpl personne, etc...) {
   etc...
}
```

❗ Dans le dernier cas, il s'agit ici de l'annotation ***@Transactionnal*** du domaine (**[package racine].domain.Transactionnal***) et non celle de JPA, puisque le domaine est totalement indépendant de toute technologie. Pour rappel, cette annotation est gérée automatiquement grâce aux classes situées dans le package d'infrastructure : ***[package racine].infra***

#### Utilisation de l'héritage

❗ La modélisation de l'héritage est maintenant pleinement supportée depuis la version 5.1.0 de **Pacman**.

Avec **Pacman** l'héritage entre entités est supporté afin de favoriser la réutilisation et la structuration du modèle métier. Cependant, de manière générale, il est conseillé de ne pas en abuser car il ne faut pas oublier que l'implémentation de l'héritage en JPA peut introduire une complexité technique non négligeable et avoir un impact négatif sur les performances.

En effet, si JPA propose par défaut plusieurs stratégies de mapping pour l'héritage, aucune des stratégies disponibles (SINGLE\_TABLE, JOINED, TABLE\_PER\_CLASS) n'est pleinement satisfaisante. Chacune présente des compromis importants en termes de performances, de lisibilité des données ou de complexité des requêtes SQL générées. Par exemple, la stratégie SINGLE\_TABLE centralise toutes les entités dans une seule table avec des colonnes parfois inutilisées, ce qui peut alourdir la structure et la maintenance. La stratégie JOINED, plus propre sur le plan du modèle relationnel, implique de multiples jointures coûteuses à l'exécution. Quant à TABLE\_PER\_CLASS, elle rend les requêtes globales complexes voire inefficaces. 

Ces limitations font que l'héritage JPA doit être abordé avec prudence. Il est donc recommandé de l'utiliser avec parcimonie et uniquement lorsqu'il apporte une réelle valeur métier, afin de garantir un code généré plus simple, plus lisible et plus efficace à l'exécution.

Cela dit,  **Pacman** permet de pallier pour majeure partie à ces limitations car il génère sa propre implémentation de l'héritage.  

Les règles sont les suivantes : 

- Tous les attributs définis dans les entités parentes sont automatiquement repris dans les sous-entités.
- Toutes les relations définies dans les entités parentes sont automatiquement reprises dans les sous-entités. 
- Ceci implique la création d'une table de liaison par sous-entité lors de relations bidirectionnelles de type (0,\*) ou (1,\*).
- Ceci implique la multiplication des identifiants pour les clés étrangères dans le cas des relations non-bidirectionnelles de type (0,\*) ou (1,\*).

A titre indicatif, voici un exemple de modélisation avec héritage qui regroupe l'ensemble des possibilités disponibles (au niveau des différentes relations) par **Pacman**.

<div align="center">
  <img src="images/pcm-model-heritage-1.png" alt="Modélisation héritage" >
</div>

On suppose ici (pour l'exemple), que la couleur est unique, qu'une voiture peut être bicolore et que de même, si un véhicule peut transporter plusieurs passagers, un passager ne peut monter que dans un seul véhicule...

Et ci-dessous le code SQL généré (ne sont pas présentées pour l'instant les couches Java au niveau entités et objets métier) : 

```sql
/******************************************************************/
/* Base de donnees:      h2                                       */
/* Application:          demo                                     */
/* Date de creation:     02/06/2025 12:59:43                      */
/******************************************************************/

/******************************************************************/
/* Sequences                                                      */
/******************************************************************/
create sequence CAMION_SEQ start with 1;
create sequence MOTO_SEQ start with 1;
create sequence FOURGONNETTE_SEQ start with 1;
create sequence CITADINE_SEQ start with 1;
create sequence BERLINE_SEQ start with 1;
create sequence COULEUR_SEQ start with 1;
create sequence REMORQUE_SEQ start with 1;
create sequence GARAGE_SEQ start with 1;
create sequence CONDUCTEURPRINCIPAL_SEQ start with 1;
create sequence TRAJET_SEQ start with 1;
create sequence PROPRIETAIRE_SEQ start with 1;
create sequence PASSAGER_SEQ start with 1;

/******************************************************************/
/* TABLE : CAMION                                                 */
/******************************************************************/
create table CAMION
(
  /* PK de la table CAMION */
  CAMION_ID NUMBER(19) not null,
  TYPECAMION VARCHAR(100) not null,
  CHARGEUTILE NUMBER(10) not null,
  IMMATRICULATIONVEHICULE VARCHAR(100) not null,
  MARQUEVEHICULE VARCHAR(100) not null,
  TYPECARBURANT VARCHAR(100),
  /* FK vers la table CONDUCTEURPRINCIPAL */
  CONDUCTEURPRINCIPAL_ID NUMBER(19),
  /* FK vers la table GARAGE */
  GARAGE_ID NUMBER(19),
  /* FK vers la table PROPRIETAIRE */
  PROPRIETAIRE_ID NUMBER(19) not null,
  /* FK vers la table REMORQUE */
  REMORQUE_ID NUMBER(19),
  /* FK vers la table CAMION */
  APOURVEHICULEDEREMPLACEMENT_ID NUMBER(19),
  constraint CAMION_PK1_1 primary key (CAMION_ID)
);
create index CAMION_IDX1_1 on CAMION(CONDUCTEURPRINCIPAL_ID);
create index CAMION_IDX1_2 on CAMION(GARAGE_ID);
create index CAMION_IDX1_3 on CAMION(PROPRIETAIRE_ID);
create index CAMION_IDX1_4 on CAMION(REMORQUE_ID);
create index CAMION_IDX1_5 on CAMION(APOURVEHICULEDEREMPLACEMENT_ID);

comment on column CAMION.CAMION_ID is 'Clé primaire pour la table CAMION';
comment on column CAMION.CHARGEUTILE is 'commentaire attribut utilitaire';
comment on column CAMION.IMMATRICULATIONVEHICULE is 'commentaire attribute vehicule';

/******************************************************************/
/* TABLE : MOTO                                                   */
/******************************************************************/
create table MOTO
(
  /* PK de la table MOTO */
  MOTO_ID NUMBER(19) not null,
  TYPETRANSMISSION VARCHAR(100) not null,
  NBPLACES NUMBER(10) not null,
  TYPEMOTORISATION VARCHAR(100) not null,
  IMMATRICULATIONVEHICULE VARCHAR(100) not null,
  MARQUEVEHICULE VARCHAR(100) not null,
  TYPECARBURANT VARCHAR(100),
  /* FK vers la table CONDUCTEURPRINCIPAL */
  CONDUCTEURPRINCIPAL_ID NUMBER(19),
  /* FK vers la table GARAGE */
  GARAGE_ID NUMBER(19),
  /* FK vers la table PROPRIETAIRE */
  PROPRIETAIRE_ID NUMBER(19) not null,
  /* FK vers la table MOTO */
  APOURVEHICULEDEREMPLACEMENT_ID NUMBER(19),
  constraint MOTO_PK1_1 primary key (MOTO_ID)
);
create index MOTO_IDX1_1 on MOTO(CONDUCTEURPRINCIPAL_ID);
create index MOTO_IDX1_2 on MOTO(GARAGE_ID);
create index MOTO_IDX1_3 on MOTO(PROPRIETAIRE_ID);
create index MOTO_IDX1_4 on MOTO(APOURVEHICULEDEREMPLACEMENT_ID);

comment on column MOTO.MOTO_ID is 'Clé primaire pour la table MOTO';
comment on column MOTO.NBPLACES is 'commentaire pesonnel';
comment on column MOTO.IMMATRICULATIONVEHICULE is 'commentaire attribute vehicule';

/******************************************************************/
/* TABLE : FOURGONNETTE                                           */
/******************************************************************/
create table FOURGONNETTE
(
  /* PK de la table FOURGONNETTE */
  FOURGONNETTE_ID NUMBER(19) not null,
  HAUTEURSEUILCHARGEMENT NUMBER(10) not null,
  CHARGEUTILE NUMBER(10) not null,
  IMMATRICULATIONVEHICULE VARCHAR(100) not null,
  MARQUEVEHICULE VARCHAR(100) not null,
  TYPECARBURANT VARCHAR(100),
  /* FK vers la table CONDUCTEURPRINCIPAL */
  CONDUCTEURPRINCIPAL_ID NUMBER(19),
  /* FK vers la table GARAGE */
  GARAGE_ID NUMBER(19),
  /* FK vers la table PROPRIETAIRE */
  PROPRIETAIRE_ID NUMBER(19) not null,
  /* FK vers la table FOURGONNETTE */
  APOURVEHICULEDEREMPLACEMENT_ID NUMBER(19),
  constraint FOURGONNETTE_PK1_1 primary key (FOURGONNETTE_ID)
);
create index FOURGONNETTE_IDX1_1 on FOURGONNETTE(CONDUCTEURPRINCIPAL_ID);
create index FOURGONNETTE_IDX1_2 on FOURGONNETTE(GARAGE_ID);
create index FOURGONNETTE_IDX1_3 on FOURGONNETTE(PROPRIETAIRE_ID);
create index FOURGONNETTE_IDX1_4 on FOURGONNETTE(APOURVEHICULEDEREMPLACEMENT_ID);

comment on column FOURGONNETTE.FOURGONNETTE_ID is 'Clé primaire pour la table FOURGONNETTE';
comment on column FOURGONNETTE.CHARGEUTILE is 'commentaire attribut utilitaire';
comment on column FOURGONNETTE.IMMATRICULATIONVEHICULE is 'commentaire attribute vehicule';

/******************************************************************/
/* TABLE : CITADINE                                               */
/******************************************************************/
create table CITADINE
(
  /* PK de la table CITADINE */
  CITADINE_ID NUMBER(19) not null,
  ATTRIBUTECITADINE VARCHAR(100) not null,
  NORMEANTIPOLLUTION VARCHAR(100) not null,
  NBPLACES NUMBER(10) not null,
  TYPEMOTORISATION VARCHAR(100) not null,
  IMMATRICULATIONVEHICULE VARCHAR(100) not null,
  MARQUEVEHICULE VARCHAR(100) not null,
  TYPECARBURANT VARCHAR(100),
  /* FK vers la table CONDUCTEURPRINCIPAL */
  CONDUCTEURPRINCIPAL_ID NUMBER(19),
  /* FK vers la table GARAGE */
  GARAGE_ID NUMBER(19),
  /* FK vers la table PROPRIETAIRE */
  PROPRIETAIRE_ID NUMBER(19) not null,
  /* FK vers la table CITADINE */
  APOURVEHICULEDEREMPLACEMENT_ID NUMBER(19),
  constraint CITADINE_PK1_1 primary key (CITADINE_ID)
);
create index CITADINE_IDX1_1 on CITADINE(CONDUCTEURPRINCIPAL_ID);
create index CITADINE_IDX1_2 on CITADINE(GARAGE_ID);
create index CITADINE_IDX1_3 on CITADINE(PROPRIETAIRE_ID);
create index CITADINE_IDX1_4 on CITADINE(APOURVEHICULEDEREMPLACEMENT_ID);

comment on column CITADINE.CITADINE_ID is 'Clé primaire pour la table CITADINE';
comment on column CITADINE.NORMEANTIPOLLUTION is 'commentaire attribut voiture';
comment on column CITADINE.NBPLACES is 'commentaire pesonnel';
comment on column CITADINE.IMMATRICULATIONVEHICULE is 'commentaire attribute vehicule';

/******************************************************************/
/* TABLE : BERLINE                                                */
/******************************************************************/
create table BERLINE
(
  /* PK de la table BERLINE */
  BERLINE_ID NUMBER(19) not null,
  ATTRIBUTBERLINE VARCHAR(100) not null,
  NORMEANTIPOLLUTION VARCHAR(100) not null,
  NBPLACES NUMBER(10) not null,
  TYPEMOTORISATION VARCHAR(100) not null,
  IMMATRICULATIONVEHICULE VARCHAR(100) not null,
  MARQUEVEHICULE VARCHAR(100) not null,
  TYPECARBURANT VARCHAR(100),
  /* FK vers la table CONDUCTEURPRINCIPAL */
  CONDUCTEURPRINCIPAL_ID NUMBER(19),
  /* FK vers la table GARAGE */
  GARAGE_ID NUMBER(19),
  /* FK vers la table PROPRIETAIRE */
  PROPRIETAIRE_ID NUMBER(19) not null,
  /* FK vers la table BERLINE */
  APOURVEHICULEDEREMPLACEMENT_ID NUMBER(19),
  constraint BERLINE_PK1_1 primary key (BERLINE_ID)
);
create index BERLINE_IDX1_1 on BERLINE(CONDUCTEURPRINCIPAL_ID);
create index BERLINE_IDX1_2 on BERLINE(GARAGE_ID);
create index BERLINE_IDX1_3 on BERLINE(PROPRIETAIRE_ID);
create index BERLINE_IDX1_4 on BERLINE(APOURVEHICULEDEREMPLACEMENT_ID);

comment on column BERLINE.BERLINE_ID is 'Clé primaire pour la table BERLINE';
comment on column BERLINE.NORMEANTIPOLLUTION is 'commentaire attribut voiture';
comment on column BERLINE.NBPLACES is 'commentaire pesonnel';
comment on column BERLINE.IMMATRICULATIONVEHICULE is 'commentaire attribute vehicule';

/******************************************************************/
/* TABLE : COULEUR                                                */
/******************************************************************/
create table COULEUR
(
  /* PK de la table COULEUR */
  COULEUR_ID NUMBER(19) not null,
  TYPECOULEUR VARCHAR(100) not null,
  /* FK vers la table CAMION */
  CAMION_ID NUMBER(19),
  /* FK vers la table MOTO */
  MOTO_ID NUMBER(19),
  /* FK vers la table FOURGONNETTE */
  FOURGONNETTE_ID NUMBER(19),
  /* FK vers la table CITADINE */
  CITADINE_ID NUMBER(19),
  /* FK vers la table BERLINE */
  BERLINE_ID NUMBER(19),
  constraint COULEUR_PK1_1 primary key (COULEUR_ID)
);
create index COULEUR_IDX1_1 on COULEUR(CAMION_ID);
create index COULEUR_IDX1_2 on COULEUR(MOTO_ID);
create index COULEUR_IDX1_3 on COULEUR(FOURGONNETTE_ID);
create index COULEUR_IDX1_4 on COULEUR(CITADINE_ID);
create index COULEUR_IDX1_5 on COULEUR(BERLINE_ID);

comment on table COULEUR is 'commentaire couleur';
comment on column COULEUR.COULEUR_ID is 'Clé primaire pour la table COULEUR';

/******************************************************************/
/* TABLE : REMORQUE                                               */
/******************************************************************/
create table REMORQUE
(
  /* PK de la table REMORQUE */
  REMORQUE_ID NUMBER(19) not null,
  TYPEREMORQUE VARCHAR(100) not null,
  constraint REMORQUE_PK1_1 primary key (REMORQUE_ID)
);

comment on column REMORQUE.REMORQUE_ID is 'Clé primaire pour la table REMORQUE';

/******************************************************************/
/* TABLE : GARAGE                                                 */
/******************************************************************/
create table GARAGE
(
  /* PK de la table GARAGE */
  GARAGE_ID NUMBER(19) not null,
  NOMGARAGE VARCHAR(100) not null,
  constraint GARAGE_PK1_1 primary key (GARAGE_ID)
);

comment on table GARAGE is 'commentaire usine';
comment on column GARAGE.GARAGE_ID is 'Clé primaire pour la table GARAGE';

/******************************************************************/
/* TABLE : CONDUCTEURPRINCIPAL                                    */
/******************************************************************/
create table CONDUCTEURPRINCIPAL
(
  /* PK de la table CONDUCTEURPRINCIPAL */
  CONDUCTEURPRINCIPAL_ID NUMBER(19) not null,
  NOMCONDUCTEURPRINCIPAL VARCHAR(100) not null,
  constraint CONDUCTEURPRINCIPAL_PK1_1 primary key (CONDUCTEURPRINCIPAL_ID)
);

comment on column CONDUCTEURPRINCIPAL.CONDUCTEURPRINCIPAL_ID is 'Clé primaire pour la table CONDUCTEURPRINCIPAL';

/******************************************************************/
/* TABLE : TRAJET                                                 */
/******************************************************************/
create table TRAJET
(
  /* PK de la table TRAJET */
  TRAJET_ID NUMBER(19) not null,
  TYPETRAJET VARCHAR(100) not null,
  constraint TRAJET_PK1_1 primary key (TRAJET_ID)
);

comment on column TRAJET.TRAJET_ID is 'Clé primaire pour la table TRAJET';

/******************************************************************/
/* TABLE : PROPRIETAIRE                                           */
/******************************************************************/
create table PROPRIETAIRE
(
  /* PK de la table PROPRIETAIRE */
  PROPRIETAIRE_ID NUMBER(19) not null,
  NOMPROPRIETAIRE VARCHAR(100) not null,
  constraint PROPRIETAIRE_PK1_1 primary key (PROPRIETAIRE_ID)
);

comment on column PROPRIETAIRE.PROPRIETAIRE_ID is 'Clé primaire pour la table PROPRIETAIRE';

/******************************************************************/
/* TABLE : PASSAGER                                               */
/******************************************************************/
create table PASSAGER
(
  /* PK de la table PASSAGER */
  PASSAGER_ID NUMBER(19) not null,
  NOMPASSAGER VARCHAR(100) not null,
  /* FK vers la table CAMION */
  CAMION_ID NUMBER(19),
  /* FK vers la table MOTO */
  MOTO_ID NUMBER(19),
  /* FK vers la table FOURGONNETTE */
  FOURGONNETTE_ID NUMBER(19),
  /* FK vers la table CITADINE */
  CITADINE_ID NUMBER(19),
  /* FK vers la table BERLINE */
  BERLINE_ID NUMBER(19),
  constraint PASSAGER_PK1_1 primary key (PASSAGER_ID)
);
create index PASSAGER_IDX1_1 on PASSAGER(CAMION_ID);
create index PASSAGER_IDX1_2 on PASSAGER(MOTO_ID);
create index PASSAGER_IDX1_3 on PASSAGER(FOURGONNETTE_ID);
create index PASSAGER_IDX1_4 on PASSAGER(CITADINE_ID);
create index PASSAGER_IDX1_5 on PASSAGER(BERLINE_ID);

comment on column PASSAGER.PASSAGER_ID is 'Clé primaire pour la table PASSAGER';

/******************************************************************/
/* TABLE DE LIAISON : CAMION_EFFECTUETRAJET                       */
/******************************************************************/
create table CAMION_EFFECTUETRAJET
(
  CAMION_ID NUMBER(19) not null,
  TRAJET_ID NUMBER(19) not null,
  constraint CAMION_EFFECTUETRAJET_PK2_1 primary key (CAMION_ID, TRAJET_ID)
);


/******************************************************************/
/* TABLE DE LIAISON : MOTO_EFFECTUETRAJET                         */
/******************************************************************/
create table MOTO_EFFECTUETRAJET
(
  MOTO_ID NUMBER(19) not null,
  TRAJET_ID NUMBER(19) not null,
  constraint MOTO_EFFECTUETRAJET_PK2_1 primary key (MOTO_ID, TRAJET_ID)
);


/******************************************************************/
/* TABLE DE LIAISON : FOURGONNETTE_EFFECTUETRAJET                 */
/******************************************************************/
create table FOURGONNETTE_EFFECTUETRAJET
(
  FOURGONNETTE_ID NUMBER(19) not null,
  TRAJET_ID NUMBER(19) not null,
  constraint FOURGONNETTE_EFFECTUETRAJET_PK2_1 primary key (FOURGONNETTE_ID, TRAJET_ID)
);


/******************************************************************/
/* TABLE DE LIAISON : CITADINE_EFFECTUETRAJET                     */
/******************************************************************/
create table CITADINE_EFFECTUETRAJET
(
  CITADINE_ID NUMBER(19) not null,
  TRAJET_ID NUMBER(19) not null,
  constraint CITADINE_EFFECTUETRAJET_PK2_1 primary key (CITADINE_ID, TRAJET_ID)
);


/******************************************************************/
/* TABLE DE LIAISON : BERLINE_EFFECTUETRAJET                      */
/******************************************************************/
create table BERLINE_EFFECTUETRAJET
(
  BERLINE_ID NUMBER(19) not null,
  TRAJET_ID NUMBER(19) not null,
  constraint BERLINE_EFFECTUETRAJET_PK2_1 primary key (BERLINE_ID, TRAJET_ID)
);


/******************************************************************/
/* Contraintes                                                    */
/******************************************************************/
alter table CAMION add constraint CAMION_FK1_1 foreign key (CONDUCTEURPRINCIPAL_ID) references CONDUCTEURPRINCIPAL (CONDUCTEURPRINCIPAL_ID);
alter table CAMION add constraint CAMION_FK1_2 foreign key (GARAGE_ID) references GARAGE (GARAGE_ID);
alter table CAMION add constraint CAMION_FK1_3 foreign key (PROPRIETAIRE_ID) references PROPRIETAIRE (PROPRIETAIRE_ID);
alter table CAMION add constraint CAMION_FK1_4 foreign key (REMORQUE_ID) references REMORQUE (REMORQUE_ID);
alter table CAMION add constraint CAMION_FK1_5 foreign key (APOURVEHICULEDEREMPLACEMENT_ID) references CAMION (CAMION_ID);
alter table MOTO add constraint MOTO_FK1_1 foreign key (CONDUCTEURPRINCIPAL_ID) references CONDUCTEURPRINCIPAL (CONDUCTEURPRINCIPAL_ID);
alter table MOTO add constraint MOTO_FK1_2 foreign key (GARAGE_ID) references GARAGE (GARAGE_ID);
alter table MOTO add constraint MOTO_FK1_3 foreign key (PROPRIETAIRE_ID) references PROPRIETAIRE (PROPRIETAIRE_ID);
alter table MOTO add constraint MOTO_FK1_4 foreign key (APOURVEHICULEDEREMPLACEMENT_ID) references MOTO (MOTO_ID);
alter table FOURGONNETTE add constraint FOURGONNETTE_FK1_1 foreign key (CONDUCTEURPRINCIPAL_ID) references CONDUCTEURPRINCIPAL (CONDUCTEURPRINCIPAL_ID);
alter table FOURGONNETTE add constraint FOURGONNETTE_FK1_2 foreign key (GARAGE_ID) references GARAGE (GARAGE_ID);
alter table FOURGONNETTE add constraint FOURGONNETTE_FK1_3 foreign key (PROPRIETAIRE_ID) references PROPRIETAIRE (PROPRIETAIRE_ID);
alter table FOURGONNETTE add constraint FOURGONNETTE_FK1_4 foreign key (APOURVEHICULEDEREMPLACEMENT_ID) references FOURGONNETTE (FOURGONNETTE_ID);
alter table CITADINE add constraint CITADINE_FK1_1 foreign key (CONDUCTEURPRINCIPAL_ID) references CONDUCTEURPRINCIPAL (CONDUCTEURPRINCIPAL_ID);
alter table CITADINE add constraint CITADINE_FK1_2 foreign key (GARAGE_ID) references GARAGE (GARAGE_ID);
alter table CITADINE add constraint CITADINE_FK1_3 foreign key (PROPRIETAIRE_ID) references PROPRIETAIRE (PROPRIETAIRE_ID);
alter table CITADINE add constraint CITADINE_FK1_4 foreign key (APOURVEHICULEDEREMPLACEMENT_ID) references CITADINE (CITADINE_ID);
alter table BERLINE add constraint BERLINE_FK1_1 foreign key (CONDUCTEURPRINCIPAL_ID) references CONDUCTEURPRINCIPAL (CONDUCTEURPRINCIPAL_ID);
alter table BERLINE add constraint BERLINE_FK1_2 foreign key (GARAGE_ID) references GARAGE (GARAGE_ID);
alter table BERLINE add constraint BERLINE_FK1_3 foreign key (PROPRIETAIRE_ID) references PROPRIETAIRE (PROPRIETAIRE_ID);
alter table BERLINE add constraint BERLINE_FK1_4 foreign key (APOURVEHICULEDEREMPLACEMENT_ID) references BERLINE (BERLINE_ID);
alter table COULEUR add constraint COULEUR_FK1_1 foreign key (CAMION_ID) references CAMION (CAMION_ID);
alter table COULEUR add constraint COULEUR_FK1_2 foreign key (MOTO_ID) references MOTO (MOTO_ID);
alter table COULEUR add constraint COULEUR_FK1_3 foreign key (FOURGONNETTE_ID) references FOURGONNETTE (FOURGONNETTE_ID);
alter table COULEUR add constraint COULEUR_FK1_4 foreign key (CITADINE_ID) references CITADINE (CITADINE_ID);
alter table COULEUR add constraint COULEUR_FK1_5 foreign key (BERLINE_ID) references BERLINE (BERLINE_ID);
alter table PASSAGER add constraint PASSAGER_FK1_1 foreign key (CAMION_ID) references CAMION (CAMION_ID);
alter table PASSAGER add constraint PASSAGER_FK1_2 foreign key (MOTO_ID) references MOTO (MOTO_ID);
alter table PASSAGER add constraint PASSAGER_FK1_3 foreign key (FOURGONNETTE_ID) references FOURGONNETTE (FOURGONNETTE_ID);
alter table PASSAGER add constraint PASSAGER_FK1_4 foreign key (CITADINE_ID) references CITADINE (CITADINE_ID);
alter table PASSAGER add constraint PASSAGER_FK1_5 foreign key (BERLINE_ID) references BERLINE (BERLINE_ID);
alter table CAMION_EFFECTUETRAJET add constraint CAMION_EFFECTUETRAJET_FK1_1 foreign key (CAMION_ID) references CAMION (CAMION_ID);
alter table CAMION_EFFECTUETRAJET add constraint CAMION_EFFECTUETRAJET_FK1_2 foreign key (TRAJET_ID) references TRAJET (TRAJET_ID);
alter table MOTO_EFFECTUETRAJET add constraint MOTO_EFFECTUETRAJET_FK1_1 foreign key (MOTO_ID) references MOTO (MOTO_ID);
alter table MOTO_EFFECTUETRAJET add constraint MOTO_EFFECTUETRAJET_FK1_2 foreign key (TRAJET_ID) references TRAJET (TRAJET_ID);
alter table FOURGONNETTE_EFFECTUETRAJET add constraint FOURGONNETTE_EFFECTUETRAJET_FK1_1 foreign key (FOURGONNETTE_ID) references FOURGONNETTE (FOURGONNETTE_ID);
alter table FOURGONNETTE_EFFECTUETRAJET add constraint FOURGONNETTE_EFFECTUETRAJET_FK1_2 foreign key (TRAJET_ID) references TRAJET (TRAJET_ID);
alter table CITADINE_EFFECTUETRAJET add constraint CITADINE_EFFECTUETRAJET_FK1_1 foreign key (CITADINE_ID) references CITADINE (CITADINE_ID);
alter table CITADINE_EFFECTUETRAJET add constraint CITADINE_EFFECTUETRAJET_FK1_2 foreign key (TRAJET_ID) references TRAJET (TRAJET_ID);
alter table BERLINE_EFFECTUETRAJET add constraint BERLINE_EFFECTUETRAJET_FK1_1 foreign key (BERLINE_ID) references BERLINE (BERLINE_ID);
alter table BERLINE_EFFECTUETRAJET add constraint BERLINE_EFFECTUETRAJET_FK1_2 foreign key (TRAJET_ID) references TRAJET (TRAJET_ID);
```

Si on effectue une modélisation inverse avec un outil de modélisation à partir du script SQL généré par  **Pacman** , on peut mieux visualiser les différentes relations qui seront effectivement appliquées au niveau de la base de données (les impacts majeurs ont été entourés avec un cadre de couleur rouge) : 

<div align="center">
  <img src="images/pcm-model-heritage-2.png" alt="Modélisation héritage" >
</div>

#### Exemple de modélisation avancée

Voici à titre d'exemple, une modélisation pour la couche de persistance qui permet de visualiser rapidement l'ensemble des possibilités disponibles, on ne s'intéresse ici qu'a l'entité principale afin principalement de montrer les différentes relations générées. 

<div align="center">
  <img src="images/pcm-model-adv-entity-8.png" alt="Entity manager">
</div>

Et le code des relations associées pour l'entité principale *PersonneDetailEntityImpl* : 

```java
@Entity
@Table(name = "TBL_PERSONNE_DETAIL", schema = "SCH")
@SequenceGenerator(name = "PERSONNEDETAIL_SEQUENCE", sequenceName = "SCH.TBL_PERSONNE_DETAIL_SEQ", allocationSize = 1)
@SQLDelete(sql = "UPDATE SCH.TBL_PERSONNE SET xtopsup = true WHERE TBL_PERSONNE_DETAIL_ID = ?")
@SQLRestriction("xtopsup = false")
public class PersonneDetailEntityImpl extends DemoEntityAbs {

   // CONSTANTES ET ATTRIBUTS
   // Start of user code d7bbcbe6a7acc56177d5556a145d9bb1

   // End of user code

   /** Id. */
   @Id
   @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "PERSONNEDETAIL_SEQUENCE")
   @Column(name = "TBL_PERSONNE_DETAIL_ID", nullable = false)
   private Long personneDetail_id;

   /** Le numéro de sécurité sociale pour la personne. */
   // Start of user code 2fc90baa97ca768b902d1318a899060e
   // End of user code
   @Column(name = "NUMSECU", nullable = false)
   private String numSecu;

   /** L'âge de la personne. */
   // Start of user code 7d637d275668ed6d41a9b97e6ad3a556
   // End of user code
   @Column(name = "AGE", nullable = true)
   private Integer age;

   /** Le genre de la personne. */
   // Start of user code 7f80095aea4d66af1121f1fbe916066d
   // End of user code
   @Column(name = "GENRE", nullable = false)
   private String genre;

   /** La date de naissance pour la personne. */
   // Start of user code 204e5968d93f74819a495317664f9a8a
   // End of user code
   @Column(name = "DATENAISSANCE", nullable = true, columnDefinition = "DATE")
   private LocalDate dateNaissance;

   /** Le nom pour la personne (hérité). */
   // Start of user code aee37c30f5d091a495526f636a3527bb
   // End of user code
   @Column(name = "NOM", nullable = false)
   private String nom;

   /** Le prénom pour la personne (hérité). */
   // Start of user code 209f4226d4ca0e91af3607674c06a9bc
   // End of user code
   @Column(name = "PRENOM", nullable = false)
   private String prenom;

   /** La liste des adresses pour la personne. */
   // Start of user code d6d3f83da68f8d7a4af10f3792bc571a
   // End of user code
   @OneToMany(fetch = FetchType.EAGER, mappedBy = "personneDetail")
   private List<AdresseEntityImpl> aPourAdresse;

   /** La mère pour la personne. */
   // Start of user code 4f8b5bff6538bc508d8cc45e8a1ec6dd
   // End of user code
   @ManyToOne(fetch = FetchType.EAGER)
   @JoinColumn(name = "APOURMERE_ID", referencedColumnName = "TBL_PERSONNEDETAIL_ID", nullable = false)
   private PersonneDetailEntityImpl aPourMere;

   /** Le père pour la personne. */
   // Start of user code 88bb032457e70f1191a3c6542f38fce4
   // End of user code
   @ManyToOne(fetch = FetchType.EAGER)
   @JoinColumn(name = "APOURPERE_ID", referencedColumnName = "TBL_PERSONNEDETAIL_ID", nullable = false)
   private PersonneDetailEntityImpl aPourPere;

   /** La voiture principale pour la personne. */
   // Start of user code 08432f639b4515c84e5338822fea6baf
   // End of user code
   @ManyToOne(fetch = FetchType.EAGER)
   @JoinColumn(name = "TBL_VOITURE_ID", referencedColumnName = "TBL_VOITURE_ID", nullable = true)
   private VoitureEntityImpl voiture;

   /** La liste des frères pour la personne. */
   // Start of user code d06fd39424c52878b6c1b055a2469523
   // End of user code
   @ManyToMany(fetch = FetchType.EAGER, targetEntity = PersonneDetailEntityImpl.class)
   @JoinTable(name = "TBL_PERSONNEDETAILAPOURFRERE", schema = "SCH", joinColumns = @JoinColumn(name = "TBL_PERSONNEDETAIL_ID")
   , inverseJoinColumns = @JoinColumn(name = "TBL_PERSONNEDETAIL_1_ID"))
   private List<PersonneDetailEntityImpl> aPourFrere;

   /** La liste des loisirs pour la personne. */
   // Start of user code 373fdd8ab6e4368cee4c045b1594d983
   // End of user code
   @ManyToMany(fetch = FetchType.EAGER, targetEntity = LoisirEntityImpl.class)
   @JoinTable(name = "TBL_PERSONNEDETAILAPOURLOISIR", schema = "SCH", joinColumns = @JoinColumn(name = "TBL_PERSONNEDETAIL_ID")
   , inverseJoinColumns = @JoinColumn(name = "TBL_LOISIR_ID"))
   private Set<LoisirEntityImpl> aPourLoisir;

   /** La liste des soeurs pour la personne. */
   // Start of user code aa719428a3d8ea0dc0813733b65145c3
   // End of user code
   @ManyToMany(fetch = FetchType.EAGER, targetEntity = PersonneDetailEntityImpl.class)
   @JoinTable(name = "TBL_PERSONNEDETAILAPOURSOEUR", schema = "SCH", joinColumns = @JoinColumn(name = "TBL_PERSONNEDETAIL_ID")
   , inverseJoinColumns = @JoinColumn(name = "TBL_PERSONNEDETAIL_1_ID"))
   private List<PersonneDetailEntityImpl> aPourSoeur;
   
   etc...
}
```

Au niveau du script de création pour la base de données, comme il y a une notion d'héritage qui a été modélisée (uniquement pour pouvoir renvoyer des objets *personneEntityIml* et *personneDetailEntityImpl*, une seule table est créée, la table *TBL_PERSONNE_DETAIL*. 

```sql
/******************************************************************/
/* Base de donnees:      h2                                       */
/* Application:          demo                                     */
/* Date de creation:     13/05/2025 10:55:16                      */
/******************************************************************/

/******************************************************************/
/* Sequences                                                      */
/******************************************************************/
create sequence PERSONNE_DETAIL_SEQ start with 1;
create sequence LOISIR_SEQ start with 1;
create sequence ADRESSE_SEQ start with 1;
create sequence VOITURE_SEQ start with 1;

/******************************************************************/
/* TABLE : PERSONNE                                               */
/******************************************************************/
create table PERSONNE_DETAIL
(
  /* PK de la table PERSONNE */
  PERSONNE_DETAIL_ID NUMBER(19) not null,
  NUMSECU VARCHAR(100) not null,
  AGE NUMBER(10),
  GENRE VARCHAR(100) not null,
  DATENAISSANCE TIMESTAMP,
  NOM VARCHAR(100) not null,
  PRENOM VARCHAR(100) not null,
  XTOPSUP BOOLEAN not null DEFAULT 'false',
  XDMAJ TIMESTAMP not null,
  XUUID VARCHAR(36) not null,
  APOURMERE_ID NUMBER(19) not null,
  APOURPERE_ID NUMBER(19) not null,
  VOITURE_ID NUMBER(19),
  constraint PERSONNE_PK1_1 primary key (PERSONNE_ID)
);
create index PERSONNEDETAIL_IDX1_1 on PERSONNE(APOURMERE_ID);
create index PERSONNEDETAIL_IDX1_2 on PERSONNE(APOURPERE_ID);
create index PERSONNEDETAIL_IDX1_3 on PERSONNE(PERSONNE_ID);

comment on column PERSONNE.PERSONNE_ID is 'Clé primaire pour la table PERSONNE';
comment on column PERSONNE.NUMSECU is 'Le numéro de sécurité sociale pour la personne';
comment on column PERSONNE.AGE is 'L''âge de la personne';
comment on column PERSONNE.GENRE is 'Le genre de la personne';
comment on column PERSONNE.DATENAISSANCE is 'La date de naissance pour la personne';
comment on column PERSONNE.NOM is 'Le nom de la personne';
comment on column PERSONNE.PRENOM is 'Le prénom de la personne';
comment on column PERSONNE.APOURMERE_ID is 'La mère pour la personne';
comment on column PERSONNE.APOURPERE_ID is 'Le père pour la personne';
comment on column PERSONNE.VOITURE_ID is 'La personne peut avoir une voiture principale';

/******************************************************************/
/* TABLE : LOISIR                                                 */
/******************************************************************/
create table LOISIR
(
  /* PK de la table LOISIR */
  LOISIR_ID NUMBER(19) not null,
  TYPE VARCHAR(100) not null,
  XTOPSUP BOOLEAN not null DEFAULT 'false',
  XDMAJ TIMESTAMP not null,
  XUUID VARCHAR(36) not null,
  constraint LOISIR_PK1_1 primary key (LOISIR_ID)
);

comment on table LOISIR is 'Les loisirs pratiqués par des personnes';
comment on column LOISIR.LOISIR_ID is 'Clé primaire pour la table LOISIR';
comment on column LOISIR.TYPE is 'Le type pour le loisir';

/******************************************************************/
/* TABLE : ADRESSE                                                */
/******************************************************************/
create table ADRESSE
(
  /* PK de la table ADRESSE */
  ADRESSE_ID NUMBER(19) not null,
  RUE VARCHAR(100) not null,
  CODEPOSTAL VARCHAR(100) not null,
  VILLE VARCHAR(100) not null,
  XTOPSUP BOOLEAN not null DEFAULT 'false',
  XDMAJ TIMESTAMP not null,
  XUUID VARCHAR(36) not null,
  PERSONNE_ID NUMBER(19) not null,
  constraint ADRESSE_PK1_1 primary key (ADRESSE_ID)
);
create index ADRESSE_IDX1_1 on ADRESSE(PERSONNE_ID);

comment on table ADRESSE is 'La liste des adresses pour les personnes';
comment on column ADRESSE.ADRESSE_ID is 'Clé primaire pour la table ADRESSE';
comment on column ADRESSE.RUE is 'La rue pour l''adresse';
comment on column ADRESSE.CODEPOSTAL is 'Le code postal pour l''adresse';
comment on column ADRESSE.VILLE is 'La ville pour l''adresse';
comment on column ADRESSE.PERSONNE_ID is 'Une personne peut avoir de une à plusieurs adresses';

/******************************************************************/
/* TABLE : VOITURE                                                */
/******************************************************************/
create table VOITURE
(
  /* PK de la table VOITURE */
  VOITURE_ID NUMBER(19) not null,
  MARQUE VARCHAR(100) not null,
  PUISSANCEFISCALE NUMBER(10),
  XTOPSUP BOOLEAN not null DEFAULT 'false',
  XDMAJ TIMESTAMP not null,
  XUUID VARCHAR(36) not null,
  constraint VOITURE_PK1_1 primary key (VOITURE_ID)
);

comment on table VOITURE is 'La liste des voitures principales pour les personnes';
comment on column VOITURE.VOITURE_ID is 'Clé primaire pour la table VOITURE';
comment on column VOITURE.MARQUE is 'La marque pour la voiture';
comment on column VOITURE.PUISSANCEFISCALE is 'La puissance fiscale pour la voiture';

/******************************************************************/
/* TABLE DE LIAISON : PERSONNEDETAIL_APOURFRERE                   */
/******************************************************************/
create table PERSONNEDETAIL_APOURFRERE
(
  PERSONNE_DETAIL_ID NUMBER(19) not null,
  PERSONNE_DETAIL_RECURSIVE_ID NUMBER(19) not null,
  constraint PERSONNEDETAILAPOURFRERE_PK2_1 primary key (PERSONNE_ID, PERSONNE_1_ID)
);

comment on table PERSONNEDETAIL_APOURFRERE is 'La liste des frères pour la personne';

/******************************************************************/
/* TABLE DE LIAISON : PERSONNEDETAIL_APOURLOISIR                  */
/******************************************************************/
create table PERSONNEDETAIL_APOURLOISIR
(
  PERSONNE_ID NUMBER(19) not null,
  LOISIR_ID NUMBER(19) not null,
  constraint PERSONNEDETAILAPOURLOISIR_PK2_1 primary key (PERSONNE_ID, LOISIR_ID)
);

comment on table PERSONNEDETAILA_POURLOISIR is 'Une personne peut partiquer de 0 à plusieurs loisirs';

/******************************************************************/
/* TABLE DE LIAISON : PERSONNEDETAIL_APOURSOEUR                    */
/******************************************************************/
create table PERSONNEDETAILAPOURSOEUR
(
  PERSONNE_ID NUMBER(19) not null,
  PERSONNE_DETAIL_RECURSIVE_ID NUMBER(19) not null,
  constraint PERSONNEDETAILAPOURSOEUR_PK2_1 primary key (PERSONNE_ID, PERSONNE_1_ID)
);

comment on table PERSONNEDETAIL_APOURSOEUR is 'La liste des soeurs pour la personne';

/******************************************************************/
/* Contraintes                                                    */
/******************************************************************/
alter table PERSONNE add constraint PERSONNE_FK1_1 foreign key (APOURMERE_ID) references PERSONNE (PERSONNE_ID);
alter table PERSONNE add constraint PERSONNE_FK1_2 foreign key (APOURPERE_ID) references PERSONNE (PERSONNE_ID);
alter table PERSONNE add constraint PERSONNE_FK1_3 foreign key (PERSONNE_ID) references PERSONNE (PERSONNE_ID);
alter table ADRESSE add constraint ADRESSE_FK1_1 foreign key (PERSONNE_ID) references PERSONNE (PERSONNE_ID);
alter table PERSONNEDETAIL_APOURFRERE add constraint PERSONNEDETAILAPOURFRERE_FK1_1 foreign key (PERSONNE_ID) references PERSONNE (PERSONNE_ID);
alter table PERSONNEDETAIL_APOURFRERE add constraint PERSONNEDETAILAPOURFRERE_FK1_2 foreign key (PERSONNE_ID) references PERSONNE (PERSONNE_ID);
alter table PERSONNEDETAIL_APOURLOISIR add constraint PERSONNEDETAILAPOURLOISIR_FK1_1 foreign key (PERSONNE_ID) references PERSONNE (PERSONNE_ID);
alter table PERSONNEDETAIL_APOURLOISIR add constraint PERSONNEDETAILAPOURLOISIR_FK1_2 foreign key (LOISIR_ID) references LOISIR (LOISIR_ID);
alter table PERSONNEDETAIL_APOURSOEUR add constraint PERSONNEDETAILAPOURSOEUR_FK1_1 foreign key (PERSONNE_ID) references PERSONNE (PERSONNE_ID);
alter table PERSONNEDETAIL_APOURSOEUR add constraint PERSONNEDETAILAPOURSOEUR_FK1_2 foreign key (PERSONNE_ID) references PERSONNE (PERSONNE_ID);

```

Au niveau de la couche domaine avec les objets métier on retrouve le DTO, comme plusieurs champs ont été marqués comme obligatoires, la méthode de validation est la suivante : 
```java
public PersonneDetailDtoImpl validate() throws DemoValidationException {

	List<String> errors = new ArrayList<>();
	ValidatorUtils.checkMandatory("numSecu", numSecu, errors);
	ValidatorUtils.checkMandatory("genre", genre, errors);
	ValidatorUtils.checkMandatory("nom", nom, errors);
	ValidatorUtils.checkMandatory("prenom", prenom, errors);

	if (!errors.isEmpty()) {
		throw new DemoValidationException(this, errors.toArray(new String[errors.size()]));
	}
	return this;
}
```

Enfin les méthodes "***equals(), hashcode() et toString()***" ont été redéfinies, ici par exemple le code de la méthode "***equals()***" : 
```java
@Override
public boolean equals(Object obj) {
	if (this == obj) {
		return true;
	}
	if (!(obj instanceof PersonneDetailDtoImpl)) {
		return false;
	}
	PersonneDetailDtoImpl personneDetail = (PersonneDetailDtoImpl) obj;
	return Objects.equals(this.personneDetail_id, personneDetail_id)
		&& Objects.equals(this.numSecu, personneDetail.numSecu) 
		&& Objects.equals(this.age, personneDetail.age)
		&& Objects.equals(this.genre, personneDetail.genre)
		&& Objects.equals(this.dateNaissance, personneDetail.dateNaissance)
		&& Objects.equals(this.nom, personneDetail.nom) 
		&& Objects.equals(this.prenom, personneDetail.prenom)
		&& Objects.equals(this.xtopsup, personneDetail.xtopsup)
		&& Objects.equals(this.xdmaj, personneDetail.xdmaj) 
		&& Objects.equals(this.xuuid, personneDetail.xuuid);
}
```

#### Renvoie d'entités partielles

Pour une entité, il est souvent souhaitable de ne pas vouloir renvoyer la totalité des informations au niveau du client. 

Les solutions les plus simples consistent : 

- A positionner une annotation JSON de type "***@JsonIgnore***" au niveau de l'objet sérialisé :  cette solution est rapidement limitée car elle s'applique à l'ensemble des services qui vont utiliser cette entité.  Or selon  le service, il peut en exister qui demandent à renvoyer la totalité des informations, d'autres qui ne vont renvoyer qu'une partie, etc...

- A créer autant d'entités que désirées, avec plus ou moins d'informations selon les services. Ce solution n'est pas vraiment envisageable car chaque entité est mappée sur une table de la base de données, il y aurait donc plusieurs tables pour le stockage de l'information, ce qui semble incohérent au niveau de la persistance. 

  La problématique principale est qu'au niveau de la modélisation, si un objet métier (DTO) est reliée à une entité, il n'est pas possible de supprimer des attributs au niveau de l'objet métier (il est seulement possible d'en rajouter). 

- A utiliser le lazy loading sur le chargement des références afin de renvoyer seulement une partie de la grappe d'objet. Cette solution est viable, mais son seul inconvénient est que cela n'évite pas l'affichage d'objets nulls au niveau de l'objet sérialisé (XTO). Le client est ainsi averti que  potentiellement, cette information est disponible, ce que ne désire pas forçément les développeurs. Par ailleur si la donnée que l'on ne souhaite pas renvoyer ne se situe pas au niveau d'une relation mais directement au niveau de l'entité, cette solution ne permet pas de résoudre la problématique.

👍 Le plus simple et le plus efficace consiste à utiliser l'annotation "***@JsonView***" en collaboration avec la définition de "vues" qui sont essentiellement des groupes de propriétés que l'on souhaite sérialiser pour des cas d'utilisation spécifiques. 

Ici, la modélisation n'apporte aucune valeur ajoutée et c'est au développeur d'écrire le code nécessaire pour la définition et la prise en compte de ses vues. Les différentes étapes sont les suivantes : 

1 - Renseigner la classe ***[nom de l'application]JsonViews*** située au niveau du package racine pour la couche application ***[package racine].app*** avec la définition des différentes vues souhaitées, par exemple : 

```java
public class DemoJsonViews {
  // Vue publique
  public static class Publique {}   
  // Vue pour les audits
  public static class Audit {} 
  // Vue de synthèse, par exemple pour une liste ou un aperçu rapide. Hérite de la vue d'audit
  public static class Sommaire extends Audit {} 
}
```

2 - Au niveau de l'objet XTO de sérialisation utiliser les balises de type "*user code*" afin de positionner sur chaque attribut l'annotation désirée avec le nom de la vue, par exemple : 
  
```java
// Start of user code aee37c30f5d091a495526f636a3527bb
@JsonProperty("nom")
JsonView(DemoJsonViews.Audit.class)
// End of user code
@Schema(description = "DESCRIPTION A IMPLEMENTER")
private String nom;
  	
// Start of user code 209f4226d4ca0e91af3607674c06a9bc
@JsonProperty("prenom")
@JsonView(DemoJsonViews.Publique.class)
// End of user code
@Schema(description = "DESCRIPTION A IMPLEMENTER")
private String prenom;
```

3 - Au niveau du service REST, utiliser les balises de type "*user code*" pour spécifier les différentes vues gérées par le service.

```java
// Start of user code 2374b233496f92fc018299b4aa11a061
@JsonView(DemoJsonViews.Audit.class)
// End of user code
@GetMapping(value = "/{id}", produces = "application/json;charset=utf8")
public ResponseEntity<PersonneXtoImpl> rechercheParId(
    @PathVariable(name = "id", required = true) Long identifiant) {
    etc...
}
```

#### Domaine et persistances.

Ce paragraphe sera complété prochainement.

#### Mise en place d'un service paginé

Les étapes pour mettre en place un service paginé, sont les suivantes : 

- Définir un paramètre pour le numéro de la page demandée.
- Définir un paramètre pour le nombre d'enregistrements à renvoyer par page.
- Cocher la case "Paged" au niveau des propriétés pour l'opération

L'opération est alors marquée comme "paginée" et une petit icône apparait en bas à droite de cette dernière. 

<img src="images/pcm-model-adv-pagination-9.png" alt="Pagination">

Au niveau de l'onlet "***Exposition***" pour le paramètre qui véhicule le numéro de page demandé, il est nécessaire de lui définir son mode de passage :
<div align="center">
  <img src="images/pcm-model-adv-pagination-10.png" alt="Pagination">
</div>

Faire de même pour le paramètre qui véhicule le nombre d'enregistrements demandés par page : 
<div align="center">
  <img src="images/pcm-model-adv-pagination-11.png" alt="Pagination">
</div>

Enfin, attribuer les deux paramètres à la notion de pagination en saisissant la rubrique "***Pagination***" au niveau de l'onglet "***Operation***" : 
<div align="center">
  <img src="images/pcm-model-adv-pagination-12.png" alt="Pagination">
</div>

❗ Selon la "norme" en vigueur, il est conseillé de nommer les paramètres "***page***" et "***size***". Il est possible avec la modélisation d'appeler différemment les paramètres (en interne) et de laisser "***page***" et "***size***" uniquement au niveau du paramètre de passage, par exemple : 

<div align="center">
  <img src="images/pcm-model-adv-pagination-14.png" alt="Pagination">
</div>

Une fois la demande de génération de la couche de service effectuée, le code est alors le suivant pour le service REST : 

```java
public ResponseEntity<List<PersonneXtoImpl>> retourneTous(
	@RequestParam(name = "page", required = true) Integer page,
	@RequestParam(name = "size", required = true) Integer size) {

	ResponseEntity.BodyBuilder responseBuilder = ResponseEntity.status(200);

	// Start of user code 1f82841b68b9a27af5cfcf572412847c
	final String sortBy = "";
	// End of user code

	return responseBuilder.body(this.gestionPersonnes.retourneTous(page, size, sortBy).stream()
				.map(o -> PersonneMapper.toXto(o)).collect(Collectors.toList()));
}
```
On peut remarquer la présence d'un paramètre "***sortBy***" qui est automatiquement ajouté et transféré au niveau de couches inférieures. Ce paramètre est initialisé entre balises de type "*user code*" ce qui permet au développeur de définir ses critères de tri pour la réponse (le nom de la colonne).

**Le code du service métier au niveau du domaine** : 

```java
@Override
public List<PersonneDtoImpl> retourneTous(final Integer page, final Integer size, String sortBy) {

	// Appel des exigences en provenance de la modélisation
	// Start of user code b3cd801bacaa8215ea8b99cd493f3c64
	// End of user code

	List<PersonneDtoImpl> personnes = this.gestionPersonnesProvider.retourneTous(page, size, sortBy);

	// Start of user code fc7467f7f1fb6f5cccd57590429003e4
	// End of user code
	return personnes;
}
```
Et enfin, le code au niveau de l'implementation de la couche de persistance : 

```java
@Override
public List<PersonneDtoImpl> retourneTous(final Integer page, final Integer size, String sortBy) {

	// Start of user code 1f82841b68b9a27af5cfcf572412847c
	// End of user code

	Page<PersonneEntityImpl> pageEntity = retourneTous_invoke(PageRequest.of(page, size, Sort.by(sortBy)));
	return pageEntity.getContent().stream().map(o -> PersonneMapper.toDto(o)).collect(Collectors.toList());
}
```
#### Mise en place du "circuit-breaker"

Un "circuit-breaker" est un mécanisme qui empêche un système de continuer à appeler un service en échec, afin de limiter la propagation des erreurs et de laisser le service défaillant se rétablir.

Dans le contexte des services REST il s'agit d'un mécanisme de protection qui interrompt temporairement les appels vers un service distant lorsqu'un certain seuil d'échecs est atteint, afin d'éviter de surcharger un service instable, de préserver les ressources du client, et améliorer la résilience globale de l'architecture. 

Les objectifs sont donc de : 

- Limiter l'impact des pannes de services tiers ou en cascade.
- Réduire les temps de réponse côté client en évitant des appels voués à l'échec.
- Permettre la reprise progressive d'un service REST une fois rétabli.

Avec **Pacman** la modélisation d'un tel service s'effectue par l'ajout de services de type "***Required***", à la différence des services de type "***Provided***" utilisés jusqu'à maintenant. La modélisation n'impacte ni la couche domaine, ni la couche application au niveau de l'infrastructure, seul un "*adapter*" est ajouté avec pour nom ***[nom du service]ExternalProvider*** (au lieu de ***[nom du service]JpaProvider***)

<img src="images/pcm-model-adv-circuit-15.png" alt="Entity manager">

Le code généré au niveau de l'implémentation du service d'infrastructure est le suivant : 

```java
@AdapterService
public class GestionAppelsExternesExternalProviderImpl implements GestionAppelsExternesProvider {

  @Override
  @CircuitBreaker(name = "estUtilisateurFaceBookCircuitBreaker", fallbackMethod = "estUtilisateurFaceBookFallback")
  public Boolean estUtilisateurFaceBook(final String uuid) {

     // Start of user code ee90aef40f6fecc8cc4976ab9a5abe88
     throw new DemoNotImplementedException("La méthode 'estUtilisateurFaceBook' n'a pas été implémentée");
     // End of user code
  }

  /**
   * Méthode de repli pour {@link #estUtilisateurFaceBook} en cas d'échec ou
   * d'indisponibilité du service externe. Il est à noter que cette méthode doit
   * avoir exactement les mêmes paramètres (dans le même ordre) que la méthode
   * principale, seule une exception de type 'Throwable' est ajoutée en fin de
   * signature.
   */
   public Boolean estUtilisateurFaceBookFallback(final String uuid) {

    // Start of user code a5dbdd4d474e95235c3ac793abc576e5
    // Logique de repli (par exemple, retourner une réponse par défaut)
    
    throw new DemoNotImplementedException(
	  "La méthode 'estUtilisateurFaceBook' de fallback n'a pas été implémentée");
    
    // End of user code
  }
}
```
Le paramètrage du nombre de tentatives d'appel, du délai entre chaque appel, etc.. est disponible au niveau du fichier de configuration de l'application : "***application.properties***".

#### Mise en place des traitements asynchrones

Le modèle de services asynchrones (batchs) permet de définir une séquence d'opérations de type :

```text
READ
PROCESS
WRITE
```     
Chaque opération consomme les données produites par l'opération précédente et transmet son résultat à l'opération suivante. Deux stratégies d'implémentation Spring Batch ont été étudiées : 

- Un "*step*" technique Spring Batch par opération : cette approche présente l'avantage de refléter fidèlement le modèle fonctionnel. Chaque opération métier devient un "*step*" Spring Batch. Cependant, les opérations du modèle manipulent actuellement des collections complètes de données. Avec Spring Batch, le passage de ces données d'un "*step*" à l'autre nécessite alors l'utilisation de mécanismes supplémentaires tels que l'ExecutionContext Spring Batch, des fichiers intermédiaires ou des structures de persistance temporaires. Cette solution augmente la complexité du code généré et introduit des traitements supplémentaires de sérialisation, de désérialisation et de stockage intermédiaire.

- Un "*step*" technique Spring Batch unique : dans cette approche, le "*step*" Spring Batch joue un rôle purement technique d'orchestration. Les opérations métier restent clairement identifiées dans le modèle mais sont exécutées séquentiellement à l'intérieur du même "*step*". Les données sont alors conservées en mémoire et transmises directement entre les opérations sous forme de simples objets Java.

Pour le modèle actuel, basé sur la manipulation de collections complètes, cette dernière solution constitue l'approche la plus performante : 

- Les données restent en mémoire pendant toute l'exécution du batch.
- Aucune sérialisation intermédiaire n'est nécessaire.
- Aucune écriture ou lecture supplémentaire n'est effectuée dans les tables de métadonnées Spring Batch.
- Le coût de traitement est limité aux opérations métier elles-mêmes.

L'architecture actuelle constitue donc un compromis volontaire entre simplicité, performances et facilité de maintenance.

Par ailleurs, Spring Batch permet de mettre en oeuvre un traitement sous différentes formes. La plus connue repose sur les concepts de "*ItemReader*", "*ItemProcessor*" et "*ItemWriter*", adaptés aux traitements volumineux réalisés par lots successifs (chunk processing). Comme cité précédemment, dans le cadre du générateur, les services asynchrones sont actuellement modélisés comme une succession d'opérations manipulant des objets métiers ou des collections complètes de données. Cette représentation se prête naturellement à une exécution séquentielle classique sans nécessiter les mécanismes avancés de traitement par chunk proposés par Spring Batch.

Pour cette raison, le générateur s'appuie dans un premier temps sur la notion de "*tasklet*". Le "*tasklet*" constitue le point d'entrée du traitement métier à l'intérieur d'un "*step*" Spring Batch. Son rôle est d'orchestrer l'exécution des opérations définies dans le modèle en déléguant leur implémentation au "*provider*" généré suite à la modélisation.

Le "*tasklet*" possède plusieurs avantages :

- Séparation claire entre la "plomberie" Spring Batch et le code métier.
- Limitation du nombre de classes générées.
- Simplicité d'implémentation.
- Conservation de bonnes performances grâce à un traitement intégralement réalisé en mémoire.
- Possibilité d'évolution future vers une implémentation Spring Batch plus avancée sans remise en cause du modèle métier.

Le développeur n'intervient normalement jamais dans le "*tasklet*" généré. L'ensemble du comportement fonctionnel reste alors uniquement concentré dans les opérations du "*provider*".

❗ Cette approche présente toutefois une limite importante : elle repose sur le chargement et la manipulation en mémoire de collections complètes de données. Elle est donc particulièrement adaptée aux traitements de volume faible à moyen, mais peut devenir inadaptée lorsque les volumes traités sont très importants. Il est actuellement recommandé de développer le batch manuellement en dehors du mécanisme de génération proposé par **Pacman**. Le développeur pourra alors tirer pleinement parti des fonctionnalités avancées de Spring Batch, notamment les mécanismes de *chunk processing* basés sur les composants "*ItemReader*", "*ItemProcessor*" et "*ItemWriter*", spécialement conçus pour le traitement de grands volumes de données.

❗ Ce choix constitue une décision assumée de la première version du générateur, qui privilégie la simplicité de modélisation, la lisibilité du code généré et les performances pour les cas d'usage les plus courants. L'évolution du générateur vers d'autres stratégies d'implémentation adaptées aux traitements volumineux pourra être étudiée dans les versions futures de **Pacman** si ce besoin devient récurrent.

Pour modéliser un service asynchrone, il est possible de s'appuyer sur l'ensemble des DTO déjà définis dans l'application, eux-mêmes associés aux entités utilisées pour les accès à la persistance. Il est également possible de créer de nouveaux objets non persistants, dédiés exclusivement aux traitements asynchrones.

Dans le cadre de cette documentation, et afin de conserver un exemple simple, nous réutiliserons la notion de personne. Nous créerons pour cela un nouveau DTO, par exemple "*PersonneBatch*", destiné à transporter des informations spécifiques au traitement asynchrone. Ces données pourront être issues des objets existants, enrichies, transformées ou produites par les différentes étapes du batch.

<div align="center">
  <img src="images/pcm-model-adv-batch-1.png" alt="Service asynchrone" >
</div>

Par ailleurs, il est nécessaire d'utiliser un service de type "*required*" et de sélectionner   
le type "*asynchronous*" pour la rubrique "*Synchronization*" du service.

<div align="center">
  <img src="images/pcm-model-adv-batch-2.png" alt="Service asynchrone" >
</div>

Enfin, le développeur doit modéliser une ou plusieurs opérations, chacune définissant éventuellement des données d'entrée et de sortie. Il est recommandé que chaque opération respecte le principe de responsabilité unique et réalise une seule fonction : lecture de données, écriture de données ou traitement métier.

Afin de permettre leur identification et leur prise en charge par le générateur, les opérations doivent obligatoirement être annotées avec l'une des métadonnées suivantes :

- "***BATCH_READ***" : opération de lecture des données.
- "***BATCH_WRITE***" : opération d'écriture des données.
- "***BATCH_PROCESS***" : opération de transformation ou de traitement des données.

Ces métadonnées permettent de caractériser le rôle de chaque opération au sein du traitement asynchrone. Ainsi, dans le cadre de cet exemple, les différentes opérations sont annotées de la manière suivante : 

- "***lectureBase***" : BATCH_READ
- "***ecritureBase***" : BATCH_WRITE
- "***traitementDonnees***" : BATCH_PROCESS
- "***ecritureFichier***" : BATCH_PROCESS

<div align="center">
  <img src="images/pcm-model-adv-batch-3.png" alt="Service asynchrone" >
</div>

Lors de la génération de la couche SOA, plusieurs classes supplémentaires sont produites dans le package regroupant les contrôleurs REST. Bien qu'elles ne soient pas exposées sous forme de services REST, ces classes sont considérées comme des composants de pilotage du batch et sont donc générées au même niveau que les contrôleurs de l'application.

Pour chaque traitement asynchrone, les classes suivantes sont générées :

- "***[NomDuService]BatchScheduler***" : composant chargé de planifier et de déclencher l'exécution du batch selon une expression CRON.
- "***[NomDuService]BatchJobConfig***" : classe de configuration Spring Batch déclarant le job et les steps associés.
- "***[NomDuService]BatchTasklet***" : composant technique Spring Batch contenant l'orchestration des différentes opérations du traitement.

Ces classes constituent l'infrastructure nécessaire à l'exécution du batch et sont donc générées automatiquement à partir de la modélisation du service asynchrone.

La méthode principale du *scheduler* est présentée ci-dessous. Elle est responsable du déclenchement automatique du batch en fonction de l'expression CRON configurée.

Il appartient au développeur de définir une valeur par défaut pertinente dans l'annotation lorsque la propriété correspondante n'est pas présente dans le fichier "*application.properties*". Par ailleurs, la propriété associée au traitement asynchrone n'est pas ajoutée automatiquement au fichier de configuration lors de la génération.

Pour chaque traitement asynchrone, le développeur doit donc déclarer manuellement la propriété correspondante dans le fichier "*application.properties*" s'il souhaite personnaliser la fréquence d'exécution du batch.


```java
// Start of user code 3f59e170d8e872a8f029b078ec4a85fc
@Scheduled(cron = "${batch.personnes.cron:0 0 * * * *}")
// End of user code
public void execute() throws Exception {
   
   // Start of user code 499f31e79c00c9e8f61bdaadc5e82f45
   
   LOGGER.info("Démarrage du batch '{}'", "personnesJob");
   
   final JobExecution execution = this.jobLauncher.run(this.personnesJob,
     new JobParametersBuilder().addLong("timestamp", System.currentTimeMillis())
     .toJobParameters());
     
   LOGGER.info("Batch '{}' lancé avec l'identifiant d'exécution {}", 
     "personnesJob", execution.getId());
    
   // End of user code
}
```

Ce planificateur est chargé de lancer la classe de configuration ("*[NomDuService]BatchJobConfig"*), qui définit la structure du traitement Spring Batch. Cette classe déclare notamment le *Job* associé au traitement asynchrone ainsi que les différents *Steps* qui le composent. Comme vu précédemment, un unique *Step* est configuré et associé au *Tasklet* généré ("*[NomDuService]BatchTasklet*"), lequel contient l'orchestration des différentes opérations métier constituant le batch.

```java
@Bean
public Step personneStep(final JobRepository jobRepository, 
    final PlatformTransactionManager transactionManager, final PersonnesBatchTasklet personnesTasklet) {

    // Start of user code 2764ca9d34e90313978d044f27ae433b

    return new StepBuilder(STEP_NAME, jobRepository)
      .tasklet(personnesTasklet, transactionManager)
      .build();

    // End of user code
}
```

La méthode "*execute*" du *Tasklet* constitue le point d'entrée du traitement métier du batch. Elle contient les appels aux différentes opérations modélisées et générées dans le provider associé.

Par défaut, les opérations sont générées dans l'ordre de leur modélisation. Toutefois, le générateur ne dispose pas d'informations suffisantes pour déduire avec certitude les dépendances fonctionnelles entre les différentes opérations. L'ordre généré doit donc être considéré comme une proposition initiale. Il appartient au développeur de vérifier cet enchaînement et de le modifier si nécessaire afin de respecter la logique métier attendue.

Pour la même raison, les paramètres d'entrée des opérations sont initialisés à "*null*" lors de la génération. Le générateur ne peut pas déterminer automatiquement quelles données produites par une opération doivent être transmises à une autre. Le développeur doit donc compléter manuellement les appels générés et établir les correspondances appropriées entre les entrées et les sorties des différentes opérations.

Lorsque le résultat d'une opération est stocké dans une variable intermédiaire, le nom de cette variable est construit à partir du nom de l'opération suivi du suffixe "*Output*" et d'un compteur ("*traitementDonneesOutput2*", par exemple). Cette convention garantit l'unicité des noms générés, même lorsque plusieurs opérations possèdent des paramètres aux noms identiques ou très proches dans le modèle. Si la réutilisation d'un même nom peut avoir du sens au niveau de la modélisation pour représenter le cheminement des données, elle pourrait en revanche conduire à des collisions lors de la génération du code Java.

```java
@Override
public RepeatStatus execute(final StepContribution contribution, final ChunkContext chunkContext) throws Exception {

    // List<PersonneBatchDtoImpl> personnesOutput1 = this.provider.lectureBase();
    // List<PersonneBatchDtoImpl> personnesBatchOutput2 = this.provider.traitementDonnees(null);//
    // this.provider.ecritureBase(null);
    // this.provider.ecritureFichier(null);

    // Start of user code 368e7c12570bdf119396e1d41d68e7ab

    LOGGER.info("Début du traitement du batch personnes");

    List<PersonneBatchDtoImpl> personnesOutput1 = this.provider.lectureBase();
    List<PersonneBatchDtoImpl> personnesBatchOutput2 = this.provider.traitementDonnees(personnesOutput1);
    this.provider.ecritureBase(personnesBatchOutput2);
    this.provider.ecritureFichier(personnesBatchOutput2);

    LOGGER.info("Fin du traitement du batch personnes");

    // End of user code

    return RepeatStatus.FINISHED;
}
```

Les lignes de code commentées présentes au début de la méthode correspondent exactement au code généré initialement par l'outil. Elles constituent une copie de référence de la génération automatique et permettent au développeur de retrouver facilement la structure d'origine du traitement.

Cette copie peut s'avérer particulièrement utile en cas de suppression accidentelle ou de modification importante du contenu situé dans les zones protégées et délimitées par les balises de type "*user code*". Le développeur dispose ainsi d'un rappel immédiat des appels générés et peut reconstruire plus facilement le traitement sans avoir à relancer une génération ou à consulter le modèle.

Ces lignes commentées n'ont aucun impact sur l'exécution du batch et sont conservées uniquement à titre informatif et documentaire.

Enfin une classe de type "*BactchProvider*" est créée au niveau des packages d'infrastructure, comme n'importe quel service REST "*Jpa*", la seule différence étant que les opération annotées "*BATCH_PROCESS*" ne disposent pas de méthode d'invocation comme pour l'ensemble des autres méthodes d'accès à la couche de persistance. Pour le détail de cette classe, se reporter simplement à la génération d'un service REST. C'est ici que le développeur va coder l'ensemble des opérations de traitement pour le service asynchrone.

Un exemple partiel de la génération (expurgé des commentaires) : 

```java
public List<PersonneDtoImpl> personnes lectureBase() {
    lectureBase_invoke();
}

private List<PersonneDtoImpl> lectureBase_invoke() {
    throw new DemoNotImplementedException("La méthode 'lectureBase' n'a pas été implémentée");
}

public List<PersonneBatchDtoImpl> traitementDonnees(final List<PersonneDtoImpl> personnes) {
   throw new DemoNotImplementedException("La méthode 'traitementDonnees' n'a pas été implémentée");
}
```

Il est aussi possible, si le développeur le désire, de lancer le traitement asynchrone directement à partir d'un service REST. Il doit alors pour cela modéliser un service (comme n'importe quel autre service REST), la seule différence étant que le type du paramètre de retour soit un objet de type : "*BPExecution*". 

<div align="center">
  <img src="images/pcm-model-adv-batch-4.png" alt="Service asynchrone" >
</div>

Ici par contre, le développeur doit écrire toute la partie de code nécessaire pour router le "*JpaProvider*" du service REST  vers le traitement asynchrone précédemment modélisé, cela peut être fait à l'aide du code suivant (exemple de squelette) :

```java
private BatchExecution traitement_invoke() {

    // Start of user code 2ae845ea23edf84d13d2d3860a01ad53

    BatchExecution output = new BatchExecution();
    JobLauncher jobLauncher = DemoApplicationContext.getBean(JobLauncher.class);
    Job personneJob = (Job) DemoApplicationContext.getBean("personneJob");

    try {
      JobExecution execution = jobLauncher.run(personneJob, 
      new JobParametersBuilder().addLong("timestamp", System.currentTimeMillis())
         .toJobParameters());

      output.setEndTime(....);
      output.setExecutionId(execution.getId());
      output.setOperationName(....);
      ....
			
    } catch (JobExecutionAlreadyRunningException | JobRestartException | 
         JobInstanceAlreadyCompleteException | JobParametersInvalidException e) {
    
       output.setErrorCode(...);
	   output.setErrorMessage(...);
	   ....
    }
    return output;

    // End of user code
}
```

❗ Les providers suffixés par "*JpaProvider*" représentent les adaptateurs d'infrastructure locaux de l'application. Historiquement dans les générateurs, ces composants ont pour rôle principal d'assurer les opérations de persistance via JPA. Toutefois, leur responsabilité ne se limite pas strictement aux accès à la base de données. Cependant, selon les besoins de l'application, il a été décidé qu'un "*JpaProvider*" pouvait également exécuter d'autres traitements techniques associés à l'infrastructure locale, tels que le déclenchement d'un batch, l'émission d'événements techniques ou la coordination de plusieurs   composants de persistance.

Le suffixe "*JpaProvider*" doit donc être interprété comme l'adaptateur principal de persistance de l'application plutôt que comme la garantie que toutes les opérations implémentées utilisent exclusivement JPA. Ce choix permet de conserver une architecture homogène et stable, sans multiplier les types de providers pour des besoins ponctuels ou optionnels tels que l'exécution d'un batch.

❗ Lorsqu'un traitement asynchrone est déclenché, l'appelant récupère immédiatement un objet de type "*BatchExecution*" décrivant l'exécution créée. Cet objet ne contient pas le résultat métier du traitement mais les informations nécessaires à son suivi : identifiant unique d'exécution, statut courant, dates de début et de fin, éventuels messages d'erreur ainsi que les informations de progression lorsque celles-ci sont disponibles.

Le lancement du traitement et sa consultation sont volontairement découplés. Une fois l'exécution créée, le client peut interroger périodiquement un service dédié afin de connaître l'état courant du batch. Cette approche permet de suivre des traitements potentiellement longs sans immobiliser les ressources côté client ou côté serveur pendant toute la durée de l'exécution.

Dans sa forme la plus simple, le suivi permet de connaître le statut global du traitement (*CREATED, STARTED, COMPLETED, FAILED ou STOPPED*). Lorsque le mécanisme de suivi avancé est activé, des informations complémentaires peuvent également être exposées, telles que le pourcentage d'avancement du traitement ou le nom de l'opération actuellement exécutée. Ces informations sont mises à jour au fur et à mesure de l'exécution du batch et peuvent être consultées à tout moment à l'aide de l'identifiant d'exécution retourné lors du lancement.

❗ Pour activer ce mécanisme de suivi, il est alors nécessaire d'ajouter manuellement diverses portions de code. Ce code n'est pas généré par défaut par **Pacman** car le générateur ne présume pas que le développeur souhaite exposer un traitement asynchrone via un service REST ni qu'il souhaite en assurer le suivi à posteriori. 

Pour rappel, le *Tasklet* généré constitue le point d'exécution du traitement Spring Batch. Dans le cadre de l'ajout du mécanisme de suivi d'exécution, le *Tasklet* doit être enrichi afin de mettre à jour dynamiquement l'objet de type "*BatchExecution*" partagé via un registre applicatif. Cet objet est récupéré à partir de l'identifiant d'exécution Spring Batch et permet de suivre l'état du traitement en temps réel.

Avant l'exécution de chaque opération métier, le *Tasklet* met à jour les informations de progression, notamment le statut global du batch, l'opération en cours ainsi que le pourcentage d’avancement estimé. Ces informations sont calculées de manière simple à partir de la séquence des opérations modélisées.

En cas de succès, le traitement est alors marqué comme terminé avec un statut "*COMPLETED*" et un avancement à 100 %. En cas d'erreur, le statut doit alors être positionné à "*FAILED*" et le message d'erreur associé doit être renseigné. 

Si on reprend le code initial du *Tasklet* pour le service : 

```java
@Override
public RepeatStatus execute(final StepContribution contribution, 
   final ChunkContext chunkContext) throws Exception {

    ....
    // Start of user code 368e7c12570bdf119396e1d41d68e7ab
    
    LOGGER.info("Début du traitement du batch personnes");
    ....
    LOGGER.info("Fin du traitement du batch personnes");
    
    // End of user code
    
    return RepeatStatus.FINISHED;
}
```

Rajouter le code suivant en début d'exécution pour pouvoir converser avec la registry : 

```java

Long executionId = chunkContext.getStepContext()
    .getStepExecution()
    .getJobExecution()
    .getId();
    
DemoBatchExecutionRegistry registry = DemoApplicationContext
   .getBean(DemoBatchExecutionRegistry.class);

BatchExecution execution = registry.get(executionId);

if (execution != null) {
    execution.setStatus(ExecutionStatusEnum.STARTED);
    execution.setProgress(0);
    execution.setCurrentOperation("START");
}

```

❗ Le code est ici donné à titre purement indicatif, c'est au développeur de rajouter l'ensemble des informations nécessaires, le générateur n'ayant donné que le squelette initial sur lequel pouvoir ensuite se brancher. Il est possible par exemple d'imaginer une petite méthode utilitaire pour simplifier l'ensemble du code : 

```java
private void update(BatchExecution execution,
       String operation,
       int progress) {

    if (execution == null) {
        return;
    }

    execution.setCurrentOperation(operation);
    execution.setProgress(progress);
}
```

... et ensuite de restructurer le code de la manière suivante (par exemple) : 

```java
// 1. Lecture
update(execution, "lectureBase", 25);
List<PersonneDtoImpl> personnesOutput1 = this.provider.lectureBase();

// 2. Traitement
update(execution, "traitementDonnees", 50);
List<PersonneBatchDtoImpl> personnesBatchOutput2 = this.provider.traitementDonnees(personnesOutput1);

// 3. Ecriture base
update(execution, "ecritureBase", 75);
this.provider.ecritureBase(personnesBatchOutput2);

// 4. Ecriture fichier
update(execution, "ecritureFichier", 95);
this.provider.ecritureFichier(personnesBatchOutput2);

// FIN
if (execution != null) {
   execution.setProgress(100);
   execution.setCurrentOperation(null);
   execution.setStatus(ExecutionStatusEnum.COMPLETED);
}
```

En cas d'erreur, compléter le code avec par exemple : 

```java
if (execution != null) {
   execution.setStatus(ExecutionStatusEnum.FAILED);
   execution.setErrorMessage(e.getMessage());
   execution.setCurrentOperation(null);
}

throw e;
```

Enfin, pour interroger l'état d'avancement, il suffit au développeur de modéliser un second service REST avec  l'identifiant du service en entrée et toujours l'objet "*BatchExecution*" en sortie, et de coder simplement l'interrogation du registre au niveau de la méthode d'invocation : 

```java

DemoBatchExecutionRegistry registry = DemoApplicationContext.getBean(DemoBatchExecutionRegistry.class);
BatchExecution execution = registry.get(traitementIdentifiant);
return execution;

```

<div align="center">
  <img src="images/pcm-model-adv-batch-5.png" alt="Service asynchrone" >
</div>

#### Mise en place du stockage S3

Lors de la création du projet, plusieurs classes de haut niveau sont automatiquement générées au niveau du package "***[package racine].app.document.storage***" pour le projet "***[Nom de l'application]-server***". Il s'agit : 

- de la classe "***[Nom de l'application]S3Properties***" de récupération des paramètres dans le fichier "*application.properties*" pour le stockage S3. 
- de la classe "***[Nom de l'application]S3Factory***" qui est une fabrique pour la construction et la mise à disposition de l'api (client S3) permettant de communiquer avec le serveur de stockage.
- de la classe "***[Nom de l'application]S3InParams***" qui est un pattern "*builder*" pour l'envoi des différents paramètres au client S3 fourni par la fabrique.
- de la classe "***[Nom de l'application]S3Service***" qui est l'interface du client S3 fourni par la fabrique.
- de la classe "***[Nom de l'application]HttpAdapter***" qui permet d'effectuer la conversion de format entre les services internes S3 et le service REST. Cet adaptateur a été créé pour des raisons de simplification au niveau des générateurs de code mais les traitements effectués par cet adaptateur auraient pu être positionnés directement au niveau du service REST.

Au niveau du domaine une classe S3 a aussi été créée par défaut au niveau du package "***[package racine].domain***", il s'agit : 

- de la classe "***DocumentContent***" qui joue le rôle de DTO et permet de retrourner plus d'un paramètre lors de la récupération d'un document. En effet, toute requête GET à un serveur S3 retourne non seulement le fichier désiré mais aussi ses métadonnées qui sont, par la suite, à positionner au niveau des en-têtes dans la réponse.

❗ Il est à noter que dans le cas des services S3, le contrôleur REST peux pas retourner directement l'objet métier "***DocumentContent*** comme n'importe quel autre DTO, mais doit de préférence le transformer en ResponseEntity afin de produire une véritable réponse HTTP (ce qui complique la génération). En effet, un fichier doit être retourné sous forme de flux binaire (InputStreamResource) accompagné de headers HTTP (Content-Type, Content-Disposition, etc.). Retourner un objet sérialisé (JSON) contenant le fichier entraînerait une augmentation de la taille (encodage base64) ainsi qu'une perte des comportements HTTP (téléchargement, affichage navigateur), et l'absence de streaming (chargement complet en mémoire) ce qui serait particulièrement préjudiciable pour les gros fichiers.

❗ La manipulation de documents étant un sujet potentiellement sensible il est fortement conseillé de sécuriser les appels aux différents services S3. Cette sécurisation peut être effectuée de deux manières différentes qui sont de plus, cumulables : 

- En modifiant la fabrique S3 afin de mieux sécuriser spécifiquement l'accès au serveur S3 par le passage d'un jeton temporaire au lieu d'utiliser des crédentials de type login/password. Il est alors possible de retirer les informations à partir d'un serveur sso, etc....

- En positionnant une sécurité sur le(s) service(s) (ou l'ensemble des opération) comme n'importe quel autre service que l'on désire sécuriser.

Par défaut le code d'obtention du client S3 au niveau de la fabrique est le suivant : 

```java
public class S3ClientFactory implements DemoS3Service {

   private volatile MinioClient currentClient;

   private synchronized MinioClient getClient() {
      // Start of user code 736b91750e516139acc13c5eb6564f92
      
      // CredentialsWrapper creds = getCredentials();
      
      if (this.currentClient == null) {
         this.currentClient = MinioClient.builder().endpoint(props.getUrl())
            .credentials(props.getAccessKey(), props.getSecretKey()).build();
      }
      return this.currentClient;
         
      // return MinioClient.builder()
      // .endpoint(props.getUrl())
      // .credentials(creds.accessKey,
      // creds.secretKey).build();
      
      // End of user code
   }
   ...
}
```

Ce code permet pour le développement de récupérer simplement les credentials (couple login/password) et d'assurer la sécurité de l'accès au serveur S3 par simple transmission de ces données. Au passage en production, il est toutefois conseillé d'augmenter le niveau de sécurité en passant par la transmission d'un jeton temporaire. Pour ce faire commenter le code actuel et au contraire décommenter les lignes commentées par défaut.

Cette solution repose donc sur une fabrique (pattern factory) de client S3 plutôt que sur un bean singleton classique afin de gérer correctement des identifiants potentiellement temporaires. En effet, le client MinIO (implémentation par défaut) ne supporte pas le rafraîchissement automatique des credentials, et un bean Spring étant instancié une seule fois au démarrage, il deviendrait invalide dès l'expiration des clés. Pour éviter cela, les identifiants sont récupérés dynamiquement via un mécanisme de cache avec expiration, puis un nouveau client est construit à chaque utilisation. Cette approche permet d'assurer que chaque appel utilise des credentials valides, tout en restant compatible avec des systèmes de sécurité modernes (STS, OIDC). 

Le choix d'implémenter une factory et un rafraîchissement lazy garantit ainsi une sécurité renforcée, une meilleure robustesse en production et une indépendance vis-à-vis du cycle de vie des beans Spring.

Pour rappel le nom du projet d'exemple dans le cadre de ce document est simplement "*Demo*". Le code de la fabrique est donné ici à titre informatif (pour des raisons de lisibilité, le code est expurgé de l'ensemble des balises "*user code*" et des commentaires, par ailleurs afin d'évite un listing trop long, ce code est découpé en deux parties ): 

```java
@Configuration
@SuppressWarnings("unused")
public class DemoS3Factory {

    private final DemoS3Properties props;
    private volatile CredentialsWrapper currentCredentials;

    @Autowired
    public DemoS3Factory(DemoS3Properties props) {
        this.props = props;
    }

    @Bean
    @Primary
    public S3ClientFactory s3Client() {
        return new S3ClientFactory();
    }

    class S3ClientFactory implements DemoS3Service {
    
        private volatile MinioClient currentClient;
         
        public MinioClient getClient() {
            // CredentialsWrapper creds = getCredentials();
            ......
            // return MinioClient.builder()
            // .endpoint(props.getUrl())
            // .credentials(creds.accessKey,
            // creds.secretKey).build();
        }
        ......
    }

    private CredentialsWrapper refreshCredentials() {
        // Remplacer par appel réel (Keycloak / STS / MinIO)
        String accessKey = this.props.getAccessKey();
        String secretKey = this.props.getSecretKey();
        Instant expiration = Instant.now().plusSeconds(3600);

        return new CredentialsWrapper(accessKey, secretKey, expiration);
    }
	
    private synchronized CredentialsWrapper getCredentials() {
        if (this.currentCredentials == null || this.currentCredentials.isExpired()) {
            this.currentCredentials = refreshCredentials();
        }
        return this.currentCredentials;
    }
	
    private static class CredentialsWrapper {
        String accessKey;
        String secretKey;
        Instant expiration;

        CredentialsWrapper(String accessKey, String secretKey, Instant expiration) {
	        this.accessKey = accessKey;
	        this.secretKey = secretKey;
            this.expiration = expiration;
        }

        boolean isExpired() {
            return Instant.now().isAfter(expiration.minusSeconds(60));
        }
    }

    @Bean
    @ConditionalOnProperty(name = "s3.init.enabled", havingValue = "true", matchIfMissing = false)
    public CommandLineRunner initBucket(S3ClientFactory factory) {
        return args -> {
            MinioClient client = factory.getClient();
            boolean exists = client.bucketExists(BucketExistsArgs.builder()
                .bucket(this.props.getBucket()).build());
            if (!exists) {
                client.makeBucket(MakeBucketArgs.builder().bucket(this.props.getBucket()).build());
            }
            if (this.props.isVersionEnabled()) {
               client.setBucketVersioning(SetBucketVersioningArgs.builder()
                   .bucket(this.props.getBucket())
                   .config(new VersioningConfiguration(VersioningConfiguration.Status.ENABLED, false))
                   .build());
            }
        };
    }
}
```

La classe "***[Nom de l'application]S3Factory***" est donc une configuration Spring responsable de la création et de la gestion des clients S3  utilisés par l'application. Elle utilise un pattern factory via la classe interne "***S3ClientFactory***" pour créer des instances de client S3 à la volée, ce qui permet de toujours utiliser des credentials valides et à jour. Les credentials sont stockés temporairement dans "***CredentialsWrapper***" et sont rafraîchis automatiquement lorsqu'ils sont expirés, via la méthode "*refreshCredentials()*". Cette méthode peut être adaptée pour interroger un STS ou un fournisseur OIDC (Keycloak, Serveur S3, STS, etc.) afin d'obtenir des credentials temporaires en production. La factory garantit ainsi que toutes les opérations S3 réalisées par les services utilisent des identifiants sécurisés, évitant ainsi les problèmes liés aux clés statiques ou expirées.

❗ Le serveur S3 ne remplace pas un serveur d'authentification comme Keycloak, il ne gère pas le login utilisateur ni la génération de jetons JWT. En revanche, il peut jouer le rôle d'un STS (Security Token Service) : après qu'un utilisateur ou une application se soit authentifié auprès d'un fournisseur OIDC/SSO (ex. Keycloak), le serveur S3 valide le jeton et génère des credentials S3 temporaires (accessKey, secretKey et expiration). Ces credentials permettent à l'application d'accéder au stockage de manière sécurisée et limitée dans le temps, garantissant que les clés statiques ne sont jamais exposées. Ainsi, Keycloak (par exemple) gère l'identité, tandis que le serveur S3 (par exemple) gère l'accès sécurisé aux ressources.

Le fonctionnement du mécanisme SSO + STS avec le serveur S3 se déroule en plusieurs étapes :

- Chaque utilisateur se voit attribuer des rôles ou groupes : par exemple lecture uniquement ou lecture/écriture.

- Authentification auprès du SSO : l'utilisateur ou l'application se connecte et reçoit un jeton JWT prouvant son identité.

- Appel du STS du serveur S3 : le jeton JWT est envoyé au serveur S3 via l'API STS, qui le valide auprès du serveur SSO.

- Génération de credentials temporaires : le serveur S3 renvoie un accessKey, un secretKey et une date d'expiration. Ces credentials sont limités dans le temps et sécurisés.

- Utilisation des credentials temporaires : l'application crée le client S3 à la volée avec ces credentials pour effectuer toutes les opérations sur le stockage.

- Rafraîchissement automatique : lorsque les credentials expirent, la factory appelle à nouveau le STS pour obtenir de nouveaux credentials valides.

❗ Cette classe "***[Nom de l'application]S3Factory***" fournit donc une fabrique prête à l'emploi pour créer des clients S3 avec des credentials. Par défaut,  elle utilise les credentials statiques définis dans "*application.properties*", assurant un fonctionnement immédiat pour tous les services utilisant le stockage. Pour les environnements nécessitant une sécurité plus sophistiquée, le développeur peut modifier la méthode "*refreshCredentials()*" afin d'intégrer un mécanisme OIDC ou STS (Secure Token Service) et générer des credentials temporaires plus spécifiques. Cette approche garantit à la fois simplicité pour l'usage standard et extensibilité pour la production sécurisée.

Tout a été fait afin d'essayer de rendre le code le plus générique possible afin de le découpler de toute implémentation spécifique. Ainsi les différents services S3 récupèrent un client "***[Nom de l'application]S3Service***". Par défaut ce client est une implémentation *Minio*, mais les services ne sont pas censés la connaitre puisqu'ils utilisent uniquement l'interface précitée par le biais des trois méthodes "*upload([..]), download([...]) et delete([...])*". L'implémentation spécifique des méthodes est alors située au niveau de la fabrique avec le code suivant : 

```java
public class S3ClientFactory implements DemoS3Service {
  ...
  @Override
  public void upload(final DemoS3ContentRequest params) throws Exception {

      PutObjectArgs.Builder builder = PutObjectArgs.builder()
          .bucket(params.getBucket())
          .object(params.getKey())
          .stream(params.getContent(), params.getSize() != null ? params.getSize() : -1, 10 * 1024 * 1024);
          
      builder.contentType(
		  params.getContentType() != null && !params.getContentType()
		  .isBlank() ? params.getContentType() : "application/octet-stream");
		  
      builder.userMetadata(
	      params.getMetadata() != null ? params.getMetadata() : java.util.Collections.emptyMap());
	      
	  if (params.hasRetention()) {
	      RetentionMode retentionMode = RetentionMode.valueOf(params.getRetentionMode().toUpperCase());
	      builder.retention(new Retention(retentionMode, params.getRetainUntil().atZone(ZoneOffset.UTC)));
	  }
	  if (params.isImmutable() && exists(params.getBucket(), params.getKey())) {
	      throw new TestValidationException("Le document est immutable et existe déjà : " + params.getKey());
	  }
      getClient().putObject(builder.build());
  }

  @Override
  public InputStream download(final DemoS3ContentRequest params) throws Exception {
      GetObjectResponse object = getClient().getObject(GetObjectArgs.builder().bucket(params.getBucket())
        .object(params.getKey()).build());
        
      StatObjectResponse stat = getClient().statObject(StatObjectArgs.builder().bucket(params.getBucket())
        .object(params.getKey()).build());

      Map<String, List<String>> headers = new HashMap<>();
      if (stat.contentType() != null) {
         headers.put("Content-Type", List.of(stat.contentType()));
      }

      headers.put("Content-Length", List.of(String.valueOf(stat.size())));
	  stat.userMetadata().forEach((key, value) -> headers.put("x-amz-meta-" + key, List.of(value)));
	  
	  if (stat.etag() != null) {
	      headers.put("ETag", List.of(stat.etag()));
	  }
	  return new DocumentContent(object, headers);
  }

  @Override
  public void delete(final DemoS3ContentRequest params) throws Exception {
      getClient().removeObject(RemoveObjectArgs.builder()
         .bucket(params.getBucket()).object(params.getKey()).build());
  }
}
```

La ligne stream(document, -1, 10 * 1024 * 1024) sert à envoyer le contenu du fichier vers le stockage S3 sous forme de flux (InputStream). Le -1 indique que la taille du fichier n'est pas connue à l'avance, ce qui permet de traiter des fichiers de n'importe quelle taille sans pour autant les charger entièrement en mémoire. Le troisième paramètre (10 * 1024 * 1024) définit la taille du buffer utilisé pour le streaming (ici 10 Mo), optimisant la lecture et l'écriture par bl
ocs pour améliorer les performances et réduire l'usage mémoire. Cette approche est essentielle pour gérer efficacement les gros fichiers.
Au niveau de l'implémentation pour la récupération du document, on peut remarquer l'encapsulation dans "***DocumentContent***" qui retourne à la fois le flux contenant le document (fichier) et la liste des métadonnées (si elles existent) à positionner dans les en-têtes de la réponse HTTP. Par défaut ces métadonnées sont suffixées par "*x-amz-meta-*" qui est la norme AWS S3 mais cette partie de code étant entre balises "*user code*", il est possible de modifier ce choix.

Pour modéliser l'envoi, la récupération ou la suppression d'un fichier dans un espace de stockage de type "**S3**", il suffit de modéliser uniquement un service au niveau de la couche soa. En effet, un fichier ne représentant pas une entité en tant que telle, il n'est pas nécessaire de modéliser la couche de persistance (fichier de modélisation '.entity') et son objet métier (DTO).

Le service est toujours un service de type "*provided*" et une modélisation complète peut ressembler à ceci : 

<img src="images/pcm-model-adv-entity-9.png" alt="Storage S3">

Plusieurs types de données spécifiques au stockage S3 sont disponibles afin de pouvoir correctement modéliser les services, ces types sont les suivants : 

- ***S3DocumentIn*** : Le document à charger.
- ***S3DocumentOut*** : Le document à récupérer.
- ***S3ContentType*** : Le type de document (si besoin).
- ***S3Metadata*** :  Les données supplémentaires (si besoin).
- ***S3Bucket*** : Le bucket (répertoire(s)) supplémentaire (si besoin).
- ***S3DocumentName*** : Le nom du document.

❗ Bien faire attention lors de la modélisation à ne pas confondre et mélanger "*S3DocumentIn*" (entrée) et "*S3DocumentOut*" (sortie) , dans tous les cas, une erreur de modélisation entrainerait l'abscence de génération automatique au niveau de la couche de persistance ce qui obligerait le développeur à écrire cette partie manuellement. 

Cette modélisation appelle les explications suivantes :

- Un service de type S3 doit obligatoirement avoir la métadonnée "*STORAGE*" de positionnée au niveau du service.

- Au niveau d'une opération, un document à charger ou à récupérer doit obligatoirement être un paramètre avec pour type : "*S3Document*". Le document doit toujours être passé dans le corps de la requête (body).

- Si le service est amené à charger des documents avec différents formats (bien que dans le cadre de cet exemple, on ait nommé le service "*fichierPdf*"), il peut être nécessaire de préciser en paramètre le type de document qui va être chargé. Dans le cas de cet exemple il s'agit du paramètre "*documentType*" avec pour type : "*S3DocumentType*".

- Si le document soit se positionner au au niveau d'un sous-répertoire et non directement au niveau du répertoire racine por l'application, alors il est nécessaire de le préciser avec un paramètre supplémentaire de type "*S3Bucket*". 

- Si le service est amené à charger des métadonnées supplémentaires qui vont être associées au document, il est alors nécessaire de rajouter un paramètre avec le type "*S3Metadata*" pour son opération d'upload. Les métadonnées doivent toujours être passées dans le corps de la requête (body).

❗ Au niveau de la couche de persistance (couche qui, dans le cas d'un service S3, effectue l'appel à l'Api externe de stockage des fichiers), le code nécessaire à l'ensemble des opérations peut être généré automatiquement par "**Pacman**" à la seule condition que la modélisation respecte les conditions suivantes au niveau des paramètres en entrée : 

- Pour une lecture (*GET*), l'opération doit au minimum avoir le nom du fichier à rechercher ("*S3DocumentName*") et doit retourner obligatoirement le fichier ("*S3DocumentOut*"). 

- Pour un enregistrement (*POST*) l'opération peut avoir (l'ordre est sans importance), le nom du fichier à enregistrer ("*S3DocumentName*"), le fichier ("*S3DocumentIn*"), les métadonnées pour le fichier ("*S3Metadata*"), le type de fichier à enregistrer ("*S3ContentType*"). 

  Par ailleurs il est aussi possible de modéliser une date de rétention au niveau du service (applicable pour l'ensemble des documents qui seront chargés par le biais de ce service). Pour ce faire se positionner au niveau de l'opération et ajouter les deux métadonnées suivantes : "STORAGE\_RETENTION" et "*STORAGE\_RETENTION\_DURATION*".

  La métadonnée "*STORAGE\_RETENTION*" doit obligatoirement prendre une des deux valeurs suivantes "*COMPLIANCE*" ou "*GOVERNANCE*" (se référer au normes de stockage S3 pour la compréhension de ces données). La métadonnée "*STORAGE\_RETENTION\_DURATION*" quant à elle prend par défaut un nombre de mois pendant lequel le document ne peut être supprimé de l'espace de stockage. Il est aussi possible de le spécifier en nombre de jours ou en nombre d'années avec par exemple "*12M*" ou "*12J*" ou "*12A*".  Lorsque aucune unité n'est précisée, la durée est automatiquement interprétée en mois. Ainsi, les valeurs "*12*" et "*12M*" sont strictement équivalentes. La valeur définie est utilisée pour calculer automatiquement la date de fin de rétention à partir de la date courante lors du dépôt du document dans le stockage S3.
  
  Enfin il est possible d'empêcher toute modification de document à l'aide de la métadonnée "*STORAGE_IMMUTABLE*".
  
  <img src="images/pcm-model-adv-storage-s3.png" alt="Storage S3">
  
  ❗ Pour rappel l'utilisation du versionning pour l'ensemble des documents est à paramétrer au niveau du fichier "*application.properties*" à l'aide du paramètre global : "*s3.version.enabled*".
 
- Pour une opération de suppression (*DELETE*), ici encore, seul un paramètre est nécessaire, comme pour la lecture, il s'agit cette fois du nom du fichier à supprimer ("*S3DocumentName*").

- De manière générale, toute opération doit obligatoirement avoir un paramètre de sortie, comme n'importe autre opération REST.

- La paramètre "*S3Bucket*" (répertoire) peut être ajouté dans n'importe qu'elle requête si le document sur lequel le développeur désire agir ne se situe pas directement à la racine (pour l'application) du serveur S3.

- "*S3DocumentIn*" et "*S3Metadata*" doivent obligatoirement être passés dans le BODY de la requête.

- L'ordre des paramètres est sans importance.

❗ Il est à noter que le service n'est pas ici directement un service de persistance vers une base de données, il sera donc automatiquement appelé : "***[Nom de l'application]S3ProviderImpl***". 

❗ Cependant, il est toujours possible de rajouter autant de paramètres que nécessaires afin de remplir les différentes obligations utiles pour le bon fonctionnement de l'application. Par défaut lors de la génération de l'implémentation du service de persistance S3, un service de persistance JPA est automatiquement mis à disposition si le développeur désire aussi effectuer simultanément des opérations en base de données. Au niveau des balises de type "*user code*", il peut alors écrire toutes les opérations de persistance JPA dont il a besoin, tout en les reportant aussi au niveau de l'interface (et du stub pour les tests). 

```java
private final Demo_storageS3Factory.S3ClientFactory clientStorage;

/** Propriétés pour interagir avec le mécanisme de stockage s3 externe. */
private final Demo_storageS3Properties propsStorage;

/** Gestionnaire de persistance jpa. */
private final EntityManager entityManager;

/**
 * Constructeur permettant l'injection du client technique responsable des
 * opérations de communication avec le système de stockage de document.
 *
 * @param clientStorage client utilisé pour accéder au système de stockage.
 * @param propsStorage  propriétés utilisées pour accéder au système de
 *                      stockage.
 * @param entityManager gestionnaire de persistance jpa.
 */
@Autowired
public FichierPdfS3ProviderImpl(final Demo_storageS3Factory.S3ClientFactory clientStorage,
		final Demo_storageS3Properties propsStorage, final EntityManager entityManager) {
	this.clientStorage = clientStorage;
	this.propsStorage = propsStorage;
	this.entityManager = entityManager;
}
```

Si le développeur à besoin des opérations jpa il peut alors y accéder au niveau du service situé dans le domaine en référencant les opérations spécifiques écrites précédemment au niveau du gestionnaire de persistance S3. 

Par exemple (évidemment les paramètres peuvent aussi provenir directement de la modélisation) : 

```java
...
/** Interface de persistance. */
private final FichierPdfProvider fichierPdfProvider;
...

@Override
public DocumentContent recupereFichier(final String nomDocument) {

    // Start of user code b7aea9f19f9db89764966db8aaa9283d
    
    String additionnalParam_1 = "xxxxxxxxxxxxxxxxxxxx";
    String additionnalParam_2 = "yyyyyyyyyyyyyyyyyyyy";
    this.fichierPdfProvider.operationJpa(nomDocument, additionnalParam_1, additionnalParam_2);
    
    // Placer ici tout le code fonctionnel nécessaire...

    // End of user code

    DocumentContent document = this.fichierPdfProvider.recupereFichier(nomDocument);
    return document;
}
```

❗ Ne pas oublier d'ajouter l'annotation d'atomicité au niveau de l'opération si cela est nécessaire : 

```java
// Start of user code 8fab803f18a91fc9f3955b79143abac8
@Transactionnal
// End of user code
@Override
public DocumentContent recupereFichier(final String nomDocument) {
  ...
}
```


Le code généré au niveau de l'implémentation du service d'infrastructure est le suivant :

Au lieu de l'api de persistance c'est donc le client S3 (cf. "***[Nom de l'application]S3Config***") qui est automatiquement injecté (sous le nom "clientStorage") au niveau du service de persistance.

Pour une opération GET (contrôleur puis service) : 

```java
@GetMapping(value = "/s3/{name}", produces = "application/octet-stream")
@Operation(operationId = "recupereFichier", description = "DESCRIPTION A IMPLEMENTER"
        , tags = { "fichierPdf" }, parameters = {
		@Parameter(name = "name", description = "DESCRIPTION A IMPLEMENTER"
		, required = true, in = ParameterIn.PATH, example = "") })

@ApiResponses(value = { @ApiResponse(responseCode = "200", description = "OK", 
        content = @Content(mediaType = "application/octet-stream", 
        schema = @Schema(type = "string", format = "binary"))) })

public ResponseEntity<InputStreamResource> recupereFichier(
		@PathVariable(name = "name", required = true) String nomDocument) throws IOException {
	ResponseEntity.BodyBuilder responseBuilder = ResponseEntity.status(200);

	// Start of user code a7d8e6975200b8ab414b8a4f8bb7ccac
	responseBuilder.header("Content-Disposition", "attachment; filename=" + nomDocument + "");
	// End of user code

	return responseBuilder.body(new DemoS3HttpAdapter(this.fichierPdf.recupereFichier(nomDocument), 
	   responseBuilder, nomDocument));
}
```
On peut voir que le service retourne un "*InputStreamResource*" mieux géré par le framework Spring mais dans l'ensemble de la chaine hexagonale, c'est bien un simple "*DocumentContent*" qui est utilisé pour le passage du document, ce qui évite d'avoir une ingérence du framework au niveau du domaine. L'adaptateur "*DemoS3HttpAdapter*" permet de transformer le "*DocumentContent*" en "*InputStreamResource*" et de positionner les métadonnées du document au niveau des en-têtes HTTP.

```java
public InputStream recupereFichier(final String nomDocument) {
    // Start of user code a7d8e6975200b8ab414b8a4f8bb7ccac
    try {
         DemoS3ContentRequest requestContent = DemoS3ContentRequest.builder()
             .withKey(nomDocument)
             .withBucket(propsStorage.getBucket())
             .build();
         return clientStorage.download(requestContent);
    } catch (Exception exception) {
         throw new RuntimeException("Erreur dans l'execution de l'opération 'recupereFichier' : " 
             + exception.getMessage());
    }
    // End of user code
}
```

Toujours dans l'objectif de découplage, on peut remarquer que l'ensemble des paramètres sont passé par le biais de la classe "***DemoS3InParams***" qui met à disposition un "*builder*" permettant d'ajouter à la volée l'ensemble des paramètres nécessaires selon le besoin. Par défaut les méthodes disponibles sont : 

- ***withBucket(final String request)*** : Spécification du sous répertoire si le document n'est pas directement stocké au niveau de la racine S3 pour l'application.
- ***withKey(final String key)*** : Spécification de la clé pour le document (le nom du document).
- ***withContent(final InputStream content)*** : Spécification du document.
- ***withContentType(final String contentType)*** : Spécification du type pour le document.
- ***withMetadata(final Map<String, String> metadata)*** : Spécification des métadonnées additionnelles pour le document. 
- ***withSize(final Long size)*** : Spécification de la taille du document.

Ainsi une requête de récupération d'un document peut ressembler à ceci (noter les métadonnées "*x-amz-meta-*") : 

<div align="center">
  <img src="images/pcm-soa-s3-headers.png" alt="Architecture S3" >
</div>

Pour une opération POST (contrôleur puis service) : 

```java
@PostMapping(value = "/s3/{name}", produces = "application/json", consumes = "multipart/form-data")

@Operation(operationId = "ajouteFichier", description = "DESCRIPTION A IMPLEMENTER", tags = {
	"fichierPdf" }, parameters = {
		@Parameter(name = "name", description = "DESCRIPTION A IMPLEMENTER", required = true, 
		in = ParameterIn.PATH, example = ""),
		@Parameter(name = "contentType", description = "DESCRIPTION A IMPLEMENTER", 
		required = true, in = ParameterIn.QUERY, example = "") })

@ApiResponses(value = {
		@ApiResponse(responseCode = "200", description = "OK", content = @Content(mediaType =
		"application/json", schema = @Schema(implementation = String.class))) })

public ResponseEntity<String> ajouteFichier(@PathVariable(name = "name", required = true) String nomDocument,
		@RequestPart(name = "file", required = true) MultipartFile document,
		@RequestParam(name = "contentType", required = true) String documentType,
		@RequestPart(name = "metadata", required = true) String documentMeta) throws IOException {

	ResponseEntity.BodyBuilder responseBuilder = ResponseEntity.status(200);

	return responseBuilder.body(
			this.fichierPdf.ajouteFichier(nomDocument, 
			    document.getInputStream(), documentType, documentMeta));
}
```

Il n'y a pas d'annotation @RequestBody car celle-ci est utilisée pour lire un seul corps de requête JSON ou XML. Dans le cas d'un envoi multipart, la requête est composée de plusieurs parties indépendantes (fichier, métadonnées, champs simples). Chaque partie doit donc être récupérée séparément avec @RequestPart (pour les parties du multipart comme le fichier ou un JSON) ou @RequestParam (pour les champs simples). Ainsi, le fichier et les métadonnées ne sont pas dans un objet unique mais dans différentes parties de la requête multipart.

Les métadonnées sont passées sous forme de chaîne JSON (String) car l'API S3 n'accepte que des paires clé/valeur de chaînes (Map<String, String>). Ces métadonnées sont passées sous forme de chaîne JSON car l'API Swagger/OpenAPI ne permet pas de transmettre directement une Map<String, String> dans une requête multipart. Côté serveur, cette chaîne est ensuite convertie en Map pour être attachée au fichier lors de l'upload vers S3.

❗ Le code "*return null;*" présent dans la méthode est simplement un placeholder généré automatiquement. Comme le code est généré par un outil, le générateur ne sait pas ce que le développeur souhaite réellement renvoyer après l'upload du fichier. Il sert donc de valeur par défaut, à remplacer par une réponse plus pertinente (par exemple l'URL du fichier, un identifiant, ou un message de succès) selon les besoins de l'application.

```java
public String ajouteFichier(final String nomDocument, final InputStream document, 
    final String documentType, final String documentMeta) {

    // Start of user code acccf885e0e2a6ffd526ce98edbf7089
    try {
        Map<String, String> metaDataMap = new ObjectMapper().readValue(documentMeta, 
            new TypeReference<Map<String, String>>() {});
            
        DemoS3RequestContent requestContent = DemoS3RequestContent.builder()
             .withKey(nomDocument)
             .withBucket(propsStorage.getBucket())
             .withMetadata(metaDataMap)
             .withContentType(documentType)
             .withContent(document)
             .build();
             
         clientStorage.upload(requestContent);
         return null;
    } catch (Exception exception) {
         throw new RuntimeException( "Erreur dans l'execution de l'opération 'ajouteFichier' : " 
            + exception.getMessage());
    }
    // End of user code
}
```

Pour une opération DELETE (contrôleur puis service) : 

```java
@DeleteMapping(value = "/s3/{name}", produces = "application/json")

@Operation(operationId = "supprimeFichier", description = "DESCRIPTION A IMPLEMENTER", 
   tags = { "fichierPdf" }, parameters = {
		@Parameter(name = "name", description = "DESCRIPTION A IMPLEMENTER", 
		required = true, in = ParameterIn.PATH, example = "") })

@ApiResponses(value = {
		@ApiResponse(responseCode = "200", description = "OK", content = 
		@Content(mediaType = "application/json", schema = @Schema(implementation = String.class))) })

public ResponseEntity<String> supprimeFichier(@PathVariable(name = "name", required = true) 
    String nomDocument) throws IOException {

	ResponseEntity.BodyBuilder responseBuilder = ResponseEntity.status(200);
	return responseBuilder.body(this.fichierPdf.supprimeFichier(nomDocument));
}
```
❗ Le code "*return null;*" présent dans la méthode est simplement un placeholder généré automatiquement.

```java
public String supprimeFichier(final String nomDocument) {

    // Start of user code 05710062a92d01c62c56dc8838a2e405
    try {
       
       DemoS3ContentRequest requestContent = DemoS3ContentRequest.builder()
            .withKey(nomDocument)
            .withBucket(propsStorage.getBucket())
            .build();
			
	   clientStorage.delete(requestContent);
	   return null;
    } catch (Exception exception) {
       throw new RuntimeException( "Erreur dans l'execution de l'opération 'supprimeFichier' : " 
          + exception.getMessage());
    }
    // End of user code
}
```

❗  Encore une fois, pour rappel, l'ensemble du code pour les services de persistance n'est pas généré dès que la signature de l'opération ne correspond pas à celle attendue par les générateurs **Pacman**. La génération sera alors du type : 

```java
public String supprimeFichier(final String nomDocument) {

   // Start of user code 05710062a92d01c62c56dc8838a2e405
   
   throw new DemoNotImplementedException( "La méthode 'supprimeFichier' n'a pas été implémentée");
   
   // End of user code
}
```

Pareillement, on peut encore remarquer qu'au niveau des différents services pour la couche de persistance, l'appel à l'implémentation "*Minio*" utilisée par défaut n'est pas visible. Les services se contentent, très simplement, de faire appel au client par le biais des méthodes "*upload([..]), download([...]) et delete([...])*" de l'interface en envoyant simplement comme paramètre un design-pattern "*builder*". Si besoin, le développeur dispose de zones avec des balises "*user-code*" afin de compléter les paramètres ainsi que l'implémentation au niveau de la fabrique.

Un bref shéma récapitulatif explique le fonctionnement de cette implémentation S3 : 

<div align="center">
  <img src="images/pcm-soa-s3-impl.png" alt="Architecture S3" width="500">
</div>

#### Protocoles horodatage / signature

L'horodatage électronique et la signature électronique reposent sur des mécanismes normalisés, mais ne disposent pas du même niveau de standardisation concernant les échanges avec les prestataires externes.

L'horodatage s'appuie notamment sur la norme RFC 3161, qui définit précisément le format des requêtes, les modalités de communication avec une autorité d'horodatage (TSA) et le format des réponses. Il est donc possible de développer un mécanisme de communication générique, compatible avec les différents prestataires respectant ce protocole, sans connaître à l'avance leur implémentation particulière.

La signature électronique repose notamment sur des formats normalisés tels que CMS/PKCS#7 (RFC 5652), qui définissent la structure des signatures et des données associées. En revanche, ces normes ne définissent pas d'API universelle pour solliciter un prestataire de signature. Chaque fournisseur dispose de ses propres modalités d'authentification, de transmission des documents, de gestion des signataires et de récupération des signatures.

Le framework adopte donc deux approches complémentaires : un mécanisme générique de communication pour l'horodatage RFC 3161 et une architecture extensible pour la signature électronique, permettant aussi bien une signature locale qu'une intégration avec un prestataire externe au moyen d'un connecteur adapté.

#### Mise en place de l'horodatage

❗ Ce service est en version Alpha...

**Pacman** fournit un service d'horodatage électronique permettant d'associer à un document une preuve cryptographique de son existence à une date donnée. Il s'appuie sur le standard RFC 3161 – Internet X.509 Public Key Infrastructure Time-Stamp Protocol (TSP) et sur une autorité d'horodatage externe, appelée TSA (Time Stamping Authority). C'est l'autorité TSA qui signe cryptographiquement le jeton d'horodatage contenant l'empreinte du document et la date certifiée.

Le service permet notamment de :

- Calculer l'empreinte cryptographique d'un document.
- Demander un horodatage à une autorité TSA.
- Récupérer et vérifier le jeton d'horodatage retourné.
- Vérifier le certificat de l'autorité d'horodatage et sa chaîne de certification.
- Contrôler, selon la configuration, l'état de révocation des certificats.
- Collecter les certificats et les preuves cryptographiques associées.
- Restituer ces éléments à l'application appelante pour leur conservation.

Le framework est conçu comme un composant technique réutilisable. Par défaut, il ne prend pas en charge le stockage des documents ou des preuves, cette responsabilité appartient à l'application qui l'utilise (dans le cas de **Pacman** il s'agit du stockage de type S3).

Le framework ne transmet pas le contenu du document à l'autorité d'horodatage. Il calcule d'abord une empreinte cryptographique du document. Cette empreinte est une représentation de taille fixe obtenue à partir du contenu du fichier au moyen d'un algorithme cryptographique, par exemple SHA-256.
Une modification, même minime, du document entraîne normalement une empreinte différente.
L'autorité TSA reçoit donc uniquement cette empreinte, et non le document original.

Cela présente plusieurs avantages :

- Le document reste sous le contrôle de l'application.
- Son contenu n'est pas communiqué à l'autorité TSA.
- La preuve produite est indépendante du format du document.
- La vérification ultérieure peut être réalisée à partir du document original et du jeton conservé.

Le protocole RFC 3161 définit les échanges entre un client et une autorité d'horodatage.
Il repose principalement sur deux éléments.

La demande d'horodatage (TimeStampReq) qui contient notamment :

- L'algorithme utilisé pour calculer l'empreinte.
- L'empreinte du document.
- Un nonce permettant d'associer la réponse à la demande.
- Une indication demandant l'inclusion du certificat du signataire du jeton.

La réponse d'horodatage (TimeStampResp) qui contient le statut de la demande et, lorsqu'elle aboutit, un jeton d'horodatage signé (TimeStampToken).

Ce jeton contient notamment :

- L'empreinte du document.
- L'algorithme de calcul de cette empreinte.
- La date d'horodatage certifiée (genTime).
- Le numéro de série du jeton.
- L'identifiant de l'autorité d'horodatage.
- La signature cryptographique de l'autorité TSA.
- Les certificats collectés.
- Les réponses OCSP collectées.
- Les CRL collectées.

Le jeton est encodé au format ASN.1 DER et repose sur CMS (Cryptographic Message Syntax).
Par ailleurs, OCSP (Online Certificate Status Protocol) permet de vérifier en ligne si un certificat électronique est toujours valide ou s'il a été révoqué. Le service interroge un serveur OCSP qui retourne son état : valide, révoqué ou indéterminé.

CRL (Certificate Revocation List) quant à lui, est une liste publiée par une autorité de certification qui recense les certificats qu'elle a révoqués avant leur date d'expiration. Le framework télécharge cette liste et vérifie si le certificat concerné y figure.

Ces deux mécanismes sont complémentaires : OCSP permet une interrogation individuelle et CRL fournit une liste de révocations. Ils permettent de vérifier que les certificats utilisés pour l'horodatage étaient fiables à la date considérée.

<div align="center">
  <img src="images/pcm-soa-timestamp-impl.png" alt="Horodatage" width="800">
</div>

L'ensemble des classes générées sont situées dans du projet d'infrastructure au niveau du package "***[Package racine].app.document.signature***".

Le point d'entrée principal est la classe "***[Nom de l'application]TimestampService***" qui expose une méthode publique unique "***timestamp(final byte[] document)***". Cette méthode reçoit le contenu binaire du document et retourne un objet de type "***[Nom de l'application]TimestampResult***".

Le fonctionnement général est le suivant :

- Vérification du document fourni.
- Calcul de son empreinte cryptographique.
- Construction de la demande RFC 3161.
- Transmission de la demande à l'autorité TSA.
- Réception et analyse de la réponse.
- Vérification du jeton d'horodatage.
- Validation éventuelle de la chaîne de certificats.
- Contrôle éventuel de révocation et collecte des preuves.

Le service est injecté directement dans le composant métier qui prend en charge les documents. Il n'est pas nécessaire de créer un service intermédiaire uniquement pour appeler l'horodatage.

Par exemple, lors du téléversement d'un document :

- L'utilisateur sélectionne un fichier.
- L'application reçoit son contenu.
- L'application appelle "***[Nom de l'application]TimestampService.timestamp(document)***.
- Le framework réalise l'horodatage.
- L'application récupère CcTimestampResult.
- L'application stocke le document et les éléments d'horodatage.

Pour que le service puisse horodater un document il suffit simplement d'ajouter la métadonnée "*STORAGE_TIMESTAMP*" au niveau de l'opération. Ainsi, si on reprend l'opération d'enregistrement d'un document préalablement modélisée pour le stockage S3, la génération devient  : 

```java
public String ajouteFichier(final String nomDocument, final InputStream document, 
    final String documentType, final String documentMeta) {

    // Start of user code acccf885e0e2a6ffd526ce98edbf7089
    try {
    
        DemoTimestampResult timestampResult = this.timestampService.timestamp(document.readAllBytes());
    
        Map<String, String> metaDataMap = new ObjectMapper().readValue(documentMeta, 
            new TypeReference<Map<String, String>>() {});
            
        DemoS3RequestContent requestContent = DemoS3RequestContent.builder()
             .withKey(nomDocument)
             .withBucket(propsStorage.getBucket())
             .withMetadata(metaDataMap)
             .withContentType(documentType)
             .withContent(document)
             .build();
             
         clientStorage.upload(requestContent);
         
        DemoS3RequestContent tokenContent = DemoS3RequestContent.builder()
              .withKey(nomDocument + ".tsr")
              .withBucket(propsStorage.getBucket())
              .withContent(new ByteArrayInputStream(timestampResult.getToken()))
              .build();
              
        clientStorage.upload(tokenContent);
         
        for (int i = 0; i < timestampResult.getCertificates().size(); i++) {
              DemoS3RequestContent certificatesContent = DemoS3RequestContent.builder()
                 .withKey(nomDocument + ".certificates/" + i + ".cer")
                 .withBucket(propsStorage.getBucket())
                 .withContent(new ByteArrayInputStream(timestampResult.getCertificates().get(i)))
                 .build();
                 
               clientStorage.upload(certificatesContent);
        }
         
        for (int i = 0; i < timestampResult.getOcspResponses().size(); i++) {
              DemoS3RequestContent ocspContent = DemoS3RequestContent.builder()
                 .withKey(nomDocument + ".ocsp/" + i + ".der")
                 .withBucket(propsStorage.getBucket())
                 .withContent(new ByteArrayInputStream(timestampResult.getOcspResponses().get(i)))
                 .build();
                 
              clientStorage.upload(ocspContent);
        }
        
        for (int i = 0; i < timestampResult.getCrls().size(); i++) {
              DemoS3RequestContent crlsContent = DemoS3RequestContent.builder()
                 .withKey(nomDocument + ".crls/" + i + ".cer")
                 .withBucket(propsStorage.getBucket())
                 .withContent(new ByteArrayInputStream(timestampResult.getCrls().get(i)))
                 .build();
                 
              clientStorage.upload(crlsContent);
        }
         return null;
    } catch (Exception exception) {
         throw new RuntimeException( "Erreur dans l'execution de l'opération 'ajouteFichier' : " 
            + exception.getMessage());
    }
    // End of user code
}
```

❗ Il est à noter que l'utilisation de l'horodatage entraine automatiquement la génération de l'annotation "*@Transactionnal*" au niveau de l'opération.

❗ Dans le cadre d'une opération d'horodatage, deux éléments doivent obligatoirement être conservés : le document original, qui permettra de vérifier ultérieurement la correspondance avec l'empreinte horodatée, et le jeton d'horodatage RFC 3161, qui constitue la preuve de la date certifiée par l'autorité TSA. Les autres éléments constituent des sauvegardes complémentaires optionnelles, à savoir : les certificats utilisés lors de la validation, les réponses OCSP et les listes de révocation CRL.

Leur conservation est toutefois fortement recommandée, notamment pour permettre une vérification ultérieure et préserver les éléments nécessaires à la validation à long terme, même si les services de certification ne sont plus accessibles.

La récupération des éléments archivés s'effectue directement à partir de leur nom dans le stockage MinIO. Il suffit de connaître la clé utilisée lors de leur enregistrement pour les retrouver. Par exemple, pour récupérer le jeton d'horodatage associé à un document identifié par "*document*", il suffit d'utiliser la clé "*document*" + "*.tsr*". Le même principe s'applique aux certificats et aux preuves complémentaires, en utilisant les suffixes définis lors de leur sauvegarde.

Il suffit donc de modéliser les services applicatifs nécessaires à la consultation de ces éléments, en leur fournissant les clés correspondantes pour effectuer leur récupération depuis le serveur S3.

#### Mise en place des signatures

❗ Ce service est en version Alpha...

Le framework propose un mécanisme de signature électronique des documents, entièrement réalisé côté serveur.

❗ Il s'agit ici d'un générateur de type "*backend*", le choix retenu est donc de réaliser les opérations de signature électronique directement côté serveur, au moyen d'un service dédié et d'un fournisseur de signature configurable. Les informations cryptographiques nécessaires à la signature sont mises à disposition du backend, soit au moyen d'un magasin de clés au format PKCS12, soit depuis un coffre-fort externe tel que Vault. Cette approche présente l'avantage de centraliser les traitements cryptographiques, de simplifier l'intégration dans les applications métier et de ne pas imposer le développement d'une interface de signature spécifique. Elle permet également d'automatiser les opérations de signature et de maîtriser leur configuration au niveau de l'application.

L'autre approche consisterait à proposer un parcours de signature directement à l'utilisateur depuis une interface graphique. Si elle répond à des besoins différents, cette solution implique une complexité supplémentaire importante : développement ou intégration d'une interface de consultation et de validation des documents, gestion de l'identité des signataires, authentification renforcée, recueil explicite de leur consentement, gestion des parcours de signature et des éventuelles signatures multiples, ainsi que suivi des opérations et traitement des retours du prestataire. Elle nécessite également de prendre en compte les exigences réglementaires propres au niveau de signature recherché, notamment pour les signatures avancées ou qualifiées.

Le choix d'une signature côté serveur constitue donc une première approche volontairement centralisée et maîtrisée, adaptée aux besoins de signature automatisée et aux traitements métier du framework. Il ne vise pas à remplacer les parcours de signature personnelle nécessitant l'intervention explicite d'un utilisateur, qui doivent faire l'objet d'une intégration spécifique si les besoins fonctionnels du projet le justifient.

❗ Lorsqu'un utilisateur souhaite signer un document, l'application doit transmettre au service de signature l'identité de l'utilisateur authentifié (nom, prénom et, si nécessaire, identifiant unique). Cette identité doit impérativement être récupérée côté serveur à partir du contexte d'authentification de l'utilisateur (session, jeton JWT, etc.) et ne doit jamais être considérée comme fiable lorsqu'elle est simplement transmise par le navigateur. 

Dans le cas d'un prestataire externe, ces informations sont communiquées au prestataire afin qu'il puisse établir le lien entre l'utilisateur, son processus d'authentification et le certificat électronique utilisé pour produire la signature. Le prestataire peut notamment mettre en œuvre une authentification complémentaire pour confirmer l'identité du signataire avant d'autoriser la signature. Ainsi, le document signé peut être associé à une identité vérifiée et non simplement au compte utilisateur ayant déclenché l'opération.

La solution proposée permet donc de faire signer des documents en local ou par un prestataire de signature externe et de vérifier la validité des signatures produites.

La signature électronique repose sur des mécanismes cryptographiques utilisant des certificats numériques. Elle permet notamment de garantir :

- L'authenticité : identifier le signataire à partir de son certificat.
- L'intégrité : vérifier que le document n'a pas été modifié après sa signature.
- La traçabilité : conserver les éléments cryptographiques nécessaires à la vérification ultérieure de la signature.

Le mécanisme est conçu pour être exploité depuis les traitements métier de l'application. Il suffit de faire appel au service de signature pour transmettre le document à signer et récupérer le document signé.

La conservation du document signé reste indépendante du mécanisme cryptographique. Elle peut être réalisée au moyen des services de stockage de l'application, notamment sur un stockage compatible S3 tel que MinIO. Cela permet de conserver le document original, le document signé et, si nécessaire, les preuves complémentaires associées à la signature.

La production de la signature est déléguée à un prestataire spécialisé. Le framework assure quant à lui l'intégration avec ce prestataire et la validation du résultat obtenu. Le framework est conçu comme un composant technique réutilisable. Par défaut, il ne prend pas en charge le stockage des documents ou des preuves, cette responsabilité appartient à l'application qui l'utilise (dans le cas de **Pacman** il s'agit du stockage de type S3).

<div align="center">
  <img src="images/pcm-soa-signature-impl.png" alt="Signature" width="800">
</div>

L'ensemble des classes générées sont situées dans du projet d'infrastructure au niveau du package "***[Package racine].app.document.signature***".

Le point d'entrée principal est la classe "***[Nom de l'application]SignatureService***" qui expose une méthode publique unique "***sign(final byte[] document)***". Cette méthode reçoit le contenu binaire du document et retourne un objet de type "***[Nom de l'application]SignatureResult***". Cette organisation sépare les opérations cryptographiques, les échanges avec le prestataire et les contrôles de confiance associés aux certificats.

La signature est réalisée soit en local, soit par un prestataire externe configuré dans l'application. Le framework permet de basculer simplement d'une implémentation locale vers un prestataire externe de signature électronique, sans modifier le code métier ni le service de signature. Ce changement s'effectue exclusivement à partir du paramètre de configuration "*sign.signature-provider*", défini dans le fichier "*application.properties*".

Par défaut, le framework utilise l'implémentation locale :

```properties
# Prestataire de signature : LOCAL ou EXTERNAL
sign.signature-provider=LOCAL
```

Pour utiliser un prestataire externe, il suffit de modifier cette propriété

```properties
# Prestataire de signature : LOCAL ou EXTERNAL
sign.signature-provider=EXTERNAL
```

Au démarrage de l'application, Spring sélectionne automatiquement l'implémentation correspondante de l'interface "***[Nom de l'application]SignatureProvider***" grâce aux annotations "*@ConditionalOnProperty*".

L'implémentation locale assure directement la production de la signature CMS, tandis que l'implémentation externe délègue cette opération au service du prestataire, au moyen de son API ou de son protocole d'intégration spécifique.

Dans les deux cas, le fonctionnement du service de signature reste identique : il récupère le résultat de la signature et assure ensuite sa validation au moyen du service commun de validation. Ainsi, le recours à un prestataire externe ne nécessite aucune modification de l'application métier : seul le paramétrage et l'implémentation de l'interface d'intégration avec le prestataire sont nécessaires.

❗ Dans le cas d'une implémentation externe, le code spécifique au prestataire doit être développé dans les balises de type "*user code*" prévues à cet effet au niveau du code généré. Ces zones permettent d'intégrer librement les mécanismes de communication, d'authentification et d'échange avec le prestataire, sans risquer de perdre les développements lors d'une nouvelle génération du projet.

Dans le cas d'un prestataire externe par exemple : 

- Le service "***[Nom de l'application]SignatureService***" transmet le document à signer au composant (implémentation par défaut) "***[Nom de l'application][External]SignatureProvider***", qui assure la communication avec le prestataire.

- Le prestataire retourne un document signé au format CMS (Cryptographic Message Syntax). Ce format standard permet de transporter la signature cryptographique ainsi que les certificats nécessaires à son identification et à sa vérification.

- Le document signé est ensuite retourné à l'application pour être exploité ou conservé.

Le processus de signature comprend donc les étapes suivantes :

- Réception du document à signer.
- Vérification de la présence et de la validité du document.
- Transmission du document au prestataire de signature.
- Récupération du document signé au format CMS.
- Validation cryptographique de la signature lorsque cette fonctionnalité est activée.
- Retour du document signé à l'application.

Pour que le service puisse signer un document il suffit simplement d'ajouter la métadonnée "*STORAGE_SIGNATURE*" au niveau de l'opération. Ainsi, si on reprend l'opération d'enregistrement d'un document préalablement modélisée pour le stockage S3, la génération devient : 

```java
public String ajouteFichier(final String nomDocument, final InputStream document, 
    final String documentType, final String documentMeta) {

    // Start of user code acccf885e0e2a6ffd526ce98edbf7089
    try {
        DemoS3RequestContent requestContent = DemoS3RequestContent.builder()
          .withKey(nomDocument)
          .withBucket(propsStorage.getBucket())
          .withMetadata(metaDataMap)
          .withContentType(documentType)
          .withContent(document)
          .build();

        clientStorage.upload(requestContent);

        final byte[] documentBytes = document.readAllBytes();
        final byte[] signature = this.signatureService.sign(documentBytes);

        DemoS3RequestContent signatureContent = DemoS3RequestContent.builder()
          .withKey(nomDocument + ".p7s")
          .withBucket(propsStorage.getBucket())
          .withContentType("application/pkcs7-signature")
          .withContent(new ByteArrayInputStream(signature))
          .build();

        clientStorage.upload(signatureContent);
        return null;
    } catch (Exception exception) {
        throw new RuntimeException( "Erreur dans l'execution de l'opération 'ajouteFichier' : " 
        + exception.getMessage());
    }
    // End of user code
}
```

Une fois la signature obtenue, le document original et sa signature sont enregistrés séparément dans le stockage S3 (MinIO). Le document original est conservé sans modification, tandis que le fichier contenant la signature électronique est enregistré sous le même nom, avec l'extension .p7s.

Par exemple, pour un document nommé monDocument.pdf, les deux fichiers conservés sont :

- "*monDocument.pdf*" : le document original.
- "*monDocument.pdf.p7s*" : le fichier contenant la signature électronique au format CMS.

Cette séparation permet de conserver le document dans son format d'origine et de disposer indépendamment de sa signature électronique. Les deux fichiers peuvent ainsi être récupérés ultérieurement pour effectuer une vérification de la signature.

**Remarque** : la signature CMS produite dans ce fonctionnement est détachée du document original. Elle ne modifie donc pas le contenu du document et doit être conservée avec celui-ci pour permettre sa vérification ultérieure.

#### Mise en place de Stomp (Push)

Le mécanisme de Push repose sur le protocole STOMP, qui permet d'échanger des messages entre le serveur Spring Boot et les applications clientes connectées via WebSocket. Contrairement aux échanges REST classiques, le serveur peut ainsi transmettre une notification à un client sans attendre une nouvelle requête de sa part.

L'implémentation s'appuie sur trois composants principaux : la configuration WebSocket/STOMP, le broker de messagerie et le service d'envoi des notifications.

Pour bénéficier de la génération des services de push, il est nécessaire de cliquer sur la case à cocher "*Api REST - Activation des services de push*" au niveau de l'onglet "*Autre*" sur le formulaire de création du projet.

La configuration WebSocket/STOMP définit le point de connexion des clients, les préfixes de routage et les destinations prises en charge par le broker. Celui-ci assure la distribution des messages aux clients abonnés aux destinations correspondantes. Cette configuration est effectuée au niveau de la classe "***[Nom de l'application]WebSocketConfig***" dans le package racine pour la couche applicative de l'infrastructure, à savoir : "*[Package racine].app*" dans le projet : "***[Nom de l'application]-server***".

Le code par défaut de cette classe est le suivant : 

```java
@Configuration
@EnableWebSocketMessageBroker
public class DemoWebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Value("${push.websocket.endpoint}")
    private final String webSocketEndpoint;
    
    @Value("${push.stomp.application-prefix}")
    private final String applicationPrefix;
    
    @Value("${push.stomp.broker-prefixes}")
    private final String[] brokerPrefixes;

    @Value("${push.stomp.user-prefix}")
    private final String userPrefix;

    DemoWebSocketConfig(@Value("${push.websocket.endpoint}") final String webSocketEndpoint,
        @Value("${push.stomp.application-prefix}") final String applicationPrefix,
        @Value("${push.stomp.broker-prefixes}") final String[] brokerPrefixes,
        @Value("${push.stomp.user-prefix}") final String userPrefix) {
           this.webSocketEndpoint = webSocketEndpoint;
           this.applicationPrefix = applicationPrefix;
           this.brokerPrefixes = brokerPrefixes;
           this.userPrefix = userPrefix;
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint(this.webSocketEndpoint);
	}

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.enableSimpleBroker(this.brokerPrefixes);
        registry.setApplicationDestinationPrefixes(this.applicationPrefix);
        registry.setUserDestinationPrefix(this.userPrefix);
    }
}
```

Cette classe se contente de récupérer les propriétés du fichier de configuration "*application.properties*" puis, elle enregistre le point de connexion utilisé par les clients, active le broker de messagerie et définit les préfixes de routage. Ces derniers permettent de distinguer les messages entrants destinés à l'application, les destinations de diffusion gérées par le broker et les destinations individuelles utilisées pour adresser des notifications à un utilisateur particulier.


Un service de notification est aussi généré suite à la création du projet. Il est injecté dans les différents services métier concernés. Il utilise le composant SimpMessagingTemplate de Spring pour publier les messages et propose trois modes de diffusion : les notifications associées à un service métier, les notifications globales destinées aux clients abonnés à une destination commune et les notifications individuelles adressées à un utilisateur identifié.

Cette classe est la classe "***[Nom de l'application]NotificationService***" dans le package "*[Package racine].app.adapters.controllers*"

```java
@Service
public class DemoNotificationService {

    private final SimpMessagingTemplate messagingTemplate;
    private final String destinationPrefix;
    private final String notificationDestination;
    
    public DemoNotificationService(final SimpMessagingTemplate messagingTemplate,
        @Value("${push.stomp.destination-prefix}") final String destinationPrefix,
        @Value("${push.stomp.notification-destination}") final String notificationDestination) {
        this.messagingTemplate = messagingTemplate;
        this.destinationPrefix = destinationPrefix;
        this.notificationDestination = notificationDestination;
    }
	
	public void sendNotification(final String serviceName, final Object notification) {
	    this.messagingTemplate.convertAndSend(this.destinationPrefix + "/" + serviceName, notification);
	}
	
	public void sendGlobalNotification(final Object notification) {
	    this.messagingTemplate.convertAndSend(this.notificationDestination, notification);
	}
	
	public void sendUserNotification(final String userName, final Object notification) {
	    this.messagingTemplate.convertAndSendToUser(userName, "/queue/notifications", notification);
	}
}
```

La gestion des notifications PUSH repose sur deux niveaux de métadonnées dans le modèle :

- **Au niveau du service** : la métadonnée "*PUSH*" indique que le service prend en charge l'émission de notifications PUSH.

- **Au niveau de chaque opération** : une métadonnée précise le mode de notification à déclencher. "*PUSH_GLOBAL_NOTIFICATION*" : diffusion d'une notification à l'ensemble des abonnés à la destination globale, "*PUSH_SERVICE_NOTIFICATION* : diffusion d'une notification destinée aux abonnés du service, "*PUSH_USER_NOTIFICATION*" : envoi d'une notification à un utilisateur identifié. 

Pour chaque métadonnée portée par une opération, son corps contient le message à transmettre. Le générateur s'appuie ainsi sur ces informations pour produire l'appel correspondant au mécanisme d'envoi approprié. Cette modélisation permet d'activer explicitement le mécanisme PUSH au niveau du service, puis de choisir indépendamment, opération par opération, le type de diffusion souhaité et le message associé.

Ainsi, si on reprend notre exemple de récupération de l'ensemble des personnes : 

<div align="center">
  <img src="images/pcm-model-adv-stomp-1.png" alt="Stomp" width="800">
</div>

<div align="center">
  <img src="images/pcm-model-adv-stomp-2.png" alt="Stomp" width="800">
</div>

La génération donnera le code suivant au niveau du service (sachant que la classe "*notificationService*" a automatiquement été injectée dans le contrôleur): 

```java
public ResponseEntity<List<PersonneXtoImpl>> retourneTous() {

    ResponseEntity.BodyBuilder responseBuilder = ResponseEntity.status(200);
    
    notificationService.sendNotification("retourneTous", "Un listing de l'ensemble des personnes a été demandé.... ");
    
    return responseBuilder.body(this.gestionPersonnes.retourneTous().stream().map(o -> PersonneMapper.toXto(o)).collect(Collectors.toList()));
}
```

Pour les notifications de type "*PUSH_USER_NOTIFICATION*", le développeur doit fournir le code permettant de récupérer l'identifiant (userId) de l'utilisateur destinataire. Le générateur ne présuppose aucun mécanisme particulier d'identification et ne fournit donc pas cette logique automatiquement.

Ce choix est volontaire : le mécanisme PUSH est ainsi totalement indépendant des solutions d'authentification et de gestion des identités telles que SSO ou JWT. L'application reste ainsi libre d'utiliser le dispositif d'identification de son choix, ou de ne pas en utiliser, sans pour autant créer de dépendance technique entre la gestion des notifications et la stratégie de sécurité retenue.

```java
public ResponseEntity<List<PersonneXtoImpl>> retourneTous() {

    ResponseEntity.BodyBuilder responseBuilder = ResponseEntity.status(200);
    
    // Start of user code 1f82841b68b9a27af5cfcf572412847c
    
    String userId = null;
    
    // End of user code
    
    notificationService.sendUserNotification(userId, "Un listing de l'ensemble des personnes a été demandé.... ");
    
    return responseBuilder.body(this.gestionPersonnes.retourneTous().stream().map(o -> PersonneMapper.toXto(o)).collect(Collectors.toList()));
}
```

❗ Il est à noter que l'émission d'une notification est indépendante du traitement REST qui l'a déclenchée. Un service métier peut ainsi retourner sa réponse HTTP tout en publiant une notification destinée à un ou plusieurs clients connectés.

Pour recevoir les notifications PUSH, le client doit établir une connexion WebSocket avec le serveur en utilisant le point de connexion configuré, puis initier une session STOMP. Une fois connecté, il s'abonne aux destinations correspondant aux notifications qu'il souhaite recevoir. Il peut ainsi s'abonner à une destination de service (par exemple "*/topic/retourneTous*"), à la destination globale ("*/topic/notifications*") ou, dans le cas d'une notification individuelle, à sa destination utilisateur ("*/user/queue/notifications*"). Le broker se charge ensuite d'acheminer les messages vers les clients abonnés. L'abonnement est donc réalisé côté client : aucune inscription préalable n'est nécessaire côté serveur.

Les exemples suivants illustrent cette mise en œuvre dans différentes technologies clientes, pour les notifications de service (par exemple) :

```java
WebSocketClient webSocketClient = new StandardWebSocketClient();
WebSocketStompClient stompClient = new WebSocketStompClient(webSocketClient);
StompSessionHandler sessionHandler = new StompSessionHandlerAdapter() {

    @Override
    public void afterConnected(
        StompSession session,
        StompHeaders connectedHeaders) {
        session.subscribe("/topic/retourneTous",
            new StompFrameHandler() {
                @Override
                public Type getPayloadType(StompHeaders headers) {
                    return String.class;
                }

                @Override
                public void handleFrame(
                    StompHeaders headers, Object payload) {
                    System.out.println("Notification reçue : " + payload);
                }
            });
    }
};

stompClient.connectAsync(
    "ws://localhost:8081/ws",
    sessionHandler
);
```

```typescript
import { Client } from '@stomp/stompjs';

const client = new Client({
  brokerURL: 'ws://localhost:8081/ws',
  reconnectDelay: 5000,

  onConnect: () => {
    client.subscribe('/topic/retourneTous', message => {
      console.log('Notification reçue :', message.body);
    });
  }
});
client.activate();
```

❗ Les notifications PUSH sont totalement découplées des endpoints REST du service. Elles disposent de leur propre point d'entrée WebSocket ( par exemple : "*/ws*") et de leurs propres destinations STOMP (par exemple "*/topic/retourneTous*"). Ainsi, un service exposé en REST sur "*/api/v1.0/personnes*" peut émettre des notifications sur "*/topic/retourneTous*", sans que ces deux chemins soient liés techniquement. Le client utilise donc deux mécanismes indépendants : les endpoints REST pour effectuer ses appels et la connexion WebSocket pour recevoir les notifications en temps réel. Cette séparation permet de faire évoluer l'exposition REST et le mécanisme PUSH indépendamment l'un de l'autre.

#### Mise en place d'un service custom

Il est possible de créer des services d'infrastructure avec juste le squelette de base, ceci afin de coder librement (hors de tout gestionnaire de persistance Jpa ou autre). C'est donc au développeur de coder entièrement son service de persistance (ou autre) à l'intérieur des balises de type "*user code*".

Pour ce faire, il suffit simplement de positionner la métadonnée "*CUSTOM*" au niveau du service. La classe générée sera, quant à elle, toujours nommée : "***[nom du service]CustomProviderImpl***". 

Le code de chaque opération du service d'infrastructure est alors du type : 

```java
@Override
public String myCustomOperation(final Boolean forceStart) {

    // Start of user code 0235dc0e4fb20f159615b3d0358ad63c

    throw new ObeoTsBackupNotImplementedException
      ("La méthode 'myCustomOperation' n'a pas été implémentée");

    // End of user code
}
```

... et son constructeur est entièrement encadré par des balises de type "*user code*", ceci afin de pouvoir pratiquer les injections désirées : 

```java
// Start of user code 2129864a49adcaa3a812f92be467bf4e
// End of user code

/**
 * Constructeur.
 */
@Autowired
// Start of user code 2e3e969fd52202f4f94ef7456a361c15
public myCustomServiceCustomProviderImpl() {
}
// End of user code
```

#### Contrôle d'isolation des données

Une vulnérabilité fréquente des applications Web consiste à faire confiance aux identifiants transmis par le client (URI, paramètres de requête ou corps de requête) sans vérifier que la ressource demandée appartient bien au périmètre de données de l'utilisateur connecté. Ce type de faille est connu sous le nom d'IDOR (Insecure Direct Object Reference) ou plus généralement BOLA (Broken Object Level Authorization) pour les API REST. 

Un scénario typique est le suivant : un utilisateur authentifié consulte la liste de ses contrats et ouvre le contrat n°2358478 via l'URL "*/contracts/2358478*". S'il modifie manuellement cette URL en "*/contracts/2358479*" et que le serveur se contente d'effectuer une recherche par identifiant ("*findById(2358479)*"), il peut, avec un peu de chance, accéder au contrat d'un autre utilisateur. Il ne s'agit pas d'un problème de droits fonctionnels (l'utilisateur est correctement authentifié et possède bien le droit de consulter ses contrats) mais d'un défaut de cloisonnement des données qui permet de sortir du périmètre qui lui est normalement associé.

Dans **Pacman**, quatre solutions sont proposées afin de pallier à cette problématique : 

• Utiliser des identifiants de type UUID (Universally Unique Identifier) en lieu et place d'identifiants numériques séquentiels. Contrairement à un identifiant auto-incrémenté, un UUID est pratiquement impossible à deviner ou à énumérer, ce qui réduit considérablement les risques d'accès opportuniste par simple modification d'une URI. Ainsi, une requête du type "*/contrats/2358478*" est beaucoup plus facilement falsifiable qu'une requête utilisant un identifiant tel que "*/contrats/550e8400-e29b-41d4-a716-446655440000*". 

L'utilisation d'UUID constitue donc une première ligne de défense efficace contre les attaques d'énumération d'identifiants (ID Guessing). Toutefois, cette technique ne doit pas être considérée comme un mécanisme de contrôle d'accès. Si un UUID est divulgué ou intercepté, un utilisateur malveillant pourrait toujours tenter de l'utiliser pour accéder à une ressource qui ne lui appartient pas. Les vérifications de cohérence entre la ressource demandée et le périmètre de l'utilisateur demeurent donc indispensables. 

En conséquence, l'utilisation d'UUID doit être envisagée comme une mesure de durcissement complémentaire, venant réduire la surface d'attaque, mais ne se substituant jamais aux mécanismes d'isolation des données et aux contrôles d'autorisation mis en œuvre par l'application.

• Une autre approche consiste à ne plus utiliser directement les méthodes génériques proposées par les repositories Spring Data JPA, telles que "*findById()*", "*findAll()*" ou "*findAllById()*", mais à réécrire systématiquement les requêtes afin d'y intégrer les critères d'isolation des données. Chaque accès à une ressource est alors effectué au moyen d'une requête spécifique incluant les contraintes de sécurité nécessaires, par exemple en ajoutant un filtre sur l'utilisateur connecté, le locataire (tenant), l'organisation ou tout autre critère définissant le périmètre des données accessibles. 

Cette approche offre un niveau de sécurité très élevé, puisqu'il devient impossible de récupérer une ressource sans appliquer explicitement les règles d'isolation. En contrepartie, elle augmente significativement la quantité de code à produire et à maintenir. 

Les méthodes génériques des repositories ne peuvent plus être utilisées, ce qui conduit à réécrire un grand nombre de requêtes, parfois très proches les unes des autres. Cette solution est particulièrement adaptée aux applications manipulant des données sensibles ou exposées sur Internet, mais elle nécessite une discipline de développement rigoureuse pour imposer systématiquement ces règles d'accès.

❗ Attention cependant, dans une architecture REST stateless, il est tentant d'utiliser directement les informations contenues dans le mécanisme d'authentification (JWT, jeton OAuth2, SSO, etc.) pour appliquer les règles d'isolation des données. Cette approche présente toutefois une limite importante : les informations portées par le jeton ne correspondent généralement pas aux identifiants métier utilisés par l'application.

Avant de pouvoir filtrer les données, il est donc souvent nécessaire d'établir une correspondance entre l'identité authentifiée et le périmètre métier réellement autorisé. Cette opération peut nécessiter une ou plusieurs consultations de la base de données ou d'un service externe afin de déterminer les informations d'isolation pertinentes, ce qui est particulièrement coûteux.

• Une solution permettant de conserver une architecture REST stateless tout en simplifiant les contrôles d'isolation consiste à introduire un jeton interne dédié exclusivement à l'isolation des données. Après authentification de l'utilisateur (SSO, OAuth2, OpenID Connect, etc.), l'application détermine une seule fois le périmètre de données autorisé (identifiants internes, tenant, organisation, établissements, ou tout autre élément nécessaire aux contrôles de cohérence) puis génère un jeton interne signé contenant ces informations. Ce jeton est ensuite transmis par le client à chaque appel REST, en complément ou indépendamment du jeton d'authentification. 

Chaque requête dispose ainsi immédiatement des informations nécessaires à l'application des règles d'isolation, sans nécessiter de consultation systématique de la base de données pour reconstruire le contexte. Cette approche permet de conserver les bénéfices d'une architecture stateless tout en découplant les mécanismes d'authentification des mécanismes d'isolation des données. Elle impose en revanche de garantir l'intégrité, l'authenticité et, si nécessaire, la durée de validité de ce jeton interne afin d'éviter toute falsification ou utilisation au-delà de son périmètre temporel.

**Pacman** propose ce type de solution si la rubrique "*API-REST : Contrôle d'isolation des données (jwt)*" est cochée. Son fonctionnement est expliqué dans le paragraphe suivant (car fortement lié avec la seconde solution proposée aussi par **Pacman**).

• **Pacman** propose donc deux solutions de génération permettant de renforcer automatiquement ce cloisonnement des données. Lorsqu'elle est activée (une des deux options), le générateur ne considère plus l'identifiant reçu comme une information suffisante pour accéder à une ressource. Toutes les opérations d'accès aux données (consultation, modification, suppression, etc.) sont générées de manière à vérifier que l'objet recherché appartient bien au contexte de l'utilisateur connecté. 

Lorsque cette relation de rattachement peut être déduite du modèle (par exemple un contrat rattaché à un client, lui-même associé à l'utilisateur), les requêtes générées sont automatiquement filtrées afin que seules les données appartenant au périmètre de l'utilisateur puissent être retournées. Ainsi, une tentative de modification d'identifiant dans une URI ne permet plus d'accéder à une ressource étrangère, même si son identifiant est connu ou deviné.

Cette protection est volontairement distincte de la gestion des autorisations métier. Les rôles, profils, habilitations ou permissions définissent ce qu'un utilisateur est autorisé à faire (consulter, créer, modifier ou supprimer un type de ressource). L'isolation des données, quant à elle, garantit que les ressources manipulées appartiennent bien au périmètre de cet utilisateur. Ces deux mécanismes sont complémentaires : une application peut parfaitement vérifier les rôles tout en restant vulnérable aux attaques par modification d'identifiant si elle ne contrôle pas également la cohérence des données accédées.

Pour activer cette option il est nécessaire de cocher la case "*Contrôle d'isolation des données (ctx)*" ou "*Contrôle d'isolation des données (jwt)*" au niveau de l'onglet "**Autre**" du formulaire de création du projet. Cette option peut aussi être retrouvée au niveau du fichier de configuration **Pacman** (*Project.properties*) :  

```properties
# Flag indiquant si le projet ajoute un contrôle sur les paramètres rest
project.params.control.enabled = none
```

Par défaut, la valeur de cette propriété est positionnée sur "*none*". Si la case "*Contrôle d'isolation des données (ctx)*" a été cochée, la valeur est alors positionnée sur "*sfull*" et sur "*sless*" dans le cas ou la case "*Contrôle d'isolation des données (jwt)*" a été cochée. En effet, "*Contrôle d'isolation des données (jwt)*" permet de gérer le contrôle avec des services de type "*StateFull*" et "*Contrôle d'isolation des données (ctx)*" fonctionnera avec des services de type "*StateLess*". Si à première vue, il semble nettement préférable de partir sur la solution "*StateLess*", bien lire l'ensemble des paragraphes suivants, préfixés par un point d'exclamation : 

❗ Attention : Le mécanisme de jeton de contexte d'isolation repose sur la génération d'un jeton signé garantissant l'intégrité des informations de contexte transportées entre le frontend et le backend. Pour cette raison, il nécessite que le composant émetteur du jeton soit un **composant de confiance** disposant des éléments cryptographiques permettant sa signature.

❗ Ce mécanisme est donc adapté aux architectures dans lesquelles le frontend s'exécute dans un environnement maîtrisé par l'organisation, par exemple une application serveur Java (Spring MVC, JSF, Thymeleaf...) ou un composant intermédiaire de type BFF (Backend For Frontend). Dans ces architectures, le frontend peut construire ou faire évoluer le contexte d'isolation, signer le jeton correspondant, puis le transmettre au backend qui vérifie son intégrité et reconstruit le contexte associé.

❗ En revanche, ce mécanisme ne peut pas être utilisé directement par une application frontend exécutée dans le navigateur de l'utilisateur (SPA JavaScript telle que React, Angular ou Vue). Dans une architecture reposant sur OAuth2, OpenID Connect ou un SSO, le jeton d'authentification est créé et signé par un serveur d'authentification (Identity Provider) disposant de la clé privée ou de la clé secrète nécessaire à sa signature. L'application React ne fait que transporter ce jeton entre le navigateur et le backend. Elle ne le crée pas, ne le modifie pas et ne le signe jamais.

❗ Ici, le mécanisme de contexte d'isolation repose, au contraire, sur un jeton dont le contenu est amené à évoluer au fil de la navigation de l'utilisateur. Chaque modification du contexte nécessite donc la génération d'un nouveau jeton signé. Pour garantir l'intégrité de ce nouveau jeton, son émetteur doit impérativement disposer de la clé de signature. Dans ce type d'architecture, les éléments nécessaires à la signature du jeton ne peuvent pas être protégés côté client. Une application exécutée dans le navigateur ne constitue donc pas une autorité de confiance capable de garantir l'intégrité d'un contexte signé. Il est alors préférable de passer par la seconde solution proposée par **Pacman**.

Lorsque une des deux options est activée, l'application maintient un "**contexte d'isolation**" propre à chaque utilisateur. Ce contexte contient les informations nécessaires au contrôle de cohérence des accès (ressources autorisées, périmètres métier ou tout autre élément défini par le développeur). Avant l'exécution d'un service REST sensible, une politique d'isolation est systématiquement invoquée afin de vérifier que la ressource demandée appartient bien au contexte courant. Si aucune politique n'est définie, ou si le contrôle échoue, l'accès est refusé par défaut. **Pacman** applique ainsi le principe de sécurité **"Default Deny"** : aucune ressource ne peut être accessible par omission d'une règle de contrôle.

Le contenu exact du contexte n'est volontairement pas imposé par le générateur. Chaque application possède en effet sa propre notion de périmètre : utilisateur connecté, organisation, établissement, société, tenant, dossier, mandat ou toute autre information métier. Pacman ne cherche donc pas à déduire ces règles à partir de la modélisation. Il fournit uniquement l'infrastructure nécessaire et impose qu'une politique d'isolation soit systématiquement consultée avant tout accès aux données.

Le développeur reste libre de définir la stratégie de remplissage et de mise à jour du contexte d'isolation, ainsi que les règles permettant de déterminer si une ressource appartient ou non au périmètre courant. **Pacman** ne cherche pas à implémenter ces règles métier, mais garantit qu'elles ne pourront jamais être oubliées lors de l'implémentation des services REST.

❗ Encore une fois pour rappel, si l'option cochée est "*Contrôle d'isolation des données (ctx)*", ce mécanisme introduit toutefois une caractéristique importante : le backend n'est plus **stateless**. Un état est conservé entre les requêtes afin de mémoriser le contexte d'isolation. Ce choix est assumé, car il permet de centraliser les contrôles de cohérence, d'éviter leur duplication dans chaque service REST et d'offrir un point unique de vérification généré automatiquement. Cette approche est particulièrement adaptée aux applications professionnelles, aux intranets et aux systèmes d'information d'entreprise, où le nombre d'utilisateurs simultanés reste maîtrisé et où les bénéfices en matière de sécurité et de maintenabilité l'emportent largement sur les contraintes liées à la gestion de la session. 

Par exemple, si on ajoute une notion de contrat au niveau de la modalisation : 

<div align="center">
  <img src="images/pcm-model-adv-idor-1.png" alt="Validation" width="400">
</div>

... et que l'on modélise les services suivants : 

<div align="center">
  <img src="images/pcm-model-adv-idor-2.png" alt="Validation" width="500">
</div>

Pour créer le contexte d'isolation, le développeur se positionne alors sur la (ou les) opération(s) qui retourne(nt) les objets pouvant servir à la constitution de ce contexte. Dans cet exemple, il pourrait avoir besoin de l'utilisteur et de la liste des contrats. Ainsi il est possible de vérifier que la liste des contrats appartient bien à l'utilisteur et qu'un contrat spécifique appartient bien à la liste des contrats pour cet utilisateur. 

Il suffit alors au développeur de marquer les opérations "*detailPersonne*" et "*listeContrats*" avec la métadonnée "*DATA_ISOLATION_CONTEXT*".

Si c'est l'option "*Contrôle d'isolation des données (ctx)*" qui a été cochée, à la génération de la couche SOA, pour chaque opération (service) faisant partie du contexte d'isolation, une méthode supplémentaire est alors créée, permettant de mettre à jour ce contexte : 

```java
private ResponseEntity<PersonneXtoImpl> detailPersonneApplyDataIsolation(
    ResponseEntity<PersonneXtoImpl> response) {
    DemoDataIsolationContextHolder.getContext().setPersonneIdFromXto(response.getBody());
    return response;
}
...
private ResponseEntity<List<ContratXtoImpl>> listeContratsApplyDataIsolation(
    ResponseEntity<List<ContratXtoImpl>> response) {
    DemoDataIsolationContextHolder.getContext().setContratsIdFromXto(response.getBody());
    return response;
}
```

Quelle que soit l'option cochée, une classe "***[Nom de l'application]DataIsolationContext***" est créée au niveau du package racine pour les différents contrôleurs REST ("*[Package racine].app.adapters.controllers*"). Cette classe prend en paramètres les différents objets XTO (ou primitives) en sortie des contrôleurs et stocke uniquement les identifiants. Dans le cadre de cet exemple, le code de la classe est le suivant :

```java
public class DemoDataIsolationContext {

   private Long personneId;
   private List<Long> contratsId;

   public Long getPersonneIdFromXto() {
      return this.personneId;
   }
   
   public void setPersonneIdFromXto(final PersonneXtoImpl personne) {
      this.personneId = personne.getPersonne_id(); 
   }
   
   public List<Long> getContratsIdFromXto() {
      return this.contratsId;
   }
   
   public void setContratsIdFromXto(final List<ContratXtoImpl> contrats) {
      this.contratsId = contrats.stream().map(ContratXtoImpl::getContrat_id).toList();
   }
}
```

Au même niveau une classe "***[Nom de l'application]DataIsolationContextHolder***" est aussi créée, classe permettant de gérer la mise en session et la récupération du contexte à partir de la session. Si l'option "*Contrôle d'isolation des données (jwt)*" a été cochée, cette classe est alors mise en relation avec une classe de filtre ("***[Nom de l'application]FilterIsolationContext***") qui permet de décoder et mettre à disposition le jeton jwt pour le "*holder*". **Dans tous les cas**, c'est cette classe qui est manipulée par le code vu précédemment au niveau des contrôleurs. 

Si "*Contrôle d'isolation des données (ctx)*" a été cochée et que l'on revient sur ces contrôleurs, on peut voir que la méthode pour le service a été légèrement modifiée et le corps de l'appel est maintenant encapsulé dans des méthodes de type : "*..ApplyDataIsolation([...]*)" : 

```java
public ResponseEntity<PersonneXtoImpl> detailPersonne(@PathVariable(name = "id"
    , required = true) Long idPersonne) {
    ...
    return detailPersonneApplyDataIsolation(
        this.personnes.detailPersonne(idPersonne)
            .map(o -> responseBuilder.body(PersonneMapper.toXto(o)))
            .orElseThrow(() -> new DemoNotFoundException(404, "Personne non trouvée")));
}
...
public ResponseEntity<List<ContratXtoImpl>> listeContrats(@PathVariable(name = "idPersonne"
    , required = true) Long idPersonne) {
    ...
    return listeContratsApplyDataIsolation(
        responseBuilder.body(this.contrats.listeContrats(idPersonne).stream()
		.map(o -> ContratMapper.toXto(o)).collect(Collectors.toList())));
}
```
Ainsi, juste avant de retourner le résultat de l'opération, ce dernier est stocké (les identifiants uniquement) au niveau du contexte d'isolation. Dans le cas ou c'est l'option "*Contrôle d'isolation des données (jwt)*" qui a été choisie, il n'y a pas de code supplémentaire à ce niveau.

❗ Bien faire attention à la mise à jour du contexte et à sa réinitialisation. Par exemple si un nouveau contrat est enregistré, il est alors nécessaire de récupérer la nouvelle liste des contrats et de l'insérer dans le contexte d'isolation. Pareillement, au changement d'utilisateur, il est nécessaire de vider entièrement le contexte. Ceci se fait simplement au niveau des balises de type "*user code*" au niveau des contrôleurs, en appelant le holder du contexte d'isolation : "*DemoDataIsolationContextHolder.getContext()...*". Dans le cas de la réinitialisation par exemple, le code est simplement le suivant : "*DemoDataIsolationContextHolder.getContext().clearContext()*"

Enfin, pour chaque opération concernée, **Pacman** génère par défaut un code de contrôle au niveau des balises de type "*user code*". Tant que ce code n'a pas été supprimé ou remplacé par une implémentation spécifique, une exception de type "***[Nom de l'application]DataAccessViolationException***" est systématiquement levée. Ce mécanisme garantit qu'aucun accès aux données ne peut être mis en œuvre sans qu'une règle explicite d'isolation ou de contrôle de cohérence n'ait été définie par le développeur. Encore une fois, **Pacman** ne cherche pas à imposer la règle de sécurité à appliquer, mais garantit qu'aucun accès ne peut être oublié lors du développement.

Ainsi, si on reprend le code du contrôleur pour l'obtention de la liste des contrats (ici le code complet avec les balises "*user code*") : 

```java
public ResponseEntity<List<ContratXtoImpl>> listeContrats( @PathVariable(name = "idPersonne", required = true) Long idPersonne) {

    ResponseEntity.BodyBuilder responseBuilder = ResponseEntity.status(200);

    // Start of user code 4acdc1580f6a74b08172b198e0e11aba

    DemoDataIsolationUserCode.required();

    // End of user code

    return listeContratsApplyDataIsolation(responseBuilder.body(this.contrats.listeContrats(idPersonne)
   .stream().map(o -> ContratMapper.toXto(o)).collect(Collectors.toList())));
}
```

❗ L'appel à la classe utilitaire "*DemoDataIsolationUserCode.required()*" est juste un palliatif qui permet de lever l'exception sans avoir d'erreur de compilation au niveau de l'IDE (code non atteignable).

Lorsqu'une ressource demandée ne fait pas partie du périmètre de données autorisé pour le contexte courant, l'application doit donc lever une exception de violation d'isolation des données. Cette exception ne traduit ni un problème d'authentification, ni un défaut d'autorisation métier, mais la détection d'une tentative d'accès à une ressource extérieure au périmètre autorisé. Par défaut, **Pacman** retourne le code HTTP 404 (Not Found) afin de ne pas révéler l'existence de la ressource sollicitée. Cette stratégie limite les attaques par énumération d'identifiants en empêchant un utilisateur malveillant de distinguer une ressource inexistante d'une ressource existante mais inaccessible. 

Cependant, les informations détaillées relatives à la violation (identité de l'utilisateur, ressource demandée, identifiant sollicité, etc.) devraient, en revanche, être consignées dans les journaux techniques de l'application afin de faciliter les opérations d'audit et d'investigation.

Toujours en reprenant le même code de récupération de la liste des contrats, le développeur peut alors remplacer le code par défaut par son propre code de vérification des données, comme par exemple :  

```java
// Start of user code 4acdc1580f6a74b08172b198e0e11aba

if (DemoDataIsolationContextHolder.getContext().getPersonneIdFromXto() != idPersonne) {
    throw new DemoDataAccessViolationException(404, "Impossible d'atteindre la ressource");
}

// End of user code
```

❗ Ce code est le même, quelle que soit l'option choisie pour le contrôle des données.

#### Audit des services et de l'authentification

Afin d'assurer la traçabilité des appels aux différents services REST, un mécanisme d'audit transversal est mis en place au niveau de l'application (si les options ont été cochées au niveau de l'onglet "**Autre**" du formulaire de création pour le projet). 

Comme expliqué précédemment au niveau du paragraphe concernant les fichiers de configuration, la journalisation est centralisée dans un filtre HTTP unique, appliqué à l'ensemble des API REST, ceci afin d'éviter de disperser du code d'audit dans chaque contrôleur ou service.

Par défaut, la journalisation d'audit utilise un logger dédié "*API_AUDIT*", séparé des logs techniques de l'application, et est écrite dans un fichier "*audit_api.log*". Son activation est contrôlée par la propriété "*logging.api.audit.enabled*" (fichier "*application.properties*"), permettant d'activer ou de désactiver globalement cette fonctionnalité sans modifier le code des services.

A titre indicatif la partie de code principale de ce filtre est la suivante : 

```java
@Override
protected void doFilterInternal(HttpServletRequest request
        , HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

    long start = System.currentTimeMillis();

    try {

        filterChain.doFilter(request, response);

    } finally {

        if (!auditEnabled) 
           return;

        long duration = System.currentTimeMillis() - start;
        String method = request.getMethod();
        String uri = request.getRequestURI();
        int status = response.getStatus();
        String login = getLogin();
        String result = status >= 200 && status < 400 ? "OK" : "NOK";

        LOGGER.info("{} | {} | {} | {} | {} | {} ms", 
           method, uri, login, status, result, duration);
    }
}
```

Pour chaque requête, ce filtre enregistre notamment la méthode HTTP, l'URI appelée, l'identité de l'appelant, le code de réponse, le résultat de l'appel (OK ou NOK) ainsi que sa durée d'exécution. L'identité de l'appelant est récupérée directement depuis le SecurityContext de Spring Security : lorsque l'API est protégée par JWT, Spring Security valide automatiquement le jeton et renseigne l'Authentication utilisée par le filtre, sans que celui-ci ait à décoder le JWT lui-même. Le code de récupération de l'identité appelante est le suivant : 

```java
private String getLogin() {
   Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
   if (authentication == null || !authentication.isAuthenticated()) {
      return "ANONYMOUS";
   }
   return authentication.getName();
}
```

❗ L'application reste stateless, il faut bien comprendre que le jeton JWT n'est pas stocké dans une session côté serveur. À chaque requête, Spring Security extrait automatiquement le jeton Bearer de l'en-tête "*Authorization*", le valide via le "*JwtDecoder*", puis construit l'objet Authentication correspondant et le place temporairement dans le "*SecurityContext*" pour la durée du traitement de la requête. Le filtre d'audit peut ainsi récupérer l'identité de l'appelant via "*"SecurityContextHolder*", sans avoir à décoder ou gérer lui-même le JWT.

Si la demande d'audit pour les authentifications a également été demandée lors de la création du projet, un second filtre est alors généré. Ce filtre d'audit est positionné au niveau du mécanisme d'authentification afin de tracer le résultat de chaque tentative de connexion. Il s'appuie sur les événements générés par Spring Security pour distinguer automatiquement une authentification réussie d'une authentification échouée : 
- lorsqu'une authentification aboutit, l'événement de succès déclenche l'enregistrement dans le fichier de log du login utilisé ainsi que de la date et de l'heure de connexion.

- lorsqu'elle échoue, l'événement d’échec permet d'enregistrer le login fourni, la date et l'heure ainsi que le motif ou le type d’erreur rencontré. 
 
Le filtre n'a donc pas à déterminer lui-même si le mot de passe est correct : il intervient après le traitement de l'authentification et exploite le résultat communiqué par Spring Security pour produire la trace d'audit correspondante. 

```java
@EventListener
public void onAuthenticationSuccess(AuthenticationSuccessEvent event) {

   if (!auditEnabled)
      return;

   String login = event.getAuthentication().getName();
   LOGGER.info("OK | login={} ", login);
}

@EventListener
public void onAuthenticationFailure(AbstractAuthenticationFailureEvent event) {

   if (!auditEnabled)
      return;

   String login = event.getAuthentication().getName();
   String error = event.getException().getClass().getSimpleName();
   LOGGER.info("NOK | login={} | erreur={}", login, error);
}
```

### ✔️ Validation de la modélisation
---
Bien que vu précédemment, un chapitre est toutefois consacré exclusivement à ce "générateur". Comme précité, la validation de la modélisation est automatiquement lancée avant chaque demande de génération pour la couche de persistance, la couche de service ou encore la création des scripts SQL.

❗ La validation d'un modèle n'est pas exhaustive. Il ne fait pas partie des objectifs des générateurs de guider le développeur dans les moindres détails de sa modélisation. Une telle démarche serait en effet extrêmement chronophage pour le développeur des générateurs, compte tenu de la diversité des cas possibles. Toutefois, un certain nombre de contrôles sont mis en place afin d'éviter des erreurs élémentaires et de limiter les pertes de t     emps liées à l'analyse de générations incomplètes ou incorrectes.

Par conséquent, le fait qu'un modèle passe la phase de validation ne signifie pas nécessairement qu'il est valide à 100 %. 

• Si aucune erreur n'est détectée, le générateur est alors activé et la génération est effectuée.
• En cas d'erreur, une fenêtre est affichée et la poursuite de la génération est stoppée.

<div align="center">
  <img src="images/pcm-gen-validation-1.png" alt="Validation" width="500">
</div>

• Il est alors possible de visualiser le rapport au niveau de la vue de validation (Rapport de validation). Cette vue permet de cibler l'objet en cause, d'afficher la ou les erreur(s) rencontrée(s) et de proposer une solution pour le contournement de chaque erreur.

  Cette vue permet de trier les différentes colonnes (cliquer au niveau du libellé de la colonne pour modifier l'ordre de tri) et de filtrer les données grâce aux quatre critères : 
  
  - Filtrer par règle
  - Filtrer par objet 
  - Filtrer par erreur
  - Filtrer par solution potentielle
 
  En se positionnant sur une ligne, il est alors possible de se positionner directement sur l'élément au niveau de la représentation associée au diagramme et ainsi d'effectuer rapidement la modification demandée.

<div align="center">
  <img src="images/pcm-gen-validation-2.png" alt="Validation">
</div>

❗ Il est parfois possible, en voulant se positionner directement sur l'élément, que l'utilisateur soit confronté au message suivant :   

<div align="center">
  <img src="images/pcm-gen-validation-3.png" alt="Validation" width="600">
</div>

Comme indiqué, ce message signifie que la représentation n'existe pas (elle n'a pas encore été créée). Il est donc nécessaire pour l'utilisateur de créer manuellement ladite représentation, puis de sélectionner à nouveau la ligne incriminée. La représentation sera alors automatiquement chargée et l'élément du diagramme sera sélectionné. 

• Il est aussi possible de lancer directement la vérification du modèle qui se soldera obligatoirement par l'affichage d'une fenêtre indiquant soit la présence d'erreur(s) de modélisation, soit la bonne prise en compte du modèle.

❗ Il est à noter que, par défaut, la validation vérifie systématiquement la présence d'éventuels mots-clés Java susceptibles de perturber la génération du code. Lorsqu'un tel cas est détecté, une erreur de validation est systématiquement signalée.

Toutefois, il peut arriver que le développeur ne maîtrise pas entièrement la modélisation, notamment lors de l'intégration d'une API externe à partir de l'import d’un fichier Swagger. Par exemple, un mot-clé Java peut être utilisé comme valeur d'une énumération alors qu'il est impossible de modifier le modèle, car la valeur explicite du littéral est attendue par l'API externe.

Dans ce cas, il est toujours possible de désactiver la validation des mots-clés Java en positionnant la propriété "*project.validation.jkw.enabled*" à "*false*", propriété présente dans le fichier de configuration "*project.properties*".

```properties
# Interdiction des mots-clés java dans la modélisation
project.validation.jkw.enabled = false
```

### 📦 Déploiement de l'application

Pour déployer l'application, modifier les numéros de version au niveau des fichier "*pom.xml*", ouvrir une fenêtre de commande (cmd ou power shell, etc...) et se positionner à la racine du projet (un **dir** (ou **ls-al**) doit renvoyer l'ensemble des sous-projets). 

```bash
07/11/2025  15:00    <DIR>          .
07/11/2025  15:00    <DIR>          ..
07/11/2025  15:00               384 .project
07/11/2025  15:00    <DIR>          .settings
07/11/2025  15:00    <DIR>          demo-domain
07/11/2025  15:00    <DIR>          demo-model
07/11/2025  15:00    <DIR>          demo-server
07/11/2025  15:00             7 514 pom.xml
               2 fichier(s)            7 898 octets
               6 Rép(s)  350 891 282 432 octets libres
```
Pour un build complet de l'application tapper la commande suivante :  

```bash
mvn clean package -P integration
```
Une fois le processus de compilation effectué, l'utilisateur doit alors avoir un récapitulatif du type : 
```bash
[INFO] ------------------------------------------------------------------------
[INFO] Reactor Summary for cali 0.0.1-SNAPSHOT:
[INFO]
[INFO] cali ............................................... SUCCESS [  1.221 s]
[INFO] demo-domain ........................................ SUCCESS [ 11.353 s]
[INFO] demo-server ........................................ SUCCESS [  6.475 s]
[INFO] demo-model ......................................... SUCCESS [  0.142 s]
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
[INFO] Total time:  19.309 s
[INFO] Finished at: 2025-11-07T15:03:39+01:00
[INFO] ------------------------------------------------------------------------
```

Il est alors possible de récupérer l'exécutable au niveau du répertoire "*/target*" du sous-projet "***[nom de l'application]-server***". Dans le cas de notre application exemple, le fichier est appelé : **demo-server-0.0.1-SNAPSHOT.jar**. 

Renommer le fichier si besoin, le positionner sur la machine de production et lancer l'application simplement avec la ligne de commande suivante (ne pas oublier que par défaut, le serveur est lancé sur le port 80, par ailleurs dans le cadre de ce document le profil est toujours sous "**dev**") : 

```bash
java -jar demo-server-0.0.1-SNAPSHOT.jar
```

Voici un extrait de ce qui doit être obtenu au niveau de la console : 

```bash
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

 :: Spring Boot ::                (v3.4.1)

2025-11-07 22:11:52 - fr.demo.DemoBootstrap - Starting DemoBootstrap using Java 21.0.1 with PID 17036
(C:\Travail\runtime-EclipseApplication-back\demo\demo-server\target\demo-server-0.0.1-SNAPSHOT.jar started by
patrice.garaud in C:\Travail\runtime-EclipseApplication-back\demo\demo-server\target)
2025-11-07 22:11:52 - fr.demo.DemoBootstrap - The following 1 profile is active: "dev"
2025-11-07 22:11:54 - o.s.d.r.c.RepositoryConfigurationDelegate - Bootstrapping Spring Data JPA repositories 
2025-11-07 22:11:59 - o.a.c.c.C.[Tomcat-1].[localhost].[/] - Initializing Spring embedded
WebApplicationContext
[.......]
2025-11-07 22:11:59 - o.s.b.w.s.c.ServletWebServerApplicationContext - Root WebApplicationContext: initialization completed in 89 ms
2025-11-07 22:11:59 - o.s.b.a.e.web.EndpointLinksResolver - Exposing 2 endpoints beneath base path '/actuator'
2025-11-07 22:11:59 - o.s.w.s.m.m.a.RequestMappingHandlerMapping - 1 mappings in 'requestMappingHandlerMapping'
2025-11-07 22:11:59 - o.s.w.s.h.SimpleUrlHandlerMapping - Patterns [/webjars/**, /**,
/swagger-ui*/*swagger-initializer.js, /swagger-ui*/**] in 'resourceHandlerMapping'
2025-11-07 22:11:59 - o.s.w.s.m.m.a.RequestMappingHandlerAdapter - ControllerAdvice beans: 0 @ModelAttribute,
0 @InitBinder, 1 RequestBodyAdvice, 1 ResponseBodyAdvice
2025-11-07 22:11:59 - o.s.b.w.e.tomcat.TomcatWebServer - Tomcat started on port 8080 (http) with context path
'/'
2025-11-07 22:11:59 - fr.demo.DemoBootstrap - Started DemoBootstrap in 7.121 seconds (process running for
7.66)
```

Pour un build des tests fonctionnels de la couche métier, tapper la commande suivante : 

```bash
mvn clean package -P tests-fonctionnels
```

❗ Il est à notter que dans le cas des tests fonctionnels le build passe par un phase intermédiaire qui crée un fichier "*.jar*" supplémentaire. Celui à utiliser est donc toujours le fichier suivant : "***[Nom de l'application]-[Version]-tests-fonctionnels.jar***" et non : "***[Nom de l'application]-[Version]-tests.jar***".

Par ailleurs, l'activation du profil Maven "*tests-fonctionnels*" à l'aide de la commande "*mvn clean package -P tests-fonctionnels*" déclenche la compilation du module domaine, la création de ce JAR exécutable autonome, mais aussi la génération d'une archive au format "*.zip*" regroupant tous les éléments nécessaires à l'exécution des tests fonctionnels, à savoir : 

- Le JAR.
- Les scénarios Karate.
- Les fichiers de données.
- Le script de lancement. 
 
Cette archive est produite automatiquement dans le répertoire "*/target*" du projet "*[Nom de l'application]-domain*" et constitue le livrable à transmettre aux testeurs.


## 📁 Cas projet client 

Deux possibilités de création de client sont offertes par **Pacman**. La création d'un client en SpringBoot et la création d'un client en React. Il faut bien distinguer la différence de positionnement entre ces deux frameworks car le processus de génération est complètement différent entre les deux languages.

- Le client SpringBoot est à utiliser pour créer un client à partir d'une librairie externe (fournisseur externe avec fichier Swagger), c'est à dire d'une api non préalablement générée par la modélisation de **Pacman**. La librairie générée peut alors être utilisée, soit directement au niveau de l'api modélisée (service appelant un service), soit au niveau d'un front Java.

- Le client React, quant à lui, est à utiliser pour créer un client à partir d'une modélisation de type  "*serveur*" par **Pacman** (un fichier de modélisation de type "**.soa"**). Il est à intégrer dans un front qui a été lui  même été modélisé par le générateur **Pacman** (voir le générateur pacman-front).

## 📁 Cas projet client (SpringBoot)

### WebClient

Pendant longtemps, le client HTTP de référence dans l'écosystème Spring a été RestTemplate, introduit pour simplifier les appels REST depuis une application Spring Boot. Il a été largement utilisé car il proposait une API simple, bloquante et proche des modèles de programmation classiques. 

Cependant, avec l'arrivée de Spring 5 et du paradigme réactif, RestTemplate a été marqué comme obsolète et ne bénéficie plus d'évolutions. Son fonctionnement bloquant le rend peu adapté aux architectures modernes, souvent distribuées et fortement concurrentes. Pour répondre à ces besoins, Spring a introduit WebClient, un client HTTP non bloquant, réactif et beaucoup plus flexible : il permet de gérer aussi bien des appels simples que des flux de données continus, tout en offrant un support natif pour l'asynchrone et une meilleure intégration avec Spring WebFlux. 

WebClient est aujourd'hui l'outil recommandé pour les appels REST dans Spring Boot, car il prépare les applications à la scalabilité et aux contraintes de performance actuelles.

### Récupération du fichier Swagger

Le fichier Swagger est à récupérer auprès du fournisseur externe de service, il est au format *Json* ou *Yaml* (**Pacman** accepte les deux formats) et à positionner sur le disque dans un répertoire au choix du développeur. Il est toutefois conseillé de le stocker au niveau du projet de modélisation afin de centraliser toutes les informations au niveau du projet. 

### Modélisation

Pour modéliser l'ensemble des services, dans l'explorateur de modèles, aller au niveau du projet de modélisation ***[nom de l'application]-model***, se positionner sur le fichier de modélisation des services ***[nom de l'application].soa***, développer l'arborescence du fichier et se positionner dans l'arbre au niveau de l'élément *Components*. Par un clic droit, faire apparaitre le menu de génération *Is Designer/Import Swagger*.

<div align="center">
  <img src="images/pcm-gen-soa-3.png" alt="Génération soa client" width=600>
</div>

A l'aide de la fenêtre de recherche, retrouver le fichier et valider avec le bouton "*Finish*" la demande d'importation du fichier Swagger.  

<div align="center">
  <img src="images/pcm-gen-soa-4.png" alt="Génération soa client" width=600>
</div>

A ce stade le fichier de modélisation "***.soa***" contient maintenant l'ensemble des objets métier (les objets dto) ainsi que les différents services. Il est maintenant nécessaire (si besoin) d'affiner la modélisation en apposant quelques métadonnées.

• Si un ou plusieurs services sont soumis à une authentification préalable (demande de jeton), lire le fichier de modélisation afin de retrouver l'opération liée à l'obtention dudit jeton. Dans le cas de l'api "TheTVDV", il s'agit du service "*Login*". Se positionner au niveau de l'opération et ajouter la métadonnée *@AUTH_TOKEN*. Le corps de l'annotation n'est pas utile ici, dans le cadre de cette fonctionnalité car le générateur se contente simplement de vérifier la présence de l'annotation. Le développeur peut le laisser sans modification ou le supprimer. 
 
❗ Bien vérifier la présence de cette annotation (si elle est nécessaire) car en son absence, toutes les classes de test seront en erreur.

<div align="center">
  <img src="images/pmc-model-soaclient-1.png" alt="Génération soa client" width=600>
</div>

• **Pacman** ne peut connaitre toutes les intentions du fournisseur de services externes. Il est possible que ce dernier ait par exemple, décidé que pour son api, seuls les paramètres renseignés devaient être envoyés. C'est le cas notamment pour le service de recherche de l'api utilisée dans le cadre de ce document. Afin de pallier à cette problématique, il est possible de positionner une métadonnée "*@SKIP_EMPTY_VALUES*" au niveau de l'opération concernée. Le générateur, lors de l'exécution de la requête va alors vérifier à la volée quels sont les paramètres effectivement renseignés.       

<div align="center">
  <img src="images/pmc-model-soaclient-2.png" alt="Génération soa client" width=600>
</div>

• Il est possible que le fournisseur externe de services ait utilisé un ou plusieurs mots-clés Java dans la définition des attributs ou références de son api (c'est la cas notamment dans le cadre "TheTVDB"). Il est alors nécessaire de modifier la modélisation sous peine de ne pas pouvoir compiler et de modifier le nom de l'élément incriminé. Cependant, une modification du nom de l'élément entrainera invariablement un disfonctionnement de l'api. 

Par défaut, l'ensemble des attributs et références sont automatiquement annotés avec ***@JsonPropery*** qui permet de spécifier un nom différent pour la sérialisation. Il est ainsi toujours possible de modifier ce nom manuellement. 

Cependant une métadonnée "*@JSON_NAME*" permet aussi d'indiquer au générateur la demande expresse de modification de nom (positionner la métadonnée et saisir dans le corps de la métadonnée le nom désiré pour la référence ou l'attribut). 

Si la problématique se situe au niveau des paramètres en entrée du service, il suffit alors simplement de modifier la modélisation puisque la modification ne sera prise en compte qu'au niveau local pour la compilation.

### Génération

Dans l'explorateur de modèles, aller au niveau du projet de modélisation ***[nom de l'application]-model***, se positionner sur le fichier de modélisation du métier ***[nom de l'application].soa*** et par un clic droit, faire apparaitre le menu de génération **Pacman** (*Générateurs Cali/Génération du client pour les services*). 

<div align="center">
  <img src="images/pcm-gen-soaclient-1.png" alt="Génération soa client" width=600>
</div>

❗ Attention : noter qu'ici, si il existe bien un projet généré avec la dénomination : "***[Nom de l'application]-domain***", il ne s'agit en aucun cas d'une architecture hexagonale. En effet ce projet contient uniquement les objets sérialisés (XTO) et une dépendance technique avec les annotation Json. Il s'agit plus en l'occurence d'un projet de type "***-common***" mais la dénomination "***-domain***" a été laissée simplement pour homogénéisation des noms de sous-projets (couche métier).

**Au niveau du projet du domaine (couche métier)** : 

• ***[package racine].app.entities.[nom du namespace]*** : Ces packages contiennent l'ensemble des objets métier (***dtos***). Comme il s'agit d'objets sérialisés, on parlera donc d'objet de type "***Xto***" dans le cadre de générateurs **Pacman**.

**Au niveau du projet serveur** : 

•  ***[package racine].app.client.[nom du namespace]*** : Ces packages contiennent l'ensemble des services pour l'ensemble des appels du fournisseur externe. Chaque classe client à la même structure et récupère (par le biais de l'injection Spring) le WebClient (***[Nom de l'application]WebClientHelper***) permettant d'effectuer l'appel. 

Si l'opération nécessite une sécurisation par jeton, alors le paramètre "***final String token***" sera automatiquement ajouté dans la liste des différents paramètres en entrée. Ainsi, pour l'opération de recherche des films et séries, point d'entrée de l'api pour "TheTVDB", le code sera le suivant : 

```java
public GetSearchResultsOutput200XtoImpl getSearchResults(
    final String query, final String q, final String type,
	final Double year, final String company, final String country, 
	final String director, final String language,
	final String primaryType, final String network, final String remote_id, 
	final Double offset, final Double limit, final String token) {

	return clientHelper.getBuilder()
	   .get()
	   .withResponseType(GetSearchResultsOutput200XtoImpl.class)
	   .withUri("/v4/search")
	   .withQueryParams(DemoWebClientMapUtils.mapOf("query", query, "q", q, "type",
	       type, "year", year, "company", company, "country", country, 
	       "director", director, "language", language, "primaryType", primaryType, 
	       "network", network, "remote_id", remote_id, "offset", offset, "limit", limit))
	   .withHeaderToken("Authorization", "Bearer " + token)
	   .withSkiEmptyValues()
	   .execute();
}
```
  
  Les différentes étapes dans la construction de la requête sont les suivantes : 
  
  - "***.get()***" : Il s'agit d'une requête avec le verbe "GET" afin de récupérer une liste de films et séries en fonction de différents critères de recherche.
  
  - "***.withResponseType()***" : On spécifie la classe (l'objet XTO) qui va être retourné par la requête afin que le WebClient puisse le peupler automatiquement avec la réponse du fournisseur externe.
  
  - "***.withUri()***" : On spécifie l'URI pour accéder à la bonne requête. On peut remarquer encore une fois que la version est positionnée à ce niveau ce qui permet d'être plus souple au niveau de la gestion des versions entre les différents services.
  
  - "***.withQueryParams()***" : Ici les différents paramètres en entrée ont été modélisés sous forme de paramètres de requête.

  - "***.withHeaderToken()***" : Comme cette opération nécessite une authentification préalable, on injecte le jeton JWT qui aura été obtenu avec le service d'authentification.
  
  - "***.withSkipEmptyValues()***" : Comme cette opération à une annotation "***@SKIP_EMPTY_VALUES***", la requête précise au WebClient qu'il doit filtrer toutes les données entrantes non saisies (nulles ou vide) et ne pas les injecter dans la demande.
     
  - "***.execute()***" : L'execution de la requête est alors demandée et l'objet "***GetSearchResultsOutput200XtoImpl***" est retourné.
  
•  ***[package racine].app*** (TESTS) : Ce package contient (si l'api est sécurisée) la classe utilitaire de gestion du jeton d'authentification ***[Nom de l'application]TokenTestHelper*** afin de récupérer et de mettre à disposition le jeton JWT pour toutes les opérations sécurisées.

Le code de la classe (très simple) est le suivant : 

```java
@Component
@Import(LoginWebClientImpl.class)
public class DemoTokenTestsHelper {

	private String token;
	private LoginWebClientImpl login;

	@Autowired
	DemoTokenTestsHelper(final LoginWebClientImpl login) {
		this.login = login;
	}
	
	public String getToken() {
	 if (token == null || token.isEmpty()) {
		PostBodyXtoImpl body = null;

		// Initialisation des données en entrée.
		// Start of user code e37f0136aa3ffaf149b351f6a4c948e9
		// End of user code

		PostOutput200XtoImpl output200 = this.login.post(body);

		// Affectation du jeton avec les données en sortie.
		// Start of user code 94a08da1fecbb6e8b46990538c7b50b2

		this.token = null;

		// End of user code
	 }
	 return token;
   }
}
```

Une fois la génération effectuée, il est alors nécessaire pour le développeur de compléter ce code (à l'aide des zones de type "*user code*") afin d'envoyer les données d'authentification et de récupérer le jeton en retour. Dans le cadre de ce document et de l'api "TheTVDB", le code serait alors le suivant (les données d'authentification sont factices) : 
  
```java
// Initialisation des données en entrée.
// Start of user code e37f0136aa3ffaf149b351f6a4c948e9
  
body = new PostBodyXtoImpl();
body.setApikey("78f2v9d7-h8cb-568q-74df-b347487fg70s");
body.setPin("24GHG7LMN");
		    
// End of user code
```
  
La manière dont l'utilisateur désire récupérer les données d'authentification sont laissées à son libre arbitre, il peut les mettre "en dur", dans un coffre-fort électronique, dans le fichier **application.properties** externalisé, etc....
  
Et en retour : 
  
```java
// Affectation du jeton avec les données en sortie.
// Start of user code 94a08da1fecbb6e8b46990538c7b50b2

this.token = output200.getPostOutput200Data_data().getToken();

// End of user code
```
  
•  ***[package racine].app.client.[nom du namespace]*** (TESTS) : Ces packages contiennent l'ensemble des classes de test "**Junit**" qui permettent d'effectuer les appels de chaque opération (requête) vue précedemment. Comme il n'est à ce stade, plus possible de récupérer le code du statut de retour pour la requête (de manière automatique), le test se contente  de vérifier la présence de la réponse pour la requête.  

Voici par exemple le test pour la requête de recherche vue précédemment : 

```java
@Test
void getGetSearchResultsTest() {

      // Start of user code ee13f3b89b027c6b0e254b7b91f6db97
      String query = null;
      String q = null;
      String type = null;
      Double year = null;
      String company = null;
      String country = null;
      String director = null;
      String language = null;
      String primaryType = null;
      String network = null;
      String remote_id = null;
      Double offset = null;
      Double limit = null;
        
      // End of user code

      assertNotNull(client.getSearchResults(query, q, type, year, company
          , country, director, language, primaryType, network, remote_id, offset, limit, tokenHelper.getToken()), "Réponse non valide !");

      // Placer ici les tests supplémentaires (si besoin).
      // Start of user code ee13f3b89b027c6b0e254b7b91f6db97custom tests
      // End of user code
  }
  etc ...
}
```
  
Très simplement on constate la présence de l'ensemble des paramètres en entrée. Il suffit alors de compléter les paramètres avec les valeurs demandées. La requête est prête pour les tests.
  
### Tests

Comme tout test de type "****JUnit**" il suffit simplement au développeur pour vérifier le bon fonctionnement de la requête, de se positionner au niveau de la méthode (opération), de la classe ou encore du/des package(s) et d'effectuer un click droit pour lancer le(s) test(s) Junit. 

<div align="center">
  <img src="images/pcm-test-soaclient-1.png" alt="Tests soa client" width=600>
</div>

A partir du momment ou le profil SpringBoot est toujours positionné à "***dev***" au niveau du fichier "***application.properties***", toute requête va automatiquement être tracée et affichée dans la console Eclipse. Pour rappel le fichier à les valeurs suivantes dans le cadre de cet exemple : 

```properties
# Adresse racine utilisée pour toutes les requêtes HTTP du client REST.
demo.api.base-url=https://api4.thetvdb.com
# Timeout de connexion TCP (en millisecondes).
demo.api.connection-timeout-ms=5000
# Timeout de réponse HTTP (en millisecondes).
demo.api.response-timeout-ms=10000
# Profil Spring actif. Ici, on active le profil 'dev'.
spring.profiles.active=dev
```

Voici à titre indicatif les logs affichés pour cette requête de recherche : 

```properties
[ 10:00:24] [main] INFO  fr.demo.app.DemoWebClientConfigImpl - WebClient >> POST https://api4.thetvdb.com/v4/login
[ 10:00:25] [reactor-http-nio-2] INFO  fr.demo.app.DemoWebClientConfigImpl - 
================= WebClient Reponse =================
Statut : 200 200 OK
======================================================

En-tête(s) :
  Content-Type: application/json; charset=UTF-8
  Content-Length: 1152
  Connection: keep-alive
  Date: Tue, 02 Sep 2025 07:59:25 GMT
  Vary: Origin, Accept-Encoding
  X-Cache: Miss from cloudfront
  Via: 1.1 a0bc907aac33bdff3d75027420967ef6.cloudfront.net (CloudFront)
  X-Amz-Cf-Pop: CDG52-P3
  X-Amz-Cf-Id: RUYkOGl4moBWYb3HN92vn2p2ykiVuJEltokn1rgl94Oh4skcZw4DVw==
======================================================

Body (JSON sous forme de table):
  STATUS -> "success"
  data:
    TOKEN -> "eyJhbGciOiJSUzI1NiIsIn[...]ewHcyRsHWbX_amywsr-RVknxc4UQRis"
======================================================
```

Comme la requête est soumise à authentification préalable, et qu'aucun jeton n'a encore été stocké, la requête de demande d'authentification est alors envoyée et le jeton est retourné. Une fois le jeton récupéré, il est alors possible d'effectuer la requête de recherche et d'obtenir en retour le résultat demandé.

❗ Noter que même si le tests ***JUnit*** est en erreur, dans tous les cas la trace complète est affichée sur la console puisque la lecture et le log des informations sont effectués avant le peuplement de l'objet de retour. Il pourrait ainsi être possible d'avoir l'ensemble de la trace mais d'avoir un problème technique lors du peuplement de l'objet métier. Pour cette simple raison, toujours se reporter au niveau du résultat pour le test ***JUnit** et non simplement aux logs.

```properties
[ 10:00:25] [main] INFO  fr.demo.app.DemoWebClientConfigImpl - WebClient >> GET https://api4.thetvdb.com/v4/search?query=stargate
[ 10:00:26] [reactor-http-nio-2] INFO  fr.demo.app.DemoWebClientConfigImpl - 
================= WebClient Reponse =================
Statut : 200 200 OK
======================================================

En-tête(s) :
  Content-Type: application/json; charset=UTF-8
  Transfer-Encoding: chunked
  Connection: keep-alive
  Date: Tue, 02 Sep 2025 07:59:25 GMT
  Vary: Origin, Accept-Encoding
  X-Cache: Miss from cloudfront
  Via: 1.1 a0bc907aac33bdff3d75027420967ef6.cloudfront.net (CloudFront)
  X-Amz-Cf-Pop: CDG52-P3
  X-Amz-Cf-Id: SCpJNE5GTFKsv7vfsQrP1i4F-3LzQ6h4-P55FY_phimeek3JQRTrvA==
======================================================

Body (JSON sous forme de table):
  STATUS -> "success"
  data:

    ===============
    Occurrence #1
    ===============

        OBJECTID -> "movie-1292"
        COUNTRY -> "usa"
        DIRECTOR -> "Roland Emmerich"
        EXTENDED_TITLE -> "Stargate (1994)"
        genres:

          ===============
          Occurrence #1
          ===============

            "Action"

          ===============
          Occurrence #2
          ===============

            "Adventure"

          ===============
          Occurrence #3
          ===============

            "Science Fiction"
        studios:

          ===============
          Occurrence #1
          ===============

            "StudioCanal"
        ID -> "movie-1292"
        IMAGE_URL -> "https://artworks.thetvdb.com/banners/v4/movie/1292/posters/68582b085ba89.jpg"
        NAME -> "Stargate"
        FIRST_AIR_TIME -> "1994-10-27"
        OVERVIEW -> "An interstellar teleportation device, found in Egypt, leads to a planet with humans resembling ancient Egyptians who worship the god Ra."
        PRIMARY_LANGUAGE -> "eng"
        PRIMARY_TYPE -> "movie"
        STATUS -> "Released"
        TYPE -> "movie"
        TVDB_ID -> "1292"
        YEAR -> "1994"
        SLUG -> "stargate"
        etc...
```

### Déploiement

Le déploiement de l'application s'effectue de manière très simple à l'aide de Maven.

- Modifier les numéros de version ou niveau des fichier "*pom.xml*".

- Se positionner à la racine du projet "***[Nom de l'application]***" et ouvrir une ligne de commande.

- Pour un build complet de l'application tapper la commande suivante : 

    ```bash
    mvn clean package
    ```

## 📁 Cas projet client (React)

### Axios

Axios est une bibliothèque JavaScript et TypeScript qui permet de réaliser facilement des requêtes HTTP depuis le navigateur ou Node.js. Elle simplifie l'envoi et la réception de données, notamment au format JSON, et offre des fonctionnalités avancées comme la gestion des en-têtes, des paramètres de requête, des délais d'attente, et l'annulation de requêtes. 

Axios supporte les promesses, ce qui permet d'écrire un code asynchrone clair et lisible, et propose des intercepteurs pour transformer ou traiter les requêtes et réponses avant leur utilisation. Elle est particulièrement appréciée dans les projets TypeScript pour sa simplicité d'usage et sa compatibilité à la fois côté client et côté serveur (si full React).

Dans le cadre des générateurs **Pacman**, Axios est incluse comme bibliothèque de base, ce qui permet aux projets générés de l'utiliser directement pour la communication avec des services REST sans configuration supplémentaire.

### Modélisation

Le plus propre au niveau de la modélisation est d'exporter le projet de modélisation fournisseur en tant que librairie afin de pouvoir ensuite l'importer au niveau du projet de modélisation client. Pour exporter le projet fournisseur, se positionner au niveau du projet de modélisation ***[Nom de l'application]-model*** et par click droit, sélectionner le menu "*Export*". 

Dans la nouvelle fenêtre qui apparait, sélectionner le wizard "*Export modeling project as library*" .

<div align="center">
  <img src="images/pcm-react-model-export-1.png" alt="Export de projet de modélisation en librairie" width="500">
</div>

Après avoir cliqué sur le bouton "*Next*" sélectionner le projet de modélisation à exporter ainsi que le répertoire de sortie pour la création du fichier au format "*.mar*".
<div align="center">
  <img src="images/pcm-react-model-export-2.png" alt="Export de projet de modélisation en librairie" width="500">
</div>

Enfin, toujours après avoir cliqué sur le bouton "*Next*" renseigner le numéro de version pour la librairie et ajouter ou modifier les informations présentes sur la fenêtre si nécessaire. Enfin cliquer sur le bouton "*Finish*" pour enclencher la procédure d'export.
<div align="center">
  <img src="images/pcm-react-model-export-3.png" alt="Export de projet de modélisation en librairie" width="500">
</div>

Récupérer le fichier "*.mar*" en se positionnant au niveau du projet de modélisation client (***[Nom de l'application]-model***) et par click droit, sélectionner le menu "*Import*". De même, dans la nouvelle fenêtre qui apparait, sélectionner le wizard "*Import library into modeling project*", rechercher le fichier d'export au format "*.mar*" et l'importer dans le projet de modélisation client. Les différents fichiers de modélisation seront alors positionnés au niveau du répertoire "***[Nom du fichier '.mar']***", lui-même situé dans un répertoire générique "***libraries***" automatiquement créé au niveau du projet de modélisation client. 

Il est alors possible de lancer la génération du client.

### Génération

Se positionner au niveau du projet de modélisation ***[Nom de l'application]-model*** et sélectionner le fichier de modélisation "***.soa***" au niveau du répertoire "*/libraries/[Nom du fichier '.mar']*". 

Enfin toujours par click droit, lancer la génération du client à l'aide du menu vu précédemment (comme pour la création d'un client SpringBoot) : "*Générateur Cali / Génération du client pour les services*". Les différents fichiers sont alors générés au niveau du projet : "***[Nom de l'application]-server***".

• ***[Nom de l'application]/src/api*** : Ce répertoire contient le fichier *apiClient.ts* qui sert de point central pour gérer toutes les communications HTTP entre l'application et les services REST. Il encapsule l'utilisation d'axios, en configurant l'URL de base, les en-têtes communs (comme l'authentification ou le type de contenu), et éventuellement les intercepteurs pour gérer globalement les erreurs ou transformer les données. L'objectif est de fournir une interface unique et réutilisable pour toutes les requêtes réseau, afin que le reste de l'application n'ait pas à se soucier des détails d'implémentation d'axios. 

Dans le cadre des générateurs **Pacman**, ce fichier est généré automatiquement pour chaque projet, prêt à l'emploi, garantissant une cohérence et une simplification du code métier.

Ce fichier contient par défaut le code suivant (exemple ici en fonction des paramètres modélisés): 
```typescript
import axios from "axios";

/**
 * Client HTTP centralisé utilisé par tous les services.
 * La baseURL devra être fournie par l'application consommatrice
 * via une variable d'environnement ou une configuration runtime.
 */
export const apiClient = axios.create({
  baseURL: "http://localhost:8080/api", // pourra être surchargé
  headers: {
    "Content-Type": "application/json",
  },
```

• ***[Nom de l'application]/src/models*** : Ce répertoire contient l'ensemble des objets métier qui vont être utilisés par les différents services modélisés.

• ***[Nom de l'application]/src/services*** : Contient le code pour l'ensemble des services qui vont appeler le fournisseur de services **Rest**. Voici à titre indicatif un exemple de codage pour un service. 

❗ Il est à noter que l'application étant une application de type React, elle est destinée à communiquer avec un frontal React. Il est donc nécessaire de se reporter plus particulièrement à la documentation concernant les générateurs **Pacman** pour le frontend, ceci afin de prendre connaissance du sujet (qui diffère de celui utilisé dans le cadre des projet Java) de modélisation. 

```typescript
import { apiClient } from "../api/apiClient";
import { UserDemo } from "../models/UserDemo";

export class Users {
   /**
    * Création d'un nouvel utilisateur.
    * 
    * @param userIn : L'utilisateur à créer.
    *
    * @return UserDemo : L'utilisateur avec son identifiant.
    */
   async setUser(userIn: UserDemo) : Promise<UserDemo> {
      
      const response = await apiClient.post(`/v0/users`, userIn);
      return response.data;
   }
  
   /**
    * Retourne un utilisateur en fonction de son identifiant.
    * 
    * @param id : L'identifiant unique pour l'utilisateur.
    *
    * @return UserDemo : L'utilisateur retourné en fonction de son identifiant.
    */
   async getUser(id: string) : Promise<UserDemo> {
      
      const response = await apiClient.get(`/v0/users/{id}`);
      return response.data;
   }
  
}

// On exporte une instance pour simplifier l'usage.
export const users = new Users();
```

• ***[Nom de l'application]/src*** : Contient le fichier *index.ts* qui permet l'exportation de l'ensemble des objets utilisés par la future librairies client. Ce fichier agit comme point d'entrée principal du module ou de la librairie. Dans le cadre d'un client Axios, il exporte généralement toutes les fonctionnalités publiques du client API, par exemple l'instance préconfigurée d'Axios, les services spécifiques (ex. UserService, ProductService), ou des types associés. 

L'objectif est de permettre aux autres parties de l'application d'importer simplement le client et ses services via une seule ligne, par exemple :

```typescript
import { apiClient, UserService } from 'demo-client';
```

Dans le cadre de l'exemple qui a été choisi pour l'application de démonstration concernant la modélisation et la génération d'un frontend de type React, le code de ce fichier est le suivant : 

```typescript
// Models.
export * from "./models/UserDemo";
export * from "./models/RequestDemo";

// Services.
export * from "./services/Users";
export * from "./services/Requests";

// API Client.
export * from "./api/apiClient";

```
### Déploiement

Même dans le cadre d'un projet React, le processus de déploiement passe par Maven afin de conserver une cohérence avec l'ensemble des projets gérés par **Pacman**. La différence principale réside dans l'artifact produit : au lieu de générer un *.jar* comme pour un projet Java backend, Maven exécute les scripts Node/NPM définis dans le projet pour construire et empaqueter l'application front-end. Cela permet d'intégrer le workflow front-end dans le pipeline Maven existant, de gérer les dépendances et la configuration de manière centralisée, tout en produisant un package NPM prêt à être déployé ou distribué.

Quelques explications complémentaires au niveau du fichier *pom.xml" pour la partie *[Nom de l'application]-server*
```xml
<!-- npm run build -->
<execution>
	<id>npm-build</id>
	<phase>generate-resources</phase>
	<goals>
	    <goal>exec</goal>
	</goals>
    <configuration>
        <executable>npm</executable>
	    <workingDirectory>${frontend.dir}</workingDirectory>
	    <arguments>
	    	<argument>run</argument>
	    	<argument>build</argument>
	    </arguments>
    </configuration>
</execution>
<!-- npm pack -->
<execution>
	<id>npm-pack</id>
	<phase>package</phase>
	<goals>
	    <goal>exec</goal>
	</goals>
	<configuration>
	     <executable>npm</executable>
	     <workingDirectory>${frontend.dir}</workingDirectory>
	     <arguments>
	         <argument>pack</argument>
	     </arguments>
	</configuration>
</execution>
```
cette partie chargée de pallier aux éventuels problématiques de communication SSL avec les serveurs NPM est placée par défaut en commentaire dans le fichier, libre au développeur de la supprimer à sa guise si la procédure de déploiement fonctionne correctement. En effet, pour l'instant elle fait double emploi avec le contenu du fichier *.rpmrc* mais est laissée à titre indicatif et pour mémo. 

Pour créer le package NPM, se positionner en ligne de commande au niveau du projet ***[Nom de l'application]-server***. A la racine de ce projet doit exister le fichier *pom.xml* pour la partie "*-server*". Exécuter la commande suivante afin de lancer le processus de déploiement du projet client (ici il n'y a rien à déposer dans le repository local).

```bash
mvn clean package
```

Au niveau du répertoire "*/target*" pour le projet ***[Nom de l'application]-server***, il est maintenant possible de récupérer un fichier au format compressé. Ce fichier est sous la forme ***[Nom de l'application]-[Version].tgz*** et est exploitable directement avec les commandes NMP pour effectuer l'importation de la librairie dans un projet React frontend.

Lorsque **Pacman** génère un package NPM sous forme de fichier ***[Nom de l'application]-[Version].tgz***, ce fichier peut être installé sans être publié sur le registry NPM. Cela permet de tester ou distribuer la librairie en local ou dans un environnement maîtrisé. 

Il suffit de se positionner en ligne de commande à la racine du projet frontend (c'est-à-dire là où se trouve son package.json.) et de lancer la commande suivante : 
```bash
npm install [Chemin vers la librairie]/[Nom de l'application]-[Version].tgz
```

Par exemple : 

• Sur le projet frontend, créer un répertoire "*/lib*" à la racine du projet, soit au niveau du répertoire ***[Nom de l'application]-server/[Nom de l'application]***

• Copier la librairie "*.tgz*" du répertoire */target* dans le répertoire nouvellement créé */lib*

• Se positionner à la racine du projet frontend, au niveau du répertoire ***[Nom de l'application]-server/[Nom de l'application]***

• Lancer un éditeur de commandes et saisir la commande : 
```bash
npm install ./[Nom de la librairie].tgz
```

En retour (hormis les éventuelles problématiques de vulnérabilité qui sont indépendantes de la génération **Pacman**) le développeur doit avoir les messages suivants : 

```bash
up to date, audited 227 packages in 1s

55 packages are looking for funding
  run `npm fund` for details

2 moderate severity vulnerabilities

To address all issues, run:
  npm audit fix

Run `npm audit` for details.
```

Enfin il est possible de vérifier la bonne prise en compte de la librairie au niveau du fichier *package.json* dans lequel une nouvelle dépendance qui pointe vers le fichier "*.tgz*" a été ajoutée.

Il est maintenant possible d'importer les ressources (voir le fichier *index.ts*) dans les différents fichiers "*.ts*" comme n'importe quelle autre ressource.

## ❓ Problèmes Courants et Résolution
---

• **La création ou la construction de mon projet Maven échoue avec des erreurs de téléchargement de dépendances ou de lecture de POM** : Avant toute création de projet, vérifier qu'aucun antivirus, pare-feu ou logiciel de sécurité (notamment ceux effectuant une inspection SSL/HTTPS) ne bloque l'accès aux dépôts Maven, aux certificats ou aux connexions réseau nécessaires au téléchargement des dépendances. Ces outils peuvent intercepter les communications HTTPS et provoquer des erreurs de résolution de dépendances ou de certificats. Le cas échéant, désactiver temporairement ces protections ou configurez-les correctement (ajout des certificats requis, exclusions réseau) avant de relancer la création ou la construction du projet.

• ***La création de mon projet Maven (suite à la validation du formulaire) se termine avec des erreurs au niveau des classes java** : Dans de très rares cas, il est possible de rencontrer cette problématique. Par souci de simplicité, **Pacman** intègre dans les classes générées le maximum d'imports susceptibles d'être nécessaires, sans effectuer de distinction systématique entre les différentes options de création sélectionnées. Le mécanisme s'appuie sur les fonctionnalités d'Eclipse, qui effectue normalement automatiquement le nettoyage des imports inutilisés. Dans de rares cas, ce nettoyage automatique ne s'effectue pas correctement et certains imports inutilisés peuvent subsister dans les classes générées. Ces imports résiduels n'ont aucune incidence sur le fonctionnement du code. Il suffit alors de sélectionner la classe concernée et d'utiliser le raccourci Ctrl + Maj + O (Organize Imports) pour supprimer les imports inutilisés et réorganiser automatiquement les déclarations nécessaires.

• **Quand  je lance les tests unitaires de persistance, j'ai des erreurs au niveau de la base de données** : Le script d'initialisation des données pour le lancement des tests est entre balises de type "*user code*". Avant de lancer les tests, toujours bien vérifier que l'initialisation des tables est bien en adéquation avec la dernière génération. Si vous relancez la génération des scripts SQL, il faut : soit supprimer le précedent script d'initialisation, soit l'adapter en recopiant les données générées au niveau des balises "*user code*". 

• **Quand je relance une génération j'ai des erreurs au niveau de mes classes à cause de données manquantes dans les imports** : ceci est une problématique liée plus précisément à des modifications de modélisation suite à générations antérieures. 
    
**Pacman**, afin de conserver les imports non générés (ceux spécifiquement (et éventuellement) rajoutés par les développeurs) est obligé de générer les imports entre balise de type "*user code*". Ainsi, lors des futures demandes de génération, les imports utilisateurs ne sont pas écrasés. 

La problématique est que, en conséquence, il devient impossible au générateur de créer de nouveaux imports si besoin. Bien souvent ces imports concernent des listes ou des sets, d'ou le message envoyé par l'IDE indiquant qu'il ne sait pas les résoudre et que cela nécessite une intervention utilisateur.
    
Il n'est par ailleurs pas possible au niveau des imports de créer une section libre pour la génération et une section "*user code*" pour les imports spécifiques utilisateurs car l'organisation automatique ne fonctionne pas si les balises sont positionnées différement. 
    
L'unique solution pour l'instant consiste donc à lancer une organisation automatique des imports manuellement sur les différentes classes en erreur et effectuer les choix nécessaires. Lors de la prochaine demande de génération, les imports étant reconstitués, les classes ne devraient plus être en erreur.

Cette problématique est surtout présente lors des modifications de cardinalité avec les imports de listes (*List<>*).
  
• **Suite à demande de génération, mes classes ont des warnings** :  en ouvrant une classe, je vois que de nombreux imports ne sont pas utilisés. Pourtant, au niveau de mon fichier "*project.properties*" je ne suis pas en mode debug. 
  
Il peut arriver que, suite à une demande de génération (pour une raison encore non expliquée), les tâches de fin de traitement ne soient pas lancées. L'organisation automatique des imports n'est alors pas activée et comme **Pacman** dans sa politique de gestion des imports génère plus d'imports que nécessaires, ceux-ci ne sont alors pas supprimés. Il suffit simplement de relancer une génération pour résoudre le problème.

• **Suite à l'utilisation de la librairie SSO j'ai un : ERR_TO_MANY_REDIRECT** : Cette erreur avec le serveur d'authentification Keycloack peut avoir de nombreuses cause. Hormis le fait de vérifier dans le fichier "*application.properties*" que les URLs soient les bonnes, bien vérifier l'ensemble des paramètres qui sont par défaut à remplir par le développeur "*[...]*". Cette erreur peut par exemple provenir d'un oubli de suppression des crochets sur la propriété :  "*spring.security.oauth2.client.registration.keycloak.scope=[openid,profile,email]*". Ne pas oublier de supprimer crochets : "***spring.security.oauth2.client.registration.keycloak.scope=openid,profile,email***"

• **Pour une génération client, il me manque la classe de gestion du jeton** : La demande de génération de la classe utilitaire pour la récupération du jeton d'authentification n'est pas basée uniquement sur le fait que l'api soit sécurisée, mais aussi sur la présence de l'annotation ***@AUTH_TOKEN*** au niveau de l'opération de gestion de jeton. Bien vérifier le positionnement de cette annotation au niveau de la modélisation des services.

• **Pour un déploiement du client react, le processus se bloque et ne rend pas la main** : Ce comportement  est typique des problèmes réseau Windows + antivirus / proxy / SSL / npm. 

Voici la liste des causes possibles et comment les éliminer une par une.

- Même si *strict-ssl=false* est dans le fichier *.npmrc*, npm peut continuer à essayer SSL si un autre *.npmrc* dans la hiérarchie l'écrase.

- *npm install* se fige très souvent si l'antivirus inspecte les flux https. Désactiver temporairement la protection web (pas l'antivirus entier, juste le module web/détection https). 

  Lancer la commande (au niveau du projet server, dans le répertoire source de react) : 
  ```bash
  npm install 
  ```
  Si cela fonctionne, l'antivirus est en cause.

- Cache npm corrompu (courant sur Windows) : Réparer le cache à l'aide des commandes : 
  ```bash
  npm cache verify
  npm cache clean --force
  ```
  
  Si besoin le supprimer physiquement :

  ```bash
  %USERPROFILE%\AppData\Local\npm-cache
  ```
  
- Problème avec IPv6 : Désactiver IPv6 dans Windows.
## 📎 Annexes
---

###  Métadonnées disponibles

Liste des métadonnées disponibles (certaines métadonnées sont présentes mais ne sont pas encore actives, ou seront probablement supprimées suite à études. Par ailleurs, certaines métadonnées ne concernent pas le framework Spring Boot (ne pas oublier que **Pacman** est un générateur multi-frameworks et que dans un avenir proche, le framework Spi4j sera aussi inclus).

Ces métadonnées sont pour l'instant toujours listées mais avec une icône 🚫. 

❗ En raison de la possibilité de créer des DTO directement associés aux entités au niveau du métamodèle, il peut arriver que certaines métadonnées apparaissent dans un contexte où elles ne sont pas destinées à être utilisées. 

Ainsi, des métadonnées propres aux DTO peuvent être proposées sur des entités, et inversement. Ce comportement est lié aux limites actuelles de distinction entre ces deux types d'éléments dans le métamodèle. Ce comportement peut être déroutant pour l'utilisateur, mais n'a aucun impact sur le fonctionnement des générateurs, qui tiennent compte du contexte réel des éléments lors de la génération du code.

Une solution est actuellement à l'étude afin de fiabiliser les conditions d'affichage et de garantir que chaque métadonnée soit proposée uniquement dans le contexte auquel elle est destinée.

| Métadonnée  | Corps       | Description| S'applique sur |
|-------------|-------------|------------|----------------|
| PHYSICAL_NAME | OUI | Nom pour la table | ENTITY |
| PHYSICAL_SHORT_NAME | OUI | Nom (longues tables) | ENTITY, REFERENCE |
| PHYSICAL_DEFAULT | OUI | Valeur par défaut | ATTRIBUTE |
| PHYSICAL_CHECK | OUI | Contrainte de vérification pour insertion ou modification | ENTITY |
| PHYSICAL_UNIQUE | OUI/NON | Contrainte d'unicité pour la colonne | ATTRIBUTE, ENTITY |
| PHYSICAL_SIZE | OUI | Taille de l'attribut | ATTRIBUTE |
| VERSION | OUI | Version de l'entité (gestion automatique du Lock Optimiste) | SYSTEM, CATEGORY, DTO |
| REFERENTIAL🚫 |     |   |          |
| COMPUTED | NON | Champ calculé par le développeur | ATTRIBUTE |
| USER🚫 |     |   |          |
| PERMISSIONS | OUI | Opération à exécuter selon permission(s) | OPERATION |
| PERMISSIONS_OR | OUI | Opération à exécuter selon permission(s) | OPERATION |
| PERMISSIONS_AND | OUI | Opération à exécuter selon permission(s) | OPERATION |
| VOL_NB_ROWS🚫 | OUI | Nombre d'entités à créer | ENTITY |
| VOL_MIN_OCCURS🚫 | OUI | Nombre minimum d'éléments pour la relation | REFERENCE |
| VOL_MAX_OCCURS🚫 | OUI | Nombre maximum d'éléments pour la relation | REFERENCE |
| ACCEPT_UNAUTHENTIFIED🚫 | NON | Opération qui accepte un utilisateur non authentifié | |
| PAGE_SIZE🚫 | OUI | Nombre d'éléments à retourner par page | OPERATION |
| AUTH_TOKEN | OUI | Récupération d'un jeton d'authentification | OPERATION |
| JSON_NAME | OUI | Spécification d'un nom de sérialisation | ATTRIBUT, REFERENCE |
| SKIP_EMPTY_VALUES | NON | Filtrage des données non renseignées | OPERATION |
| API_VERSION | NON |  | COMPONENT |
| LIBRARY_NAME | OUI | Nom exact de la librairie | DTO |
| LITERAL_PARAM_VALUE | OUI | Définition d'une énumération complexe | LITERAL |
| LITERALS_PARAMS_STRUCT | OUI | Définition d'une énumération complexe | ENUMERATION |
| CASCADE_TYPE | OUI | Gestion des relations entre dépendances | REFERENCE |
| FETCH_LAZY | NON | Demande de chargement paresseux | REFERENCE |
| ENTITY_MANAGER | NON | Demande d'utilisation de l'entity manager | ENTITY |
| PUSH | NON | Assigne le service pour du push (WebSocket) | SERVICE |
| PUSH_GLOBAL_NOTIFICATION | OUI | Message à envoyer pour le push| OPERATION |
| PUSH_SERVICE_NOTIFICATION | OUI | Message à envoyer pour le push| OPERATION |
| PUSH_USER_NOTIFICATION | OUI | Message à envoyer pour le push| OPERATION |
| STORAGE | NON | Assigne le service pour le stockage de documents | SERVICE |
| STORAGE_IMMUTABLE | NON | Le document n'est pas modifiable | SERVICE |
| STORAGE_RETENTION_DURATION | NON | Assigne la durée de rétention du document | SERVICE |
| STORAGE_RETENTION | OUI | Assigne le type de rétention du document | SERVICE |
| STORAGE_TIMESTAMP | NON | Le document doit être horodaté avant enregistrement | OPERATION |
| STORAGE_SIGNATURE | NON | Le document doit être signé avant enregistrement | OPERATION |
| CUSTOM | NON | Assigne le service pour du code libre | SERVICE |
| BATCH_READ | NON | L'opération lit en base de données | OPERATION |
| BATCH_WRITE | NON | L'opération écrit en base de données | OPERATION |
| BATCH_PROCESS | NON | L'opération effectue un traitement hors base | OPERATION |
| DATA_ISOLATION_CONTEXTE | NON | Le retour de l'opération sert pour le contexte d'isolation | OPERATION |


### Exemples de métadonnées

Voici quelques exemples pour les métadonnées qui nécessitent des explications supplémentaires :  

- PHYSICAL_UNIQUE : Lorsque la métadonnée est définie au niveau de l'attribut, il n'est pas nécessaire de préciser les champs concernés. En revanche, lorsqu'elle est définie au niveau de l'entité, il est nécessaire de renseigner l'ensemble des attributs participant à la contrainte d'unicité, ainsi que leur ordre de tri. la syntaxe est alors la suivante : "*[ attributX:ASC,attributY:ASC,attributZ:DESC,etc... ]*"

- PHYSICAL_CHECK : "*[ (age >= 0) | (email LIKE '%@%') | etc... ]*"

- PERMISSIONS : [A traiter]

- PERMISSIONS_OR : [A traiter]

- PERMISSIONS_AND :  [A traiter]

- CASCADE_TYPE : "*[ PERSIST | MERGE | REMOVE | REFRESH | DETACH | ALL ]*"

- AUTH_TOKEN : [A traiter]

❗ Il est à noter que toutes les métadonnées de type "*PHYSICAL_*" sont aussi visibles (et/ou) saisissables au niveau du diagramme "*[Nom de l'application] - Entities PhysicalNames*"

<div align="center">
  <img src="images/pcm-model-diagram-pysical.png" alt="Métadonnées" >
</div>

### Règles de validation

Liste des règles de validation dans les différents diagrammes.

| Règle| S'applique sur |
|------|----------------|
|Pas d'entité vide (sans attribut)|ENTITY/DTO|
|Pas d'attribut avec 'identifier' de coché|ENTITY|
|Pas d'attribut avec une cardinalité multiple|ENTITY|
|Pas d'attribut sans nom défini|ENTITY/DTO|
|Pas d'attribut sans type défini|ENTITY/DTO|
|Pas de relations réflexives avec le même nom|ENTITY/DTO|
|Pas de relation de type 'composite'|ENTITY/DTO|
|Pas de relation entre sous-entités et super-entités|ENTITY/DTO|
|Pas de relations entre super-entités|ENTITY/DTO|
|Pas de relation bidirectionnelle avec double navigabilité|ENTITY/DTO|
|Pas de relation bidirectionnelle avec (1) ou (0,1)|ENTITY/DTO|
|Pas de service avec des entités (uniquement dto)|SOA|
|Pas de service sans paramètre de retour|SOA|
|Pas de service sans code de retour|SOA|
|Pas de service non REST|SOA|
|Pas de pagination sur une opération qui ne retourne pas de liste|SOA|
|Pas de pagination avec des paramètres de pagination non 'Integer'|SOA|
|Pas de 'fault' sans code de retour|SOA|
|Pas de service avec '/' à la fin du point de terminaison|SOA|
|Pas de service avec plusieurs paramètres passés dans le corps (body)|SOA|
|Pas de service avec plusieurs paramètres de sortie|SOA|
|Pas de service avec des dtos passés hors body (path ou query)|SOA|
|Pas de service avec des types binaires passés dans le path|SOA|
|Pas de service avec TRACE (désactivé pour raisons de sécurité)|SOA|
|Pas de service OPTION avec des paramètres en entrée|SOA|
|Pas de service HEAD avec un paramètre en sortie.|SOA|
|Pas de multiples 'components' comme conteneur de services|SOA|
|Pas de multiples sécurités définies au niveau du 'component'|SOA|
|Pas de sécurité Oauth2/OIDC sans URL(s) définie(s)|SOA|
|Pas d'annotation sans corps (si besoin de corps)|ENTITY/SOA|
|Pas de service avec stream hors body |SOA|
|Pas de service avec liste de stream en sortie|SOA|
|Pas de service avec liste de stream en entrée |SOA|
|Pas de paramètre S3 si service non S3|SOA|
|Pas de service S3 sans opération GET/POST/DELETE |SOA|
|Pas de service batch sans opération READ/WRITE/PROCESS |SOA|

### Métadonnées SSO 

Liste (non exhaustive) des propriétés si utilisation librairie SSO ministère 
(issue de la documentation orignelle)
 
| Propriété| Description|
|------|----------------|
|myco.sso.registration-id|ID d'inscription OAuth2 (ex. keycloak)|
|myco.sso.issuer-uri|Issuer du realm (ou jwk-set-uri)|
|myco.sso.front-redirect-uri|URL de redirection front après succès login|
|myco.sso.allowed-origins|Origines CORS autorisées (schéma + host + port)|
|myco.sso.allowed-methods/headers/exposed-headers|Paramétrage CORS fin (si exposé dans vos props)|
|myco.sso.max-age-seconds|Durée de cache des préflights CORS|
|myco.sso.permit-all|Patterns d'URL publics|
|myco.sso.endpoints.enabled	|Expose /is-authenticated, /profile, /logout|
|myco.sso.endpoints.base-path|Préfixe des endpoints utilitaires (défaut /api)|
|myco.sso.session-cookie.*|Cookie additionnel (legacy) : name, http-only, secure, path, max-age-seconds|
|myco.sso.auth-cookie.*|Deuxième cookie additionnel (legacy)|
|myco.sso.keycloak-logout-uri|URL de back channel logout Keycloak|
|myco.sso.client-id / client-secret|Identifiants client pour la révocation logout|
|myco.sso.cors.global-filter|Active le filtre CORS global (par défaut true)|

### Exemple configuration SSO

Exemple de fichier de configuration SSO pour tester une URL sécurisée "*/v1/api/secured*" avec l'ensemble des serveurs sur la machine de développement, uniquement un backend à tester et un client défini à "*testSSO*" au niveau du serveur Keycloack :

1) L'utilisateur rentre l'URL dans le navigateur "*http://localhost:8081/v1/api/secured*",
2) Il est routé automatiquement sur la mire de connexion de Keycloak,
3) Une fois authentifié, il peut consulter le résultat de sa demande initiale.

Le fichier "*application.properties*" :

```properties
management.server.port=8082
...
# -------------------------------------------
# HTTP SERVER
# -------------------------------------------
# Le port par defaut.
server.port=8081
# Chemin du contexte (Toujours "/" au minimum).
server.servlet.context-path=/
...
```

```properties
# --------------------------------------------
# SSO - SERVEURS - URLS (Toujours sans "/" à la fin).
# --------------------------------------------
server.auth.url.sso=http://localhost:8080
server.auth.url.front=http://localhost:8081
server.auth.url.back=http://localhost:8081

# ---------------------------------------------
# SSO - DOMAINE D'AUTHENTIFICATION (REALM)
# ---------------------------------------------
server.auth.sso.realm=test

# ---------------------------------------------
# SSO - PROJET
# Facilite la réutilisation des URLs et contextes 
# dans d'autres propriétés.
# ---------------------------------------------
# Aussi utilisé par myco.sso.front-redirect-uri
project.frontend.uri=http://localhost:8081/v1/api/secured
# Contexte du backend
project.context=${server.servlet.context-path}

# ----------------------------------------------
# SSO - SECURITE SPRING - OAUTH2 CLIENT
# Configure Spring pour se connecter à Keycloak et 
# gérer les connexions utilisateurs.
# L'identifiant du client doit matcher {registrationId}.
# -----------------------------------------------
spring.security.oauth2.client.registration.keycloak.client-id=${myco.sso.client-id}
spring.security.oauth2.client.registration.keycloak.client-secret=${myco.sso.client-secret}
spring.security.oauth2.client.registration.keycloak.authorization-grant-type=authorization_code
spring.security.oauth2.client.registration.keycloak.scope=openid,profile,email
spring.security.oauth2.client.registration.keycloak.provider=keycloak
spring.security.oauth2.client.provider.keycloak.issuer-uri=${server.auth.url.sso}/realms/${server.auth.sso.realm}

# URL de callback pour le backend de l'application (registrationId = myco.sso.registration-id).
# Spring Security intercepte automatiquement cette URL et échange le code contre un access_token.
spring.security.oauth2.client.registration.keycloak.redirect-uri=${server.auth.url.back}${server.servlet.context-path}/login/oauth2/code/{registrationId}

# --------------------------------------------------
# SSO - SERVEUR / EN-TÊTES DE TRANSFERT / COMPRESSION
# Configure le serveur Spring Boot et la gestion 
# sécurisée des sessions.
# --------------------------------------------------
# Nécessaire si l'application est derrière un proxy / load balancer 
#pour gérer correctement HTTPS et redirections.
server.compression.mime-types=application/json,text/plain
server.forward-headers-strategy=framework  
server.compression.enabled=true

# --------------------------------------------------
# SSO - SERVEUR / SESSION
# Configure le serveur Spring Boot et la gestion 
# sécurisée des sessions.
# --------------------------------------------------
server.servlet.session.cookie.secure=false
#En production, mettre true si SameSite=None
server.servlet.session.cookie.http-only=true
server.servlet.session.cookie.same-site=lax
server.servlet.session.cookie.name=JSESSIONID
server.servlet.session.timeout=30m

# ---------------------------------------------------
# SSO - CONFIGURATION DU MODULE STARTER
# Configure tout le SSO / OAuth2 côté backend.
# ---------------------------------------------------

# --- OIDC / JWT ---
# Sert uniquement à identifier la configuration côté Spring. 
# Par convention, même nom que Keycloak, mais ça pourrait être autre chose.
myco.sso.registration-id=keycloak
myco.sso.issuer-uri=${server.auth.url.sso}/realms/${server.auth.sso.realm}
myco.sso.jwk-set-uri=${server.auth.url.sso}/realms/${server.auth.sso.realm}/protocol/openid-connect/certs

# --- REDIRECTION FRONT-END (Redirection front après login) --- 
myco.sso.front-redirect-uri=${project.frontend.uri}

# --- CORS / ORIGINES AUTORISÉES --- 
myco.sso.allowed-origins[0]=${server.auth.url.front}
myco.sso.allowed-origins[1]=${server.auth.url.sso}
myco.sso.allowed-origins[2]=${server.auth.url.back}
  
# --- API EXTERNE (Cas d'une api externe protégée) --- 
myco.sso.external-api-enabled=false
myco.sso.external-api-patterns[0]=[URL externe]
myco.sso.external-api-patterns[1]=[URL externe]
myco.sso.external-jwt-secret=[Secret externe spécifique]
  
# --- COOKIE DE SESSION ---
myco.sso.session-cookie.enabled=true
myco.sso.session-cookie.name=SESSIONID
myco.sso.session-cookie.max-age-seconds=1800
myco.sso.session-cookie.http-only=true
# En developpement HTTP, possible de mettre false
myco.sso.session-cookie.secure=false
myco.sso.session-cookie.path=/

# --- COOKIE D'AUTHENTIFICATION ---
myco.sso.auth-cookie.enabled=true
myco.sso.auth-cookie.name=SESSION_AUTH
myco.sso.auth-cookie.max-age-seconds=1800
myco.sso.auth-cookie.http-only=true
# En developpement HTTP, possible de mettre false
myco.sso.auth-cookie.secure=true
myco.sso.auth-cookie.path=/

# --- ENDPOINTS INTEGRES (.../is-authenticated, .../profile, .../logout) ---
myco.sso.endpoints.enabled=true

# --- DECONNEXION BACK-CHANNEL DE KEYCLOAK (Révocation du refresh_token) ---
myco.sso.keycloak-logout-uri=${server.auth.url.sso}/realms/${server.auth.sso.realm}/protocol/openid-connect/logout

# --- IDENTIFIANTS CLIENT ---
myco.sso.client-id=testSSO
myco.sso.client-secret=xuMaqi14PHpGbiwHGIC45dRH9wVKX189

# --- PROCESSUS (THREADS) - (virtual threads si JVM=21+, sinon threads classiques) ---
myco.sso.threads-mode=auto
```

Et le fichier "*application-sso.properties*" : 

```properties
# ----------------------------------------------------
# BASE POUR POINTS D'ACCES PUBLICS INTEGRES 
# (.../is-authenticated, .../profile, .../logout) 
# ----------------------------------------------------
myco.sso.endpoints.base-path=/v1/api

# ----------------------------------------------------
# POINTS D'ACCES PUBLICS (Non soumis à l'authentification)
# ----------------------------------------------------
myco.sso.permit-all[0]=/v1/api/actuator/**
myco.sso.permit-all[1]=/v1/api/api-docs/**
myco.sso.permit-all[2]=/v1/api/swagger-ui/**
myco.sso.permit-all[3]=/v1/api/login
myco.sso.permit-all[4]=/v1/api/logout
myco.sso.permit-all[5]=/v1/api/is-authenticated
myco.sso.permit-all[6]=/v1/api/profile
myco.sso.permit-all[7]=/v1/api/login/oauth2/code/*

# Liste des URLs directement issues de la modélisation.
myco.sso.permit-all[8]=/v1/api/notsecured

# Placer ici des URLs non issues de la modélisation.
// Start of user code c7647f28a1a1fc3dc99d5fd53e914e22
// End of user code
```