package ma.toubkalit.bibliotheque.model;

public enum Categorie {
    ROMAN("Roman"),
    SCIENCE("Science"),
    HISTOIRE("Histoire"),
    INFORMATIQUE("Informatique"),
    POESIE("Poésie"),
    JEUNESSE("Jeunesse"),
    BIOGRAPHIE("Biographie"),
    AUTRE("Autre");

    private final String libelle;

    Categorie(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
