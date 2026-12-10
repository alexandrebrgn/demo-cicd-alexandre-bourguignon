## TP 07

### 2 - Le workflow minimal

```markdown
   | Run     | Heure | Durée | Lien du run |
   | ------- | ----- | ----- | ----------- |
   | prévu   |14:39|3 minutes |-|
   | 1er run |14 et quelques|29 secondes| [run n°1](https://github.com/alexandrebrgn/demo-cicd-alexandre-bourguignon/actions/runs/48072677299/attempts/1)|
   | 2e run  |14 et quelques|21 secondes|[run n°2](https://github.com/alexandrebrgn/demo-cicd-alexandre-bourguignon/actions/runs/48072677299)|
```

1er run
```bash
maven cache is not found
```

2ème run 
```bash
Cache restored successfully
Cache restored from key: setup-java-Linux-x64-maven-d487742443d557c93d7fb93a80484cbf4450c57ce808688bc68ea41629cddc6f
```

### 3 — La matrice

6.

![img.png](journal-img/img.png)

7.

```bash
Failed to execute goal org.apache.maven.plugins:maven-compiler-plugin:3.15.0:compile (default-compile) on project demo-cicd: Fatal error compiling: error: release version 25 not supported 
```

La 21 ne pourra pas compiler car antérieure à la version 25, au contraire de la 25 qui peut compiler un projet en 21

### 4 — L'artifact

9.

```bash
{"version":"0.1.0-SNAPSHOT"}
```
10.

```yaml
      - if: matrix.java == '25'
        uses: actions/upload-artifact@v7
        with:
          name: demo-cicd-jar
          path: target/demo-cicd-*.ja
```

*Je change le run anciennement `- run: mvn -B verify` en `- run: ./mvnw --strict-checksums verify` car le job me donné un état validé alors que non en fait ça devrait pas voila quoi*

```bash
couleur du job : rouge
build (25)
No files were found with the provided path: target/demo-cicd-*.ja. No artifacts will be uploaded.
```

![img2.png](journal-img/img2.png)

## Pour aller plus loin

Concurrency fonctionne et le fait d'ajouter un os fait refaire tous les build sur le nouveau OS donc on passe de 2 build à 4 builds et génère en plus 1 nouvel artefact

![img.png](journal-img/img4.png)

___

## TP 08

1. Il y a 3 tests.
    - 1 : `parse reads MAJOR.MINOR.PATCH`
      - Préparé : Une version au format sémantique qui n'a pas énormément d'importance (que ce soit 1.4.2 ou 2.1.15)
      - Executé : des assertEquals
      - Vérifié : si les versions majeurs, mineure et patch correspondent bien
    - 2 : `a feature resets the patch`
      - Préparé : Une version au format sémantique avec un la version mineur incrémentée
      - Executé : un assertEquals
      - Vérifié : si on passe de 1.4.2 et 1.5.0
    - 3 : `versions compare number by number, not as text`
      - Préparé : -
      - Executé : un assertTrue
      - Vérifié : si 1.10.0 est supérieur à 1.9.0
    - 3 : `versions compare number by number, not as text`
      - Préparé : -
      - Executé : un assertThrows
      - Vérifié : si un Version.parse() de 1.4 renvoie bien une erreur

2.


   | Moment  | Tests | Couverture `Version` | Couverture `App` |
   | ------- | ----- | -------------------- | ---------------- |
   | étape 2 |4|72%|0%|
   | étape 6 |8|96%|0%|
   | étape 8 |9|100%|0%|


5. Je vois pas quoi que se soit à simplifier, je ne rassemblerais pas en une fonction pour ensuite l'appeler avec un paramètre (type: minor, major ou check), ça serait un peu moche avec les conditions en plus qui vont s'ajouter.

7. En voyant la ligne de l'étape 6, je vois pas trop le rapport entre la couverture des tests et le fait que ça puisse build, mais vu que les tests se passent bien (~96%), ça devrait passer étant donné que ça buildait déjà avant.
Résultat : `[INFO] All coverage checks have been met.`

8. Seul le catch(NumberFormatException) de parse n'était pas couvert

12. Premier pull request : j'ai qu'une seule erreur en 429 sur ubuntu-latest-21
Maintenant, chaque build fail 1 par 1 avec la même erreur : `[ERROR] Medium: Comparison of String parameter using == or != in org.sebsy.cicd.Version.sameText(String, String) [org.sebsy.cicd.Version] At Version.java:[line 59] ES_COMPARING_PARAMETER_STRING_WITH_EQ`

