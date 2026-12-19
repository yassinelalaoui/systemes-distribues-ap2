# Application de facturation en architecture microservices

**Auteur : Mohammed Yassine Lamhamdi El Alaoui**

Projet Maven multi-modules réalisé dans le dossier de travail de l’activité pratique 2. Les services gèrent les clients, les produits et les factures; Eureka assure la découverte, Spring Cloud Gateway le routage, OpenFeign la communication entre services, et Spring Cloud Config centralise les propriétés versionnées dans un dépôt Git local.

## Modules et ports

| Module | Port | Rôle |
|---|---:|---|
| `discovery-service` | 8761 | Annuaire Eureka |
| `config-service` | 9999 | Serveur Spring Cloud Config |
| `customer-service` | 8081 | Clients, JPA/H2 et API REST Data |
| `inventory-service` | 8082 | Produits, JPA/H2 et API REST Data |
| `billing-service` | 8083 | Factures et lignes, appels OpenFeign |
| `gateway-service` | 8888 | Routes statiques et découverte dynamique |
| `frontend` | 4200 | Interface Angular |

## Pré-requis

Java 21, Maven 3.9+, Node.js/npm pour Angular. Les bases H2 sont en mémoire; les données de démonstration sont insérées au démarrage des services Customer et Inventory.

## Démarrage du backend

Depuis la racine du projet, ouvrir six terminaux et lancer les commandes dans cet ordre. Le chemin relatif du dépôt de configuration est prévu pour un lancement depuis le dossier `config-service`.

```powershell
cd discovery-service; mvn spring-boot:run
cd config-service; mvn spring-boot:run
cd customer-service; mvn spring-boot:run
cd inventory-service; mvn spring-boot:run
cd billing-service; mvn spring-boot:run
cd gateway-service; mvn spring-boot:run
```

Vérifier Eureka sur `http://localhost:8761`, puis tester `http://localhost:8888/api/customers`, `http://localhost:8888/api/products` et `http://localhost:8888/api/bills`.

Le Config Server publie les propriétés du dépôt local `config-repo` sur `http://localhost:9999/customer-service/default` et `http://localhost:9999/customer-service/dev`. Les fichiers `application.properties`, `<service>.properties` et `<service>-<profil>.properties` couvrent respectivement les valeurs communes, propres au service et propres à l’environnement. Un commit dans ce dépôt local versionne chaque modification. Pour appliquer à chaud une nouvelle version aux propriétés Customer, faire un commit dans `config-repo`, puis envoyer `POST http://localhost:8081/actuator/refresh`. Les valeurs minimales de Customer restent aussi dans son `application.properties` local pour permettre les tests sans Config Server.

## Routage Gateway

Le profil par défaut active les routes déclarées en YAML pour `/api/customers/**`, `/api/products/**` et `/api/bills/**`, ainsi que le routage dynamique par identifiant de service, par exemple `/customer-service/api/customers`.

La variante Java des routes statiques reproduit les routes Customer, Inventory et Billing. Pour l’essayer sans doublonner la configuration YAML :

```powershell
cd gateway-service
mvn spring-boot:run "-Dspring-boot.run.profiles=java-routes"
```

## API de facturation

- `GET /api/bills` : toutes les factures avec les détails client et produits.
- `GET /api/bills/{id}` : une facture.
- `GET /api/bills/customer/{customerId}` : factures d’un client.
- `POST /api/bills` : crée une facture et récupère le client/produits par OpenFeign. Exemple :

```json
{
  "customerId": 1,
  "items": [
    { "productId": "<id-produit-retourné-par-inventory>", "quantity": 2 }
  ]
}
```

- `DELETE /api/bills/{id}` : supprime une facture et ses lignes.

Les identifiants Customer et Product sont des clés de référence entre services, pas des relations JPA inter-bases. En cas d’indisponibilité distante, les clients Feign ont un circuit breaker et renvoient une valeur de secours; les exceptions sont consignées dans les logs.

## Client Angular

```powershell
cd frontend
npm install
npm start
```

L’interface utilise la Gateway à `http://localhost:8888`. Le CORS de celle-ci autorise `http://localhost:4200`.

## Vérification

Depuis la racine, lancer `mvn test`. Les tests de contexte vérifient le démarrage isolé des six services; les scénarios REST complets exigent le démarrage de l’architecture ci-dessus.

## Initialiser le dépôt de configuration après clonage

Depuis la racine du projet, initialiser le dépôt Git utilisé par Config Server avant de démarrer les services.

```powershell
git -C config-repo init -b main
git -C config-repo add -- "*.properties"
git -C config-repo commit -m "Initialize configuration"
```

Configurer une identité Git locale si nécessaire.
