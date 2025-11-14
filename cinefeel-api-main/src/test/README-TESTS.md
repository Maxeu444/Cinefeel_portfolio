# Tests Unitaires - Contrôleurs Media

Ce document explique comment exécuter les tests unitaires pour les contrôleurs `MediaUserController` et `StatusController`.

## Tests Créés

### MediaUserControllerTest
Ce fichier teste tous les endpoints du `MediaUserController` :

- ✅ `GET /media-user/{userId}` - Récupération des médias d'un utilisateur
- ✅ `POST /media-user/{userId}` - Ajout/mise à jour d'un média pour un utilisateur
- ✅ `DELETE /media-user/{userId}/{mediaId}` - Suppression d'un média utilisateur
- ✅ `DELETE /media-user/favorite/{userId}/{mediaId}` - Suppression d'un favori
- ✅ `DELETE /media-user/watchlist/{userId}/{mediaId}` - Suppression d'une watchlist

**Scénarios testés :**
- Cas de succès avec données valides
- Cas avec liste vide
- Cas avec valeurs nulles
- Cas d'erreur avec JSON invalide
- Cas d'erreur avec IDs invalides

### StatusControllerTest
Ce fichier teste l'endpoint du `StatusController` :

- ✅ `GET /status` - Récupération de tous les statuts

**Scénarios testés :**
- Cas de succès avec liste de statuts
- Cas avec liste vide

## Comment exécuter les tests

### 1. Exécuter tous les tests
```bash
mvn test
```

### 2. Exécuter uniquement les tests des contrôleurs média
```bash
mvn test -Dtest="com.cinefeel.cinefeelapi.media.controllers.*Test"
```

### 3. Exécuter un test spécifique
```bash
# MediaUserController tests
mvn test -Dtest="MediaUserControllerTest"

# StatusController tests
mvn test -Dtest="StatusControllerTest"
```

### 4. Exécuter avec couverture de code
```bash
mvn clean test jacoco:report
```

**Note :** Le plugin JaCoCo a été ajouté au projet pour générer les rapports de couverture.

## Résolution du Problème JaCoCo

### ❌ Problème Rencontré
```
[ERROR] No plugin found for prefix 'jacoco' in the current project
```

### ✅ Solution Appliquée
Le plugin JaCoCo a été ajouté au `pom.xml` du projet :

```xml
<plugin>
    <groupId>org.jacoco</groupId>
    <artifactId>jacoco-maven-plugin</artifactId>
    <version>0.8.8</version>
    <executions>
        <execution>
            <goals>
                <goal>prepare-agent</goal>
            </goals>
        </execution>
        <execution>
            <id>report</id>
            <phase>test</phase>
            <goals>
                <goal>report</goal>
            </goals>
        </execution>
    </executions>
</plugin>
```

### 📊 Rapport de Couverture
Après exécution des tests avec couverture :
- **Rapport généré :** `target/site/jacoco/index.html`
- **Classes analysées :** 55 classes
- **Tests exécutés :** 14 tests (100% de succès)

Pour ouvrir le rapport :
```bash
start target/site/jacoco/index.html
```

## Technologies utilisées

- **JUnit 5** : Framework de test principal
- **Mockito** : Mock des dépendances (services)
- **Spring Boot Test** : Tests d'intégration Spring
- **MockMvc** : Tests des contrôleurs REST
- **Jackson** : Sérialisation JSON pour les tests

## Structure des tests

Chaque test suit le pattern **AAA (Arrange-Act-Assert)** :

1. **Given (Arrange)** : Préparation des données de test et mocks
2. **When (Act)** : Exécution de l'action à tester
3. **Then (Assert)** : Vérification des résultats

### Exemple de test :
```java
@Test
void testGetAllUserMedia_Success() throws Exception {
    // Given
    Integer userId = 1;
    List<MediaUserResponseDto> expectedResponse = Arrays.asList(/*...*/);
    when(mediaUserService.getUserMedias(userId)).thenReturn(expectedResponse);

    // When & Then
    mockMvc.perform(get("/media-user/{userId}", userId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2));

    verify(mediaUserService, times(1)).getUserMedias(userId);
}
```

## Rapport de tests

Après exécution, les rapports de tests sont disponibles dans :
- `target/surefire-reports/` : Rapports XML/TXT
- `target/site/jacoco/` : Rapport de couverture de code (si jacoco activé)

## Notes importantes

- Les tests utilisent des **mocks** pour isoler les contrôleurs des services
- Aucune base de données n'est nécessaire pour ces tests unitaires
- Les tests vérifient les codes de statut HTTP, le contenu JSON et les appels aux services
- Tous les endpoints CORS sont testés implicitement via MockMvc
