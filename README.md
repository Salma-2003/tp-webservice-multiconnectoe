# TP de synthèse : service web multi-connecteurs

## Objectif

Développer avec Spring Boot un micro-service bancaire en trois couches, et exposer la même logique métier à travers quatre API : **GraphQL**, **REST**, **SOAP** et **gRPC**.

Le service permet de consulter, créer, modifier et supprimer des clients, de consulter et créer des comptes bancaires, d'effectuer des virements et de lister les transactions.

## Projet de base

Ce projet part de [abbouformations/bank-service-graphql](https://github.com/abbouformations/bank-service-graphql), cloné pour ce TP. Il fournit le modèle, les couches DAO et métier et l'API GraphQL. Ont été ajoutés : les connecteurs REST, SOAP et gRPC, la documentation OpenAPI, la validation des requêtes et la collection Postman.

## Architecture

```
 Client GraphQL    Client REST     Client SOAP     Client gRPC
       |                |               |               |
       v                v               v               v
   /graphql        /api/rest/*     /api/soap/*      port 4444
       |                |               |               |
       +----------------+-------+-------+---------------+
                                |
                      Couche présentation
                                |
                        Couche métier (service)
                                |
                      Couche DAO (Spring Data JPA)
                                |
                        Base H2 en mémoire
```

Package racine : `ma.formations.multiconnector`

| Package | Contenu |
|---|---|
| `presentation.graphql`, `.rest`, `.soap`, `.grpc` | Un connecteur par API |
| `service`, `service.model` | Règles de gestion et entités |
| `dao` | Dépôts Spring Data JPA |
| `dtos` | Objets échangés avec les clients |
| `config` | Configuration de ModelMapper et d'Apache CXF |

Règles de gestion principales : l'identité d'un client et le nom d'utilisateur sont uniques ; un virement exige un montant strictement positif, un solde suffisant et deux comptes ni fermés ni bloqués.

Versions : Java 17, Spring Boot 3.1.5, springdoc 2.2.0, Apache CXF 4.0.3, gRPC 1.59.0.

## Lancement

Prérequis : JDK 17, Maven, et une connexion Internet (dépendances Maven et scripts de GraphiQL).

```bash
mvn clean install
java -jar target/bank-service-multi-connector-0.0.1-SNAPSHOT.jar
```

`JAVA_HOME` doit désigner le JDK 17. Les classes gRPC (`grpc/stub`) sont générées par Maven à partir de `bank.proto` et ne sont pas versionnées : lancer `mvn clean install` avant d'ouvrir le projet dans l'IDE.

Au démarrage, des clients (`A100`, `A200`, `A800`, `A900`), des comptes et des virements d'exemple sont créés. La base est en mémoire : les données sont réinitialisées à chaque redémarrage.

## Les quatre API

| API | Adresse | Description de l'interface |
|---|---|---|
| GraphQL | http://localhost:8080/graphql | http://localhost:8080/graphiql?path=/graphql |
| REST | http://localhost:8080/api/rest | Swagger : http://localhost:8080/api/rest/docs-ui<br>OpenAPI : http://localhost:8080/api/rest/docs |
| SOAP | http://localhost:8080/api/soap/BankService | WSDL : http://localhost:8080/api/soap/BankService?wsdl |
| gRPC | `localhost:4444` | [`bank.proto`](src/main/resources/bank.proto) |

Console H2 : http://localhost:8080/h2 (URL JDBC `jdbc:h2:mem:testdb`, utilisateur `sa`, sans mot de passe).

### REST

| Méthode | Chemin (préfixe `/api/rest`) | Rôle |
|---|---|---|
| GET | `/customer/all` | Liste des clients |
| GET | `/customer?identity=A100` | Client par identité |
| POST | `/customer/create` | Créer un client |
| PUT | `/customer/update/{identityRef}` | Modifier un client |
| DELETE | `/customer/delete/{identityRef}` | Supprimer un client |
| GET | `/bank/all` | Liste des comptes |
| GET | `/bank?rib=RIB_1` | Compte par RIB |
| POST | `/bank/create` | Créer un compte |
| POST | `/transaction/create` | Effectuer un virement |
| GET | `/transaction?rib=…&dateFrom=…&dateTo=…` | Transactions d'un compte, dates au format `yyyy-MM-dd HH:mm:ss` |

Une erreur de validation ou de règle de gestion renvoie un statut 400 avec un message.

### SOAP

Opérations du service `BankWS` : `customers`, `customerByIdentity`, `createCustomer`, `changeCustomer`, `deleteCustomer`, `bankAccounts`, `bankAccountByRib`, `createBankAccount`, `createWirerTransfer`, `getTransactions`.

Dans une requête écrite à la main, les champs à l'intérieur d'un objet doivent porter le namespace du service. SoapUI le fait automatiquement à partir du WSDL.

### gRPC

Méthodes du service `BankService` : `customers`, `customerByIdentity`, `createCustomer`, `updateCustomer`, `deleteCustomer`, `bankAccounts`, `bankAccountByRib`, `addBankAccount`, `addWirerTransfer`, `getTransactions`.

Exemple avec [grpcurl](https://github.com/fullstorydev/grpcurl), depuis la racine du projet :

```bash
grpcurl -plaintext -import-path src/main/resources -proto bank.proto localhost:4444 BankService/customers
```

Les erreurs métier sont renvoyées avec le code `INVALID_ARGUMENT` et leur message.

## Collection Postman

Importer [`postman/TP-WebService-MultiConnector.postman_collection.json`](postman/TP-WebService-MultiConnector.postman_collection.json). Elle contient les requêtes REST, SOAP et GraphQL, à exécuter dans l'ordre sur une application fraîchement démarrée. Les appels gRPC n'y figurent pas.

## Captures

### Console H2

Les quatre tables (`user`, `customer`, `bank_account`, `bank_account_transaction`) sont créées au démarrage. La requête affiche les utilisateurs initialisés.

![Console H2](captures/03-h2-console.jpg)

### GraphiQL

La requête `customers` ne demande que les champs voulus ; la réponse a la même forme que la requête.

![GraphiQL](captures/04-graphiql.jpg)

### Swagger UI

Interface générée à partir des contrôleurs REST, qui permet de tester chaque endpoint.

![Swagger UI](captures/18-swagger-ui.jpg)

### WSDL

Contrat du service SOAP généré par Apache CXF : il décrit les opérations et les types échangés.

![WSDL](captures/10-wsdl.png)

## Adaptations par rapport à l'énoncé

- **gRPC :** les conversions vers les messages protobuf sont écrites à la main, car `ModelMapper` ne prend pas en charge ces classes (erreur de type et appels sans réponse).
- **GraphiQL :** la page charge des versions figées des scripts, les versions par défaut n'étant plus disponibles.
- **Ajouts :** annotations de validation sur les requêtes, refus des virements de montant nul ou négatif, gestion des erreurs en gRPC.

## Limites connues

- La validation des champs obligatoires ne s'applique qu'à l'API REST.
- Supprimer un client qui possède des comptes échoue (contrainte de clé étrangère).
- En REST, une date invalide ou absente sur `/transaction` renvoie un statut 500 au lieu de 400.
