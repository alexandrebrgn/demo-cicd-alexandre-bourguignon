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

### 5 — Le badge


