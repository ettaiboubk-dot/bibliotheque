# 📘 Documentation détaillée — Mini-projet Thymeleaf : Gestion de Bibliothèque

> Module : **Développement JakartaEE : Spring**  
> Sujet : **Système de gestion d'une bibliothèque**
> Stack : **Spring Boot 3 · Thymeleaf · Spring Data JPA · H2 · Bootstrap 5**

---

## Table des matières

1. [Objectif du projet](#1-objectif-du-projet)
2. [Architecture générale (MVC)](#2-architecture-générale-mvc)
3. [Stack technique et dépendances](#3-stack-technique-et-dépendances)
4. [Configuration (`application.properties`)](#4-configuration-applicationproperties)
5. [Modèle de données — Entités JPA](#5-modèle-de-données--entités-jpa)
6. [Couche Repository](#6-couche-repository)
7. [Couche Service (logique métier)](#7-couche-service-logique-métier)
8. [Couche Controller (Spring MVC)](#8-couche-controller-spring-mvc)
9. [Vues Thymeleaf](#9-vues-thymeleaf)
10. [Configuration Web (Converters)](#10-configuration-web-converters)
11. [DataLoader (jeu de données initial)](#11-dataloader-jeu-de-données-initial)
12. [Fonctionnalités détaillées](#12-fonctionnalités-détaillées)
13. [Cycle de vie d'un emprunt](#13-cycle-de-vie-dun-emprunt)
14. [Statistiques — détail des calculs](#14-statistiques--détail-des-calculs)
15. [Lancement & utilisation](#15-lancement--utilisation)
16. [Difficultés rencontrées & solutions](#16-difficultés-rencontrées--solutions)
17. [Pistes d'extension](#17-pistes-dextension)

---

## 1. Objectif du projet

Le sujet (extrait du PDF de cours) est :

> *Système de gestion d'une bibliothèque. Il permet d'enregistrer les livres, les
> auteurs et les emprunts, de suivre la disponibilité et de mesurer l'activité
> (retards, popularité des auteurs).*

### Cahier des charges (résumé)

| Catégorie | Spécification |
|---|---|
| **Entités** | `Livre(id, titre, isbn, categorie, dateParution, disponible, auteur)` · `Auteur(id, nom, nationalite)` · `Emprunt(id, dateEmprunt, dateRetourPrevue, dateRetourReelle, statut, livre)` |
| **Relations** | Un `Livre` appartient à un `Auteur` (`@ManyToOne`) — un `Auteur` possède plusieurs `Livre` (`@OneToMany(mappedBy="auteur")`) — un `Emprunt` référence un `Livre` (`@ManyToOne`) |
| **CRUD** | Gérer le catalogue, suivre les emprunts/retours, marquer disponible / indisponible |
| **Filtrage** | Livres : par catégorie, auteur, disponibilité — Emprunts : par statut, par période |
| **Statistiques** | Nombre d'emprunts par mois — auteurs les plus empruntés — taux de retard |

Toutes ces exigences sont implémentées dans le projet.

---

## 2. Architecture générale (MVC)

L'application suit une **architecture en couches** classique Spring :

```
┌────────────────────────────────────────────────────────────┐
│              VUES Thymeleaf (HTML + Bootstrap)             │
│   home, livres/*, auteurs/*, emprunts/*, statistiques      │
└──────────────────────────┬─────────────────────────────────┘
                           │ Model (attributs)
┌──────────────────────────▼─────────────────────────────────┐
│        CONTROLLERS  (Spring MVC — @Controller)             │
│   HomeC, LivreC, AuteurC, EmpruntC, StatistiqueC           │
└──────────────────────────┬─────────────────────────────────┘
                           │
┌──────────────────────────▼─────────────────────────────────┐
│        SERVICES (logique métier — @Service @Transactional) │
│   LivreS, AuteurS, EmpruntS, StatistiqueS                  │
└──────────────────────────┬─────────────────────────────────┘
                           │
┌──────────────────────────▼─────────────────────────────────┐
│        REPOSITORIES (Spring Data JPA — JpaRepository)      │
└──────────────────────────┬─────────────────────────────────┘
                           │ JPA / Hibernate
┌──────────────────────────▼─────────────────────────────────┐
│        BASE H2 (en mémoire)                                │
└────────────────────────────────────────────────────────────┘
```

### Pourquoi cette séparation ?

- **Controller** : reçoit les requêtes HTTP, prépare le `Model`, choisit la vue.
  Il **ne contient aucune logique métier**.
- **Service** : encapsule les règles métier (ex : « créer un emprunt rend le livre
  indisponible »), gère les transactions (`@Transactional`).
- **Repository** : se charge uniquement de l'accès aux données (CRUD + requêtes JPQL).
- **View (Thymeleaf)** : affiche les données sans calcul métier.

---

## 3. Stack technique et dépendances

Fichier `pom.xml` :

| Dépendance | Rôle |
|---|---|
| `spring-boot-starter-web` | Tomcat embarqué + Spring MVC |
| `spring-boot-starter-thymeleaf` | Moteur de templates HTML |
| `spring-boot-starter-data-jpa` | JPA + Hibernate |
| `spring-boot-starter-validation` | Validation Jakarta (`@NotBlank`, `@NotNull`) |
| `h2` | Base de données en mémoire (zéro install) |
| `lombok` | Optionnel (non utilisé, getters/setters explicites) |
| `spring-boot-devtools` | Hot-reload pendant le développement |
| Bootstrap 5 + Bootstrap Icons | UI moderne via CDN |

Version Spring Boot : **3.3.4** · Java : **17**

---

## 4. Configuration (`application.properties`)

```properties
# Base H2 en mémoire
spring.datasource.url=jdbc:h2:mem:bibliodb;DB_CLOSE_DELAY=-1;MODE=LEGACY
spring.datasource.username=sa
spring.datasource.password=

# JPA : recrée le schéma à chaque démarrage
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.open-in-view=true     # Permet à Thymeleaf de lire les collections lazy

# Console H2 web (http://localhost:8080/h2-console)
spring.h2.console.enabled=true

# Cache Thymeleaf désactivé (utile en développement)
spring.thymeleaf.cache=false
server.port=8080
```

> 💡 **`open-in-view=true`** : par défaut Spring Boot l'active. Il garde la session
> Hibernate ouverte pendant le rendu de la vue, ce qui permet à Thymeleaf de lire
> les collections déclarées en `LAZY` (ex : `auteur.livres`). C'est pratique pour
> un projet pédagogique. En production, on préfèrerait `false` + `JOIN FETCH`.

---

## 5. Modèle de données — Entités JPA

### 5.1 `Auteur` (table `auteurs`)

```java
@Entity @Table(name = "auteurs")
public class Auteur {
    @Id @GeneratedValue(strategy = IDENTITY)
    private Long id;

    @NotBlank @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String nom;

    @Size(max = 60)
    @Column(length = 60)
    private String nationalite;

    @OneToMany(mappedBy = "auteur", cascade = CascadeType.ALL)
    private List<Livre> livres = new ArrayList<>();
}
```

- **`@OneToMany(mappedBy = "auteur")`** : la relation est portée par le champ
  `auteur` de `Livre` (côté propriétaire). C'est la convention bidirectionnelle
  exigée par le sujet.
- `cascade = ALL` permet la cascade lors de la suppression (mais on bloque la
  suppression si l'auteur a des livres pour préserver les données — voir service).

### 5.2 `Livre` (table `livres`)

```java
@Entity @Table(name = "livres")
public class Livre {
    @Id @GeneratedValue(strategy = IDENTITY)
    private Long id;

    @NotBlank @Size(max = 200)
    @Column(nullable = false, length = 200)
    private String titre;

    @Column(length = 20, unique = true)
    private String isbn;

    @Enumerated(EnumType.STRING)
    private Categorie categorie;          // Enum : ROMAN, SCIENCE, ...

    private LocalDate dateParution;
    private boolean disponible = true;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "auteur_id")
    @NotNull
    private Auteur auteur;
}
```

- **`@ManyToOne` vers `Auteur`** : un livre a **un seul** auteur. Conforme au sujet.
- `@Enumerated(STRING)` : la catégorie est stockée en texte (lisible en SQL),
  pas en `ORDINAL` (qui casse si on ajoute une valeur).
- `unique = true` sur ISBN : intégrité métier.
- `disponible` est synchronisé automatiquement par le service `EmpruntService`.

### 5.3 `Emprunt` (table `emprunts`)

```java
@Entity @Table(name = "emprunts")
public class Emprunt {
    @Id @GeneratedValue(strategy = IDENTITY)
    private Long id;

    @NotNull private LocalDate dateEmprunt;
    @NotNull private LocalDate dateRetourPrevue;
    private LocalDate dateRetourReelle;   // null tant que pas retourné

    @Enumerated(EnumType.STRING)
    private StatutEmprunt statut = EN_COURS;  // EN_COURS, RETOURNE, EN_RETARD

    @ManyToOne(optional = false)
    @JoinColumn(name = "livre_id", nullable = false)
    @NotNull
    private Livre livre;

    private String emprunteur;            // Nom libre de l'emprunteur

    @Transient
    public boolean isEnRetard() { ... }   // Méthode utilitaire (non persistée)
}
```

- **`@ManyToOne` vers `Livre`** : un emprunt référence **un seul** livre.
  Conforme au sujet.
- `@Transient` : `isEnRetard()` est calculée, jamais persistée.
- Champ `emprunteur` ajouté pour identifier qui emprunte (le sujet ne le
  demandait pas mais c'est utile en pratique).

### 5.4 Enums

```java
public enum Categorie {
    ROMAN, SCIENCE, HISTOIRE, INFORMATIQUE, POESIE, JEUNESSE, BIOGRAPHIE, AUTRE;
    // chaque valeur a un libellé pour l'affichage
}

public enum StatutEmprunt { EN_COURS, RETOURNE, EN_RETARD; }
```

### 5.5 Schéma relationnel généré

```
+----------+         +----------+         +-----------+
| auteurs  |1───────*|  livres  |1───────*| emprunts  |
+----------+         +----------+         +-----------+
| id       |         | id       |         | id        |
| nom      |         | titre    |         | livre_id  |─┐
| national.|         | isbn     |         | dateEmpr. │ │
+----------+         | categ.   |         | dateRetP. │ │
                     | dateP.   │         | dateRetR. │ │
                     | dispo    │         | statut    │ │
                     | auteur_id│─────────│ emprunteur│ │
                     +----------+         +───────────+ │
                                                        │
                              FK livre_id ──────────────┘
```

---

## 6. Couche Repository

Trois interfaces qui héritent de `JpaRepository<T, Long>` (Spring Data JPA fournit
automatiquement `save`, `findById`, `findAll`, `delete`, etc.).

### 6.1 `AuteurRepository`

```java
List<Auteur> findAllByOrderByNomAsc();
List<Auteur> findByNomContainingIgnoreCase(String nom);
```

Spring Data déduit la requête SQL **du nom de la méthode** (Query Method).

### 6.2 `LivreRepository`

Méthode-clé : la **recherche multi-critères** combinée :

```java
@Query("""
    SELECT l FROM Livre l
    WHERE (:categorie IS NULL OR l.categorie = :categorie)
      AND (:auteurId  IS NULL OR l.auteur.id = :auteurId)
      AND (:disponible IS NULL OR l.disponible = :disponible)
      AND (:q IS NULL OR LOWER(l.titre) LIKE LOWER(CONCAT('%', :q, '%')))
    ORDER BY l.titre ASC
""")
List<Livre> rechercher(Categorie categorie, Long auteurId, Boolean disponible, String q);
```

> **Pattern** « *paramètre null = ignoré* » : un seul query method permet
> tous les filtres en cascade. Pas besoin de Specification ou de
> QueryDSL pour un mini-projet.

### 6.3 `EmpruntRepository`

Méthodes spécialisées pour les **statistiques** :

```java
// Recherche par statut + intervalle de dates
@Query("...") List<Emprunt> rechercher(StatutEmprunt s, LocalDate debut, LocalDate fin);

// Détecter automatiquement les emprunts en retard
@Query("SELECT e FROM Emprunt e WHERE e.statut = EN_COURS AND e.dateRetourPrevue < :today")
List<Emprunt> findEnRetard(LocalDate today);

// Stats : nb emprunts par mois (requête native pour formater la date)
@Query(value = "SELECT FORMATDATETIME(date_emprunt,'yyyy-MM'), COUNT(*) ... GROUP BY ...", nativeQuery = true)
List<Object[]> countByMois();

// Stats : top auteurs (JPQL avec JOIN)
@Query("SELECT a.nom, COUNT(e) FROM Emprunt e JOIN e.livre l JOIN l.auteur a GROUP BY a.nom ORDER BY COUNT(e) DESC")
List<Object[]> topAuteurs();
```

> 💡 `Object[]` est utilisé pour des résultats de type *tuple* (colonne1, colonne2).
> Une projection DTO serait plus propre mais plus verbeuse pour 2 champs.

---

## 7. Couche Service (logique métier)

### 7.1 `LivreService`

Méthodes simples : `findAll`, `findById`, `save`, `delete`. Plus :

- `toggleDisponibilite(id)` : bascule la dispo (utilisé par le bouton dans la liste).
- `rechercher(...)` : délègue au repo.

### 7.2 `AuteurService`

- `delete(id)` **refuse** si l'auteur a des livres associés
  → empêche les orphelins. C'est une règle métier, donc dans le service.

### 7.3 `EmpruntService` (le plus riche)

Trois opérations métier critiques :

#### a) `creer(Emprunt)` — créer un emprunt

```java
1. Charger le livre (vérifier qu'il existe)
2. SI livre.disponible = false → IllegalStateException
3. Forcer dateEmprunt = aujourd'hui si null
4. Forcer dateRetourPrevue = aujourd'hui + 14 jours si null
5. Statut = EN_COURS
6. livre.disponible = false  ← effet de bord important
7. Sauvegarder
```

#### b) `retourner(id)` — marquer comme retourné

```java
1. Si déjà RETOURNE → noop
2. dateRetourReelle = aujourd'hui
3. statut = RETOURNE
4. livre.disponible = true  ← libère le livre
```

#### c) `actualiserRetards()` — recalcule le statut EN_RETARD

```java
Pour chaque emprunt EN_COURS dont dateRetourPrevue < aujourd'hui :
    statut = EN_RETARD
```

Appelée à chaque listing/recherche pour avoir des stats fraîches.

### 7.4 `StatistiqueService`

Trois calculs :

| Stat | Formule |
|---|---|
| Emprunts par mois | `countByMois()` (group by `yyyy-MM`) |
| Top auteurs | `topAuteurs()` (group by `auteur.nom`, order desc, limit 5) |
| **Taux de retard** | `(retoursEnRetard + EN_RETARD actuels) / total` × 100 |

```java
@Transactional
public double tauxRetard() {
    empruntService.actualiserRetards();
    long retards = empruntRepository.countRetoursEnRetard()
                 + empruntRepository.countByStatut(EN_RETARD);
    long total = empruntRepository.count();
    return total == 0 ? 0.0 : (retards * 100.0) / total;
}
```

---

## 8. Couche Controller (Spring MVC)

### 8.1 Convention REST-like (avec POST pour mutations)

| URL | Méthode | Action |
|---|---|---|
| `GET  /livres`             | Liste avec filtres optionnels (`?categorie=...&auteurId=...&disponible=true&q=...`) |
| `GET  /livres/nouveau`     | Formulaire de création |
| `GET  /livres/{id}`        | Détail |
| `GET  /livres/{id}/modifier` | Formulaire d'édition |
| `POST /livres/enregistrer` | Création / mise à jour |
| `POST /livres/{id}/supprimer` | Suppression |
| `POST /livres/{id}/toggle` | Bascule disponibilité |

Même pattern pour `/auteurs/...` et `/emprunts/...`.

### 8.2 Validation

```java
@PostMapping("/enregistrer")
public String save(@Valid @ModelAttribute("livre") Livre livre,
                   BindingResult br, Model model, RedirectAttributes ra) {
    if (br.hasErrors()) {
        // Recharger les listes pour le formulaire
        model.addAttribute("auteurs", auteurService.findAll());
        return "livres/form";   // Réafficher le formulaire avec les erreurs
    }
    livreService.save(livre);
    ra.addFlashAttribute("success", "Livre ajouté.");
    return "redirect:/livres";  // Pattern POST-Redirect-GET
}
```

- `@Valid` déclenche la validation Bean Validation.
- `BindingResult` capture les erreurs (sinon Spring lève une exception).
- `RedirectAttributes` permet de passer un message flash après un redirect.

### 8.3 Pattern POST-Redirect-GET

Toutes les mutations renvoient un `redirect:/...` après traitement → empêche
les **doubles soumissions** lors du F5 du navigateur.

---

## 9. Vues Thymeleaf

### 9.1 Layout réutilisable (`fragments/layout.html`)

```html
<head th:fragment="head(title)">...</head>
<nav th:fragment="navbar">...</nav>
<div th:fragment="alerts">
    <div th:if="${success}" class="alert alert-success">...</div>
    <div th:if="${error}"   class="alert alert-danger">...</div>
</div>
<footer th:fragment="footer">...</footer>
```

Chaque page utilise :
```html
<head th:replace="~{fragments/layout :: head('Titre')}"></head>
<nav  th:replace="~{fragments/layout :: navbar}"></nav>
<div  th:replace="~{fragments/layout :: alerts}"></div>
```

### 9.2 Expressions Thymeleaf utilisées

| Syntaxe | Rôle |
|---|---|
| `${...}` | Variable du modèle |
| `*{...}` | Champ de l'objet du `th:object` (formulaires) |
| `@{/livres/{id}(id=${l.id})}` | URL générée (URL expressions) |
| `~{fragment :: nom}` | Inclusion d'un fragment |
| `#temporals.format(date,'dd/MM/yyyy')` | Formatage de date |
| `#numbers.formatDecimal(taux, 1, 2)` | Formatage décimal |
| `#fields.hasErrors('nom')` | Test d'erreur de validation |
| `th:each`, `th:if`, `th:switch/case`, `th:replace`, `th:field`, `th:errors` | Directives standard |

### 9.3 Filtres conservés dans le formulaire

Quand l'utilisateur filtre, on **réinjecte les valeurs** dans le formulaire pour
qu'elles persistent :

```java
model.addAttribute("fCategorie", categorie);
model.addAttribute("fQ", q);
```
```html
<input name="q" th:value="${fQ}">
<option th:value="${c}" th:selected="${fCategorie != null and fCategorie.name() == c.name()}">
```

### 9.4 Statistiques — graphiques en CSS pur

Plutôt qu'une lib externe, on dessine des **barres horizontales** en CSS :

```html
<div class="bar"
     th:style="'width:' + (${entry.value} * 100 / ${maxMois}) + '%'"></div>
```

`maxMois` est calculé dans le controller (avec un Stream Java) puis passé au modèle.

---

## 10. Configuration Web (Converters)

Quand un `<select th:field="*{auteur}">` envoie l'`id` choisi, Spring doit
convertir la chaîne `"3"` en entité `Auteur`. On fournit donc deux converters :

```java
@Configuration
public class WebConfig implements WebMvcConfigurer {
    public void addFormatters(FormatterRegistry registry) {
        registry.addConverter(new Converter<String, Auteur>() {
            public Auteur convert(String s) {
                return s.isBlank() ? null : auteurRepo.findById(Long.valueOf(s)).orElse(null);
            }
        });
        registry.addConverter(new Converter<String, Livre>() { /* idem */ });
    }
}
```

Sans ça, Spring renverrait une erreur de binding sur les formulaires.

---

## 11. DataLoader (jeu de données initial)

`DataLoader` (annoté `@Configuration`) déclare un `CommandLineRunner` qui s'exécute
au démarrage et insère :

- **6 auteurs** : Hugo, Camus, Orwell, Hawking, Robert C. Martin, Saint-Exupéry
- **9 livres** classiques (Les Misérables, 1984, Clean Code, ...)
- **7 emprunts** simulant l'activité passée et présente :
  - 4 retours (dont 2 en retard)
  - 2 emprunts en cours
  - 1 emprunt en retard

→ Au premier chargement, l'utilisateur voit **immédiatement** des données
réalistes (catalogue, dispo synchronisée, stats par mois et top auteurs).

Le seed n'est exécuté que **si la base est vide** (`if (auteurRepository.count() > 0) return;`)
→ idempotent.

---

## 12. Fonctionnalités détaillées

### ✅ CRUD Livres
- Liste paginée par tri alphabétique
- Création / modification (formulaire validé)
- Suppression avec confirmation JS
- **Bouton « bascule disponibilité »** (action POST `/livres/{id}/toggle`)

### ✅ CRUD Auteurs
- Liste avec **compteur de livres** par auteur
- Création / modification
- Suppression bloquée si livres associés (message d'erreur)

### ✅ CRUD Emprunts
- Création : **seuls les livres disponibles** apparaissent dans le `<select>`
- Bouton « **Retour** » : enregistre la date de retour et libère le livre
- Suppression : si l'emprunt était en cours, le livre est libéré

### 🔍 Filtrage Livres (URL `/livres?...`)
- Recherche libre sur le titre (`q`)
- Catégorie (`categorie`)
- Auteur (`auteurId`)
- Disponibilité (`disponible=true|false`)
- Cumulables tous ensemble

### 🔍 Filtrage Emprunts (URL `/emprunts?...`)
- Statut (`statut=EN_COURS|EN_RETARD|RETOURNE`)
- Période (`debut=YYYY-MM-DD&fin=YYYY-MM-DD`)

### 📊 Statistiques (`/statistiques`)
- 4 cartes synthèse : total · en cours · en retard · taux de retard %
- Histogramme **emprunts par mois** (`yyyy-MM`)
- Top 5 **auteurs les plus empruntés**

---

## 13. Cycle de vie d'un emprunt

```
   ┌─────────────┐  POST /emprunts/enregistrer
   │   CRÉER     │──────────────────────────────────┐
   └─────────────┘                                  │
                                                    ▼
                                         ┌──────────────────┐
                                         │   EN_COURS       │
                                         │ livre.dispo=false│
                                         └────────┬─────────┘
                                                  │
                ┌─────── dateRetourPrevue dépassée ┤
                ▼                                  │
       ┌──────────────┐   POST /emprunts/{id}/     │
       │  EN_RETARD   │       retourner            │
       └──────┬───────┘ ◄──────────────────────────┘
              │                                    │
              │  POST /emprunts/{id}/retourner     │
              ▼                                    ▼
                          ┌───────────────────────────┐
                          │      RETOURNE             │
                          │  livre.dispo=true         │
                          │  dateRetourReelle=now     │
                          └───────────────────────────┘
```

**Invariant clé** : `livre.disponible == false` ⇔ il existe un emprunt actif
(EN_COURS ou EN_RETARD) sur ce livre. Maintenu par `EmpruntService` à chaque
création / retour / suppression.

---

## 14. Statistiques — détail des calculs

### 14.1 Emprunts par mois (`countByMois`)

Requête **native** (H2) pour formater la date :

```sql
SELECT FORMATDATETIME(date_emprunt, 'yyyy-MM') AS mois,
       COUNT(*) AS total
FROM emprunts
GROUP BY mois
ORDER BY mois ASC;
```

Résultat : `[("2026-03", 2), ("2026-04", 5), ...]` → affiché en barres.

### 14.2 Top auteurs (`topAuteurs`)

Requête **JPQL** avec doubles `JOIN` :

```jpql
SELECT a.nom, COUNT(e)
FROM Emprunt e JOIN e.livre l JOIN l.auteur a
GROUP BY a.nom
ORDER BY COUNT(e) DESC
```

Limite à 5 dans le service (`Math.min(5, list.size())`).

### 14.3 Taux de retard

```
tauxRetard (%) =  (retours_arrivés_en_retard + emprunts_actuellement_EN_RETARD) × 100
                  ─────────────────────────────────────────────────────────────
                                       total_emprunts
```

- *retours arrivés en retard* = emprunts avec `dateRetourReelle > dateRetourPrevue`
- *emprunts actuellement EN_RETARD* = emprunts en cours dont la date prévue est dépassée
- `actualiserRetards()` est appelé avant le calcul pour rafraîchir les statuts

---

## 15. Lancement & utilisation

### Étape 1 — Ouvrir dans IntelliJ

`File → Open → bibliotheque/` → IntelliJ détecte le `pom.xml` et propose le
**chargement Maven**. Accepter, attendre le téléchargement.

### Étape 2 — Lancer

Ouvrir `BibliothequeApplication.java` → cliquer sur ▶ → `Run`.

Logs attendus :
```
Started BibliothequeApplication in X.XXX seconds
Tomcat started on port 8080
```

### Étape 3 — Naviguer

| URL | Description |
|---|---|
| http://localhost:8080/                | Tableau de bord (4 cartes statistiques) |
| http://localhost:8080/livres          | Catalogue avec filtres |
| http://localhost:8080/auteurs         | Liste des auteurs |
| http://localhost:8080/emprunts        | Liste des emprunts |
| http://localhost:8080/statistiques    | Statistiques visuelles |
| http://localhost:8080/h2-console      | Console SQL (JDBC URL : `jdbc:h2:mem:bibliodb`) |

### Étape 4 — Scénario de test rapide

1. Aller sur `/livres`, filtrer par catégorie *Informatique* → voit 2 livres
2. Cliquer **Nouveau livre** → créer un livre → retour à la liste avec message vert
3. Aller sur `/emprunts/nouveau` → choisir un livre, soumettre
4. Aller sur `/livres` → le livre est marqué *Indisponible*
5. Aller sur `/emprunts` → cliquer **Retour** → livre redevient *Disponible*
6. Aller sur `/statistiques` → voir le mois courant incrémenté

---

## 16. Difficultés rencontrées & solutions

| Problème | Cause | Solution |
|---|---|---|
| **`LazyInitializationException`** sur `auteur.livres` dans la vue | Session Hibernate fermée avant rendu de la vue (`open-in-view=false`) | Activer `spring.jpa.open-in-view=true` (acceptable en projet pédagogique) |
| `<select th:field="*{auteur}">` ne se bindait pas | Spring ne sait pas convertir `String → Auteur` | Implémenter `Converter<String, Auteur>` dans `WebConfig` |
| `#aggregates.max(map.values())` → `EL1004E` | `LinkedHashMap.LinkedValues` n'est pas reconnu comme tableau de Number | Calculer le max dans le **controller** et le passer au modèle |
| Bind d'enum dans le formulaire (Catégorie) | Cas particulier | `th:value="${c}"` avec `th:selected="${fCategorie != null and fCategorie.name() == c.name()}"` |
| Empêcher la double création par F5 | Re-soumission du POST | Pattern **POST-Redirect-GET** systématique |

---

## 17. Pistes d'extension

Idées pour aller plus loin :

- **Authentification** Spring Security (rôles ADMIN / BIBLIOTHECAIRE / LECTEUR)
- **Entité Membre** dédiée avec adresse, email, historique d'emprunts
- **Pagination** des listes (Spring Data `Pageable`)
- **Export CSV / PDF** des emprunts
- **API REST** `/api/v1/...` parallèle (avec `@RestController`)
- **Tests** : `@SpringBootTest`, `@WebMvcTest`, `@DataJpaTest`
- **Internationalisation** (i18n) : FR / EN
- **Notifications** email à J-2 avant échéance d'un emprunt
- **Migration H2 → PostgreSQL** (changer juste la config + driver)

---

## 📌 En résumé

Ce mini-projet implémente **intégralement** le cahier des charges du sujet 1
(« Gestion de Bibliothèque ») du cours **JakartaEE : Spring** :

- ✅ **3 entités** avec relations `@ManyToOne` / `@OneToMany(mappedBy=...)`
- ✅ **CRUD complet** sur Livres, Auteurs, Emprunts
- ✅ **Marquage disponible/indisponible** automatique et manuel
- ✅ **Filtrage** Livres (catégorie, auteur, dispo) et Emprunts (statut, période)
- ✅ **Statistiques** : par mois, top auteurs, taux de retard
- ✅ Architecture **MVC en couches** propre (Controller → Service → Repository → Entity)
- ✅ Validation Bean Validation, gestion d'erreurs, messages flash
- ✅ UI moderne avec Bootstrap 5 + Bootstrap Icons
- ✅ Données de démo, console H2, hot-reload via DevTools

> Ouvrez le projet dans IntelliJ, lancez `BibliothequeApplication`, et
> visitez **http://localhost:8080**. Tout est prêt. 🎉
