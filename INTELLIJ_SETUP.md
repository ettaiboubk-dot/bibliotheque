# 🛠️ Configuration IntelliJ IDEA — Pas-à-pas

> Ce projet est configuré pour s'ouvrir et tourner immédiatement dans IntelliJ IDEA
> (Community ou Ultimate). Aucune installation Maven externe n'est nécessaire :
> IntelliJ embarque Maven.

---

## ✅ Pré-requis

- **IntelliJ IDEA** 2023.1+ (déjà installé chez toi)
- **JDK 17** (Eclipse Temurin 17.0.18 confirmé installé)
- Connexion Internet (pour télécharger les dépendances Maven la première fois)

---

## 🚀 Étape 1 — Ouvrir le projet

1. Lancer **IntelliJ IDEA**
2. Sur l'écran d'accueil : `Open` (ou `File → Open` si déjà ouvert)
3. Naviguer vers `C:\Users\dell\Desktop\mini-projet\bibliotheque`
4. **Important** : sélectionner le **dossier `bibliotheque`** (qui contient `pom.xml`),
   pas le dossier parent `mini-projet`
5. Cliquer **OK**

IntelliJ détecte automatiquement le `pom.xml` et propose **« Open as Project »**
ou **« Trust and Open Project »** → **accepter**.

---

## 📦 Étape 2 — Import Maven (automatique)

Dès l'ouverture, en bas à droite tu verras :
- *Synchronizing Maven projects…*
- *Resolving dependencies…*

Ça prend **2 à 5 minutes la première fois** (téléchargement de Spring Boot, Hibernate,
Thymeleaf, H2…). Une barre de progression s'affiche en bas.

> 💡 Si IntelliJ ne déclenche pas l'import : clic-droit sur `pom.xml` →
> **Add as Maven Project** ou **Maven → Reload Project**.

---

## ☕ Étape 3 — Vérifier le SDK Java

1. `File → Project Structure...` (`Ctrl+Alt+Shift+S`)
2. Onglet **Project**
3. **SDK** : sélectionner `temurin-17` (ou créer si absent)
4. **Language level** : `17 - Sealed types, ...`
5. **Apply** → **OK**

---

## ▶️ Étape 4 — Lancer l'application

Le projet contient déjà **deux configurations de lancement prêtes à l'emploi**
(dossier `.run/`). Elles apparaissent automatiquement en haut à droite d'IntelliJ
dans le menu déroulant des configurations :

| Configuration | Utilisation |
|---|---|
| **`BibliothequeApplication`** | Lance directement la classe `main` (Spring Boot) — **recommandé** |
| **`Maven - spring-boot:run`** | Lance via le goal Maven `spring-boot:run` |

### Pour lancer :
1. Sélectionner **`BibliothequeApplication`** dans le menu déroulant en haut
2. Cliquer sur le bouton **▶** (ou raccourci `Shift + F10`)
3. Attendre dans la console : `Started BibliothequeApplication in X.XXX seconds`
4. Ouvrir le navigateur : **http://localhost:8080**

> 💡 **Alternative manuelle** : ouvrir `BibliothequeApplication.java` →
> cliquer sur le ▶ vert dans la marge à côté de la méthode `main`.

---

## 🗄️ Étape 5 — Console H2 (optionnel)

Pour inspecter la base en mémoire pendant que l'app tourne :

1. Naviguer vers **http://localhost:8080/h2-console**
2. Vérifier les paramètres :
   - **JDBC URL** : `jdbc:h2:mem:bibliodb`
   - **User Name** : `sa`
   - **Password** : *(vide)*
3. **Connect** → exécuter du SQL : `SELECT * FROM livres;`

---

## 🔌 Étape 6 — Plugins IntelliJ recommandés (pas obligatoires)

Si IntelliJ Ultimate : ces plugins sont déjà inclus.
Si IntelliJ Community : tu peux installer :

- **Spring Boot Assistant** (gratuit, communauté)
- **Thymeleaf** (auto-completion dans les `.html`)
- **Lombok** (présent au cas où)

`File → Settings → Plugins → Marketplace` → rechercher → installer → redémarrer.

---

## 🐛 Dépannage

| Problème | Solution |
|---|---|
| « Cannot resolve symbol... » partout | `View → Tool Windows → Maven` → bouton **🔄 Reload All Maven Projects** |
| Port 8080 occupé | Modifier `server.port=8081` dans `application.properties`, ou tuer le process : `Stop-Process -Name java -Force` |
| Java 17 introuvable | `Project Structure` → `SDKs` → **+** → `Download JDK` → choisir `Eclipse Temurin 17` |
| Les pages affichent un cache vieux | Désactivé par défaut (`spring.thymeleaf.cache=false`) ; sinon `Ctrl+F5` dans le navigateur |
| La base est vide | Le `DataLoader` ne s'exécute que si la base est vide. La base étant en RAM, elle se recrée à chaque démarrage avec les données. |

---

## 📁 Fichiers de configuration créés

```
bibliotheque/
├── .run/
│   ├── BibliothequeApplication.run.xml       ← Run config principale (▶ Run)
│   └── Maven - spring-boot run.run.xml       ← Alternative via Maven
├── .editorconfig                              ← Style de code uniforme
├── .gitignore
├── pom.xml                                    ← Détecté automatiquement par IntelliJ
└── README.md / DOCUMENTATION.md / INTELLIJ_SETUP.md
```

> Les configurations dans `.run/` sont **versionnées** : si tu pousses sur Git,
> tes camarades les retrouveront.

---

## 🎬 Récapitulatif vidéo-style

```
1. File → Open → bibliotheque/
2. Trust Project
3. ⏳ Attendre import Maven (1ère fois : 2-5 min)
4. Sélectionner « BibliothequeApplication » dans le menu en haut
5. Cliquer ▶
6. Ouvrir http://localhost:8080
7. 🎉 Profiter
```

Bon développement !
