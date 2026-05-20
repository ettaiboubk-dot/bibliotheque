package ma.toubkalit.bibliotheque.config;

import ma.toubkalit.bibliotheque.model.*;
import ma.toubkalit.bibliotheque.repository.AuteurRepository;
import ma.toubkalit.bibliotheque.repository.EmpruntRepository;
import ma.toubkalit.bibliotheque.repository.LivreRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;

@Configuration
public class DataLoader {

    private final AuteurRepository auteurRepository;
    private final LivreRepository livreRepository;
    private final EmpruntRepository empruntRepository;

    public DataLoader(AuteurRepository auteurRepository, LivreRepository livreRepository,
                      EmpruntRepository empruntRepository) {
        this.auteurRepository = auteurRepository;
        this.livreRepository = livreRepository;
        this.empruntRepository = empruntRepository;
    }

    public CommandLineRunner seed() {
        return args -> {
            if (auteurRepository.count() > 0) return;

            Auteur hugo     = auteurRepository.save(new Auteur("Victor Hugo",       "Française"));
            Auteur camus    = auteurRepository.save(new Auteur("Albert Camus",      "Française"));
            Auteur orwell   = auteurRepository.save(new Auteur("George Orwell",     "Britannique"));
            Auteur hawking  = auteurRepository.save(new Auteur("Stephen Hawking",   "Britannique"));
            Auteur martin   = auteurRepository.save(new Auteur("Robert C. Martin",  "Américaine"));
            Auteur saint    = auteurRepository.save(new Auteur("A. de Saint-Exupéry","Française"));

            Livre l1 = creerLivre("Les Misérables",     "9782070409228", Categorie.ROMAN,        LocalDate.of(1862,4,3),  hugo,    true);
            Livre l2 = creerLivre("L'Étranger",         "9782070360024", Categorie.ROMAN,        LocalDate.of(1942,5,19), camus,   true);
            Livre l3 = creerLivre("La Peste",           "9782070360420", Categorie.ROMAN,        LocalDate.of(1947,6,10), camus,   true);
            Livre l4 = creerLivre("1984",               "9780451524935", Categorie.ROMAN,        LocalDate.of(1949,6,8),  orwell,  true);
            Livre l5 = creerLivre("La Ferme des animaux","9780451526342",Categorie.ROMAN,        LocalDate.of(1945,8,17), orwell,  true);
            Livre l6 = creerLivre("Une brève histoire du temps","9782081263895",Categorie.SCIENCE,LocalDate.of(1988,4,1), hawking, true);
            Livre l7 = creerLivre("Clean Code",         "9780132350884", Categorie.INFORMATIQUE, LocalDate.of(2008,8,1),  martin,  true);
            Livre l8 = creerLivre("Clean Architecture", "9780134494166", Categorie.INFORMATIQUE, LocalDate.of(2017,9,20), martin,  true);
            Livre l9 = creerLivre("Le Petit Prince",    "9782070612758", Categorie.JEUNESSE,     LocalDate.of(1943,4,6),  saint,   true);

            // Emprunts simulant l'activité (passés, présents, retards)
            creerEmprunt(l1, "Yassine A.", LocalDate.now().minusDays(40), LocalDate.now().minusDays(26), LocalDate.now().minusDays(25), StatutEmprunt.RETOURNE);
            creerEmprunt(l2, "Salma M.",   LocalDate.now().minusDays(35), LocalDate.now().minusDays(21), LocalDate.now().minusDays(18), StatutEmprunt.RETOURNE); // retard léger
            creerEmprunt(l4, "Karim B.",   LocalDate.now().minusDays(20), LocalDate.now().minusDays(6),  null,                          StatutEmprunt.EN_RETARD);
            creerEmprunt(l7, "Imane K.",   LocalDate.now().minusDays(10), LocalDate.now().plusDays(4),   null,                          StatutEmprunt.EN_COURS);
            creerEmprunt(l8, "Hamza R.",   LocalDate.now().minusDays(5),  LocalDate.now().plusDays(9),   null,                          StatutEmprunt.EN_COURS);
            creerEmprunt(l3, "Nadia E.",   LocalDate.now().minusDays(60), LocalDate.now().minusDays(46), LocalDate.now().minusDays(40), StatutEmprunt.RETOURNE); // retard
            creerEmprunt(l5, "Yassine A.", LocalDate.now().minusDays(80), LocalDate.now().minusDays(66), LocalDate.now().minusDays(65), StatutEmprunt.RETOURNE);

            // Synchroniser disponibilité avec emprunts en cours
            l4.setDisponible(false);
            l7.setDisponible(false);
            l8.setDisponible(false);
            livreRepository.save(l4);
            livreRepository.save(l7);
            livreRepository.save(l8);
        };
    }

    private Livre creerLivre(String titre, String isbn, Categorie c, LocalDate parution, Auteur a, boolean dispo) {
        Livre l = new Livre();
        l.setTitre(titre);
        l.setIsbn(isbn);
        l.setCategorie(c);
        l.setDateParution(parution);
        l.setAuteur(a);
        l.setDisponible(dispo);
        return livreRepository.save(l);
    }

    private void creerEmprunt(Livre livre, String emprunteur, LocalDate emprunt, LocalDate prevue,
                              LocalDate reelle, StatutEmprunt statut) {
        Emprunt e = new Emprunt();
        e.setLivre(livre);
        e.setEmprunteur(emprunteur);
        e.setDateEmprunt(emprunt);
        e.setDateRetourPrevue(prevue);
        e.setDateRetourReelle(reelle);
        e.setStatut(statut);
        empruntRepository.save(e);
    }

    @org.springframework.context.annotation.Bean
    public CommandLineRunner runSeed() {
        return seed();
    }
}
