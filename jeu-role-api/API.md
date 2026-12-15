# API REST du jeu de rôle

Lancer le serveur depuis le dossier `jeu-role-api` :

```bash
mvn spring-boot:run
```

Ou, dans IntelliJ, lancer `api.RpgApplication`. Le serveur écoute sur `http://localhost:8080`.

Les données sont conservées en mémoire tant que le serveur tourne (§17). L'API exprime des **actions du jeu** : le serveur vérifie lui-même le tour, la cible et les règles (§18).

## Routes

| Méthode | Route | Corps JSON | Effet |
| --- | --- | --- | --- |
| POST | `/players` | `{"name": "Adam"}` | Crée un joueur |
| GET | `/players/{playerId}` | | Consulte un joueur |
| POST | `/players/{playerId}/heroes` | `{"name", "species", "heroClass", "characteristics"}` | Crée un héros pour ce joueur |
| GET | `/players/{playerId}/heroes` | | Héros du joueur |
| GET | `/players/{playerId}/heroes/{heroName}` | | Un héros du joueur |
| GET | `/players/{playerId}/heroes/{heroName}/inventory` | | Inventaire : arme et armure portées, objets possédés |
| PUT | `/players/{playerId}/heroes/{heroName}/weapon` | `{"weapon": "HACHE"}` | Change d'arme hors combat |
| PUT | `/players/{playerId}/heroes/{heroName}/armour` | `{"armour": "ARMURE_DE_CUIR"}` | Change d'armure hors combat |
| GET | `/lobbies` | | Liste des lobbys |
| POST | `/lobbies` | `{"playerId", "name"}` | Crée un lobby, le créateur y entre |
| GET | `/lobbies/{lobbyId}` | | Consulte un lobby |
| POST | `/lobbies/{lobbyId}/players` | `{"playerId"}` | Rejoint le lobby (4 joueurs maximum) |
| DELETE | `/lobbies/{lobbyId}/players/{playerId}` | | Quitte le lobby |
| PUT | `/lobbies/{lobbyId}/players/{playerId}/hero` | `{"heroName"}` | Choisit un de ses héros |
| POST | `/lobbies/{lobbyId}/game` | | Lance la partie |
| GET | `/games/{gameId}` | | État de la partie et du groupe |
| POST | `/games/{gameId}/rest` | | Le groupe se repose : PV et magie restaurés (hors combat) |
| GET | `/games/{gameId}/encounters` | | Rencontres disponibles |
| GET | `/games/{gameId}/log` | | Journal des événements de la partie (lecture seule) |
| POST | `/games/{gameId}/combat` | `{"encounter": "Patrouille gobeline"}` | Commence une rencontre |
| GET | `/games/{gameId}/combat` | | Combat en cours ou dernier combat |
| POST | `/games/{gameId}/combat/attack` | `{"hero", "target"}` | Le héros attaque une créature |
| POST | `/games/{gameId}/combat/spell` | `{"hero", "spell", "targets": [...]}` | Sort de sa classe : `MAGIC_MISSILE` (1 créature), `FIREBALL` (toutes les créatures, sans `targets`), `HEAL` (1 héros, même à 0 PV), `BLESSING` (tous les héros, sans `targets`) |
| POST | `/games/{gameId}/heroes/{heroName}/potion` | | Le héros boit une potion (en combat : son action principale, à son tour) |
| POST | `/games/{gameId}/combat/weapon` | `{"hero", "weapon"}` | Change d'arme en combat (action principale) |
| POST | `/games/{gameId}/combat/defend` | `{"hero"}` | Le héros se défend (+2 CA) |
| POST | `/games/{gameId}/combat/end-turn` | `{"hero"}` | Fin du tour ; les créatures jouent ensuite |

## Erreurs

Toutes les erreurs ont la même forme :

```json
{"error": "LobbyFull", "message": "Le lobby est plein (4 joueurs maximum)."}
```

| Code | Quand |
| --- | --- |
| 400 | Requête invalide ou règle non respectée (nom invalide, magie insuffisante, cible invalide) |
| 403 | Le héros n'appartient pas au joueur |
| 404 | Joueur, héros, lobby, partie ou rencontre introuvable |
| 409 | Action interdite dans l'état actuel (lobby plein, pas son tour, combat déjà en cours, partie terminée) |
| 500 | Erreur imprévue, sans détail technique |

## Exemple de partie (Git Bash)

```bash
curl -s -X POST localhost:8080/players -H "Content-Type: application/json" -d '{"name":"Adam"}'
# → {"id":"<PLAYER_ID>", ...}

curl -s -X POST localhost:8080/players/<PLAYER_ID>/heroes -H "Content-Type: application/json" \
  -d '{"name":"Thorin","species":"NAIN","heroClass":"GUERRIER","characteristics":{"FORCE":15,"DEXTERITE":12,"CONSTITUTION":14,"INTELLIGENCE":8,"SAGESSE":10,"CHARISME":10}}'

curl -s -X POST localhost:8080/lobbies -H "Content-Type: application/json" -d '{"playerId":"<PLAYER_ID>","name":"Taverne"}'
# → {"id":"<LOBBY_ID>", ...}

curl -s -X PUT localhost:8080/lobbies/<LOBBY_ID>/players/<PLAYER_ID>/hero -H "Content-Type: application/json" -d '{"heroName":"Thorin"}'
curl -s -X POST localhost:8080/lobbies/<LOBBY_ID>/game
# → {"id":"<GAME_ID>", ...}

curl -s -X POST localhost:8080/games/<GAME_ID>/combat -H "Content-Type: application/json" -d '{"encounter":"Patrouille gobeline"}'
curl -s -X POST localhost:8080/games/<GAME_ID>/combat/attack -H "Content-Type: application/json" -d '{"hero":"Thorin","target":"Gobelin A"}'
curl -s -X POST localhost:8080/games/<GAME_ID>/combat/end-turn -H "Content-Type: application/json" -d '{"hero":"Thorin"}'
```

## User Story 3 : Gobelin rouge (issue #24)

- Nouvelle rencontre **« Horde enragée »** : 2 Gobelins et 1 Gobelin rouge.
- À son tour, le Gobelin rouge **enrage** ses alliés actifs qui ne le sont pas encore (+2 aux jets d'attaque pendant 3 de leurs tours) au lieu d'attaquer ; sinon il attaque le héros qui a le moins de PV.
- Dans `GET /games/{gameId}/combat`, chaque participant indique `"enraged": true|false`. Dans la réponse de fin de tour, un tour d'enragement donne `"enragedAllies": [...]` et `"attack": null`.

## Pas encore disponible

Obtention d'objets (récompenses) et effets Empoisonné et Étourdi (aucune règle de l'énoncé ne les applique encore).
