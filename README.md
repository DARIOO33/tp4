# TP4 — Micro-services : appels batch REST + Spring for GraphQL

Fait évoluer l'architecture du TP3 (ConfigService / DiscoveryService / ProductService /
ProxyService) en y ajoutant l'API des commandes, un BFF GraphQL et deux front-ends Thymeleaf.

## Architecture

```
                    [ ProxyService 9999 ] (Spring Cloud Gateway, point d'entrée unique)
                             |
   /produits/**  ------------+----------->  ProductService    8080 (+8081/8082)
   /orders/**    ------------+----------->  OrderService      8083
   /graphql      ------------+----------->  BffService        8084  (GraphQL)
   /app/products ------------+----------->  ProductFrontend   8085  (Thymeleaf)
   /app/orders   ------------+----------->  OrderFrontend     8086  (Thymeleaf)

   ConfigService 8888  (config centralisée, backend git)
   DiscoveryService 8761  (Eureka)

   OrderService --(Feign, POST /produits/batch)--> ProductService
   BffService   --(Feign + DataLoader)-----------> ProductService + OrderService
   OrderFrontend --(HttpGraphQlClient)-----------> BffService
```

## Démarrage

L'ordre est **obligatoire** : tous les ports (sauf 8888) viennent du ConfigService.

```powershell
.\mvnw.cmd -DskipTests install     # une fois
.\run-all.ps1                      # lance les 8 services dans l'ordre
```

Ou service par service : `java -jar <Service>\target\<Service>-0.0.1-SNAPSHOT.jar`

| # | Service | Port | Rôle |
|---|---------|------|------|
| 1 | ConfigService | 8888 | config centralisée (repo git `myConfig`) |
| 2 | DiscoveryService | 8761 | Eureka |
| 3 | ProductService | 8080 | API REST produits + **endpoint batch** |
| 4 | OrderService | 8083 | API REST commandes + **client Feign** |
| 5 | BffService | 8084 | **serveur GraphQL** + DataLoader |
| 6 | ProductFrontend | 8085 | Thymeleaf → REST produits |
| 7 | OrderFrontend | 8086 | Thymeleaf → GraphQL |
| 8 | ProxyService | 9999 | gateway |

Instances supplémentaires pour l'équilibrage de charge :
```powershell
java -jar ProductService\target\ProductService-0.0.1-SNAPSHOT.jar --server.port=8081
```

Puis vérifier le round-robin (passer par le *discovery locator*, pas par la route
`/produits/**` qui transmet le chemin tel quel) :
```powershell
1..6 | ForEach-Object { Invoke-RestMethod http://localhost:9999/product-service/messages }
```

## À voir

| URL | Contenu |
|-----|---------|
| http://localhost:8761 | Eureka : 6 services enregistrés |
| http://localhost:9999/app/products | front-end produits (CRUD) |
| http://localhost:9999/app/orders | front-end commandes (GraphQL) |
| http://localhost:8084/graphiql | console GraphiQL du BFF |
| http://localhost:9999/produits | API REST produits via la gateway |
| http://localhost:9999/orders | API REST commandes via la gateway |

## Tests

```powershell
.\test-api.ps1
```

Endpoint batch (TP4 §6) :
```powershell
curl -X POST http://localhost:8080/produits/batch -H "Content-Type: application/json" -d "[1,2,5]"
```

Création de commande — déclenche **un seul** appel batch vers ProductService
pour valider les produits, vérifier le stock et récupérer les prix :
```powershell
curl -X POST http://localhost:8083/orders -H "Content-Type: application/json" ^
  -d "{\"customerId\":1,\"items\":[{\"productId\":1,\"quantity\":3},{\"productId\":4,\"quantity\":1}]}"
```

Requête GraphQL unifiée (commandes + produits enrichis, anti N+1) :
```graphql
query {
  orders {
    id status totalAmount
    items { quantity unitPrice product { id name price stock } }
  }
}
```

Preuve de l'anti-N+1 : le compteur
`http://localhost:8080/actuator/metrics/http.server.requests?tag=uri:/produits/batch`
n'augmente que de **1** quelle que soit le nombre de lignes de commande résolues.

## Points clés du code

| Fichier | Rôle |
|---------|------|
| `ProductService/.../ProductRestService.java` | `POST /produits/batch` via `findAllById` (§6) |
| `OrderService/.../ProductClient.java` | `@FeignClient(name="product-service")` (§7.3) |
| `OrderService/.../OrderBusinessService.java` | 1 appel batch → validation stock + prix (§4.1) |
| `BffService/.../schema.graphqls` | types, inputs, queries, mutations |
| `BffService/.../GraphQLLoaderConfig.java` | enregistrement du DataLoader (§7.5) |
| `BffService/.../OrderGraphQLController.java` | résolveurs + `@SchemaMapping` OrderItem.product (§7.4) |
| `OrderFrontend/.../OrderWebController.java` | `HttpGraphQlClient` (§8.2) |
| `ConfigService/.../myConfig/proxy-service.properties` | les 5 routes de la gateway (§9) |

**Après toute modification dans `myConfig`, il faut committer** — le ConfigService lit
le dossier via git, pas via le système de fichiers :
```powershell
cd ConfigService\src\main\resources\myConfig
git add -A; git commit -m "update config"
```

## Écarts assumés par rapport au PDF

1. **`spring-cloud-starter-gateway` → `spring-cloud-starter-gateway-server-webflux`** et
   propriétés sous `spring.cloud.gateway.server.webflux.*` : nouveaux noms en Spring Cloud 2025.x.
   La config est en `.properties` (dans le ConfigService) au lieu du `application.yml` du PDF.
2. **Ports** : le PDF met la gateway sur 8080, déjà pris par ProductService. La gateway
   reste donc sur 9999 comme au TP3, et les nouveaux services prennent 8083–8086.
3. **`updateOrderStatus` : PUT et non PATCH.** Le client HTTP par défaut de Feign
   (`HttpURLConnection`) rejette PATCH (`ProtocolException: Invalid HTTP method: PATCH`).
   `OrderService` accepte les deux verbes, le BFF appelle en PUT.
4. **`GraphQLLoaderConfig`** : le `BatchLoaderRegistry` est injecté au lieu d'être déclaré
   `@Bean` (un `@Bean` qui s'injecte lui-même ne se câblerait pas), et le loader renvoie un
   `Mono` — c'est la signature attendue par `registerMappedBatchLoader`, pas `CompletableFuture`.
5. **`type Order` sans le champ `customer: Customer`** : le PDF le mentionne mais ne définit
   jamais `type Customer` et l'architecture n'a pas de micro-service clients. Le schéma
   serait invalide. `customerId` est exposé.
6. **`OrderFrontend` n'embarque pas `spring-boot-starter-graphql`** mais `spring-graphql` +
   `spring-boot-starter-webclient` : le starter tenterait de démarrer un *serveur* GraphQL
   et échouerait faute de schéma. Le bean `HttpGraphQlClient` est déclaré explicitement et
   lit toujours `spring.graphql.client.url`.
7. **`id` des produits en `Long`** (TP3 : `int`) : le TP4 manipule des `List<Long>` et un
   `DataLoader<Long, Product>`. Le projet TP3 d'origine n'est pas modifié.
8. Le PDF écrit `Iterable<Client>` et `th:for` : coquilles, corrigées en `Iterable<Product>`
   et `th:each`.
