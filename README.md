# TP25 — Docker Compose, Consul et passerelle

Trois microservices Spring Boot (client, voiture, passerelle) assemblés par **Docker Compose**, avec **Consul** comme annuaire de services et **phpMyAdmin** pour inspecter les bases MySQL.

## Services et ports

| Conteneur | Rôle | Port hôte |
|---|---|---|
| `gateway` | passerelle Spring Cloud Gateway | `8888` |
| `client` | CRUD clients (`Micro_ClientDB`) | `8088` |
| `voiture` | CRUD voitures (`Micro_VoitureDB`) | `8089` |
| `mysql` | serveur MySQL pour les deux bases | `3306` |
| `consul` | annuaire de services (`consul:1.15.4`) | `8500` |
| `phpmyadmin` | administration SQL | `8081` |

Tous les conteneurs partagent le réseau `microservices-network`, ce qui permet aux applications de s'appeler par leur nom de service plutôt que par une adresse IP.

## Découverte côté client

Le `RestTemplate` est annoté `@LoadBalanced` : l'appel

```java
restTemplate.getForObject("http://service-client/api/client/", Client[].class);
```

est résolu par Consul à chaque requête, avec répartition si plusieurs instances sont enregistrées. Aucun port n'est codé en dur dans le service appelant.

## Démarrage

```bash
docker compose up -d --build
docker compose ps
```

Contrôles rapides :

- Consul : <http://localhost:8500> — les trois services doivent y apparaître en `passing`
- phpMyAdmin : <http://localhost:8081> (`root` / mot de passe défini dans le compose)
- API via la passerelle : `http://localhost:8888/SERVICE-CLIENT/api/client/`

![Services vus par Consul](screenshots/consul-services.png)

![Passerelle sur la ressource voitures](screenshots/gateway-voitures.png)

![Bases vues depuis phpMyAdmin](screenshots/phpmyadmin.png)

## Tests

```bash
mvn -q test        # dans chaque module
```

| Module | Tests |
|---|---|
| `clientService` — `ClientControllerTest` | 4 |
| `voitureService` — `VoitureControllerTest` | 5 |
| `gatewayService` — `GatewayApplicationTest` | 1 |

## Structure

```
clientService/     # CRUD clients, port 8088
voitureService/    # CRUD voitures, port 8089
gatewayService/    # Spring Cloud Gateway, port 8888
docker-compose.yml # MySQL + Consul + phpMyAdmin + les trois services
screenshots/       # captures (Consul, passerelle, phpMyAdmin)
```

Deux points d'attention du compose : les bases sont créées automatiquement (`createDatabaseIfNotExist=true`) et l'utilisateur est `root` avec le mot de passe `root` — configuration de démonstration, à ne jamais reprendre en production. Le healthcheck MySQL porte un `start_period` de 30 s : sans lui, les services démarrent avant que le serveur SQL n'accepte les connexions.

Stack : Spring Boot · Spring Cloud Gateway · Consul · MySQL 8 · phpMyAdmin · Docker Compose