![img.png](journal-img/img5.png)

13. Tout pareil

![img.png](journal-img/img6.png)

18. La PR va afficher qu'elle ne peut pas merge car les 4 build ne passent pas, `Require status checks to pass` force le fait que ces rules doivent absolument passer pour pouvoir merge.

___

## TP 09

2. Docker réponds bien UP

3.

| Mesure                                        | Valeur |
| --------------------------------------------- | ------ |
| taille de `demo-cicd:local` (étape 3)         | 443 MB |
| taille de `maven:3.9-eclipse-temurin-25`      | 694 MB |
| contexte avant `.dockerignore` (étape 5)      | 15.16 kB (ancien builder : 3.28 MB) |
| contexte après `.dockerignore`                | 15.16 kB (ancien builder : 319.5 kB) |
| premier build en CI (étape 7)                 | 155s |
| second build en CI                            | 27s |
| visibilité du paquet à sa création (étape 12) | public |

4. Prédiction : modif de `App.java` -> `COPY src ./src` est la première à ne plus être CACHED, modif de `pom.xml` -> `COPY pom.xml .`, et tout ce qui suit est refait (donc le `go-offline` aussi).
Résultat : c'est bien ça, le build après modif du pom prend 37 s de plus à cause du `go-offline` qui retélécharge tout.

9. Erreur Dockerfile smoketest

```bash
curl: (22) The requested URL returned error: 503
Error: /health KO
Error: Process completed with exit code 1.
```

11.

Tags : `sha-ab90357` `main`

12.

/health  -> {"status":"UP"}
/version -> {"version":"0.1.0-SNAPSHOT"}

___

## TP 10

1.

```bash
ed142fd0673e97e23eac54620cfb913e5ce36c25	refs/tags/v0.36.0^{}
```

2. La plus grave : Log4Shell

```bash
│ org.apache.logging.log4j:log4j-core (app.jar) │ CVE-2021-44228 │ CRITICAL │ fixed  │ 2.14.1            │ 2.15.0, 2.3.1, 2.12.2 │ log4j-core: Remote code execution in Log4j 2.x when logs   │
```

5. Je pense effectvement qu'il repassera au vert, car toutes les erreurs relevés concernait ce package.
Finalement il en restait :(

```bash
┌──────────┬─────────────────┬──────────┬────────┬───────────────────┬──────────────────┬──────────────────────────────────────────────────────────────┐
│ Library  │  Vulnerability  │ Severity │ Status │ Installed Version │  Fixed Version   │                            Title                             │
├──────────┼─────────────────┼──────────┼────────┼───────────────────┼──────────────────┼──────────────────────────────────────────────────────────────┤
│ libc-bin │ CVE-2026-136270 │ HIGH     │ fixed  │ 2.39-0ubuntu8.12  │ 2.39-0ubuntu8.13 │ The OUTPUT_CHARSET environment variable is not sanitized and │
│          │                 │          │        │                   │                  │ is passed ...                                                │
│          │                 │          │        │                   │                  │ https://avd.aquasec.com/nvd/cve-2026-136270                  │
├──────────┤                 │          │        │                   │                  │                                                              │
│ libc6    │                 │          │        │                   │                  │                                                              │
│          │                 │          │        │                   │                  │                                                              │
│          │                 │          │        │                   │                  │                                                              │
├──────────┤                 │          │        │                   │                  │                                                              │
│ locales  │                 │          │        │                   │                  │                                                              │
│          │                 │          │        │                   │                  │                                                              │
│          │                 │          │        │                   │                  │                                                              │
└──────────┴─────────────────┴──────────┴────────┴───────────────────┴──────────────────┴──────────────────────────────────────────────────────────────┘
```

Elles viennent toutes du système de l'image de base (`eclipse-temurin:25-jre-noble`, donc Ubuntu Noble) : `libc-bin`, `libc6` et `locales`, pas de notre code ni d'une dépendance Maven.

7. Run echo '### Trivy : image de base (non bloquant)' >> "$GITHUB_STEP_SUMMARY"
   echo '### Trivy : image de base (non bloquant)' >> "$GITHUB_STEP_SUMMARY"
   echo '```' >> "$GITHUB_STEP_SUMMARY"
  cat trivy-os.txt >> "$GITHUB_STEP_SUMMARY"
  echo '```' >> "$GITHUB_STEP_SUMMARY"
   shell: /usr/bin/bash -e {0}
   env:
   IMAGE: ghcr.io/alexandrebrgn/demo-cicd-alexandre-bourguignon

9.

![img.png](journal-img/img8.png)

