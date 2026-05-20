package ma.toubkalit.bibliotheque.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

@Entity
@Table(name = "emprunts")
public class Emprunt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "date_emprunt", nullable = false)
    @NotNull
    private LocalDate dateEmprunt;

    @Column(name = "date_retour_prevue", nullable = false)
    @NotNull
    private LocalDate dateRetourPrevue;

    @Column(name = "date_retour_reelle")
    private LocalDate dateRetourReelle;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutEmprunt statut = StatutEmprunt.EN_COURS;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "livre_id", nullable = false)
    @NotNull(message = "Le livre est obligatoire")
    private Livre livre;

    /** Nom de l'emprunteur (libre, optionnel - pour identifier qui a emprunté) */
    @Column(length = 120)
    private String emprunteur;

    public Emprunt() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public LocalDate getDateEmprunt() { return dateEmprunt; }
    public void setDateEmprunt(LocalDate dateEmprunt) { this.dateEmprunt = dateEmprunt; }
    public LocalDate getDateRetourPrevue() { return dateRetourPrevue; }
    public void setDateRetourPrevue(LocalDate dateRetourPrevue) { this.dateRetourPrevue = dateRetourPrevue; }
    public LocalDate getDateRetourReelle() { return dateRetourReelle; }
    public void setDateRetourReelle(LocalDate dateRetourReelle) { this.dateRetourReelle = dateRetourReelle; }
    public StatutEmprunt getStatut() { return statut; }
    public void setStatut(StatutEmprunt statut) { this.statut = statut; }
    public Livre getLivre() { return livre; }
    public void setLivre(Livre livre) { this.livre = livre; }
    public String getEmprunteur() { return emprunteur; }
    public void setEmprunteur(String emprunteur) { this.emprunteur = emprunteur; }

    /** Indique si l'emprunt est en retard (en cours et date prévue dépassée). */
    @Transient
    public boolean isEnRetard() {
        if (dateRetourReelle != null) {
            return dateRetourReelle.isAfter(dateRetourPrevue);
        }
        return statut == StatutEmprunt.EN_COURS && LocalDate.now().isAfter(dateRetourPrevue);
    }
}
