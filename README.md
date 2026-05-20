# 📚 Mini-projet Thymeleaf — Gestion de Bibliothèque

Application web **Spring Boot 3 + Thymeleaf + Spring Data JPA** réalisée dans le cadre du
cours **Développement JakartaEE : Spring**.

Elle permet de gérer une bibliothèque : **livres**, **auteurs**, **emprunts**, avec
filtrage multi-critères et statistiques d'activité.

> 📖 **Documentation détaillée** : voir [`DOCUMENTATION.md`](./DOCUMENTATION.md)

---

## ⚙️ Prérequis

- **JDK 17+** (testé avec Temurin 17.0.18)
- **Maven 3.6+** (ou IntelliJ IDEA qui en embarque un)

---

## ▶️ Lancer le projet

### Option 1 — Avec IntelliJ IDEA (recommandé)

1. `File` → `Open` → sélectionner le dossier `bibliotheque`
2. IntelliJ détecte automatiquement le `pom.xml` → cliquer sur **Load Maven Project**
3. Attendre le téléchargement des dépendances
4. Ouvrir `BibliothequeApplication.java` → bouton ▶ vert → `Run 'BibliothequeApplication'`

### Option 2 — En ligne de commande

```bash
mvn spring-boot:run
```

L'application est accessible sur 👉 **http://localhost:8080**

---

## 🗺️ URLs principales

| URL | Rôle |
|---|---|
| `/`              | Tableau de bord |
| `/livres`        | Catalogue des livres + filtres |
| `/auteurs`       | Liste des auteurs |
| `/emprunts`      | Liste des emprunts + filtres |
| `/statistiques`  | Stats (par mois, top auteurs, taux retard) |
| `/h2-console`    | Console H2 (jdbc: `jdbc:h2:mem:bibliodb`, user: `sa`) |

---

## 🧱 Stack technique

- Spring Boot 3.3.4
- Spring Web, Spring Data JPA, Spring Validation
- Thymeleaf
- H2 (base en mémoire)
- Bootstrap 5 + Bootstrap Icons (CDN)
- Java 17, Maven

---

## 📂 Arborescence

```
bibliotheque/
├── pom.xml
├── README.md
├── DOCUMENTATION.md
└── src/main/
    ├── java/ma/toubkalit/bibliotheque/
    │   ├── BibliothequeApplication.java
    │   ├── config/         → WebConfig, DataLoader
    │   ├── controller/     → Home, Livre, Auteur, Emprunt, Statistique
    │   ├── model/          → Auteur, Livre, Emprunt, enums
    │   ├── repository/     → AuteurRepository, LivreRepository, EmpruntRepository
    │   └── service/        → LivreService, AuteurService, EmpruntService, StatistiqueService
    └── resources/
        ├── application.properties
        ├── static/css/app.css
        └── templates/
            ├── home.html
            ├── statistiques.html
            ├── fragments/layout.html
            ├── auteurs/{list,form}.html
            ├── livres/{list,form,detail}.html
            └── emprunts/{list,form}.html
```

---

## ✅ Fonctionnalités

- **CRUD Auteurs** (créer, modifier, supprimer — refusé si livres associés)
- **CRUD Livres** + bascule **disponible / indisponible**
- **CRUD Emprunts** : créer un emprunt rend le livre indisponible automatiquement, le retour le rend à nouveau disponible
- **Filtrage Livres** : recherche par titre, catégorie, auteur, disponibilité
- **Filtrage Emprunts** : par statut (en cours, en retard, retourné), par période (date d'emprunt)
- **Statistiques** : nb d'emprunts par mois, top 5 auteurs les plus empruntés, taux de retard
- **Données de démo** chargées automatiquement au démarrage (6 auteurs, 9 livres, 7 emprunts)

---

## 📝 Auteur

Mini-projet réalisé pour le cours **Développement JakartaEE : Spring** — MLIA Edu / Toubkal IT — 2026.
