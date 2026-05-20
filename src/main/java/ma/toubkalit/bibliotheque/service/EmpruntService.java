package ma.toubkalit.bibliotheque.service;

import ma.toubkalit.bibliotheque.model.Emprunt;
import ma.toubkalit.bibliotheque.model.Livre;
import ma.toubkalit.bibliotheque.model.StatutEmprunt;
import ma.toubkalit.bibliotheque.repository.EmpruntRepository;
import ma.toubkalit.bibliotheque.repository.LivreRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class EmpruntService {

    private final EmpruntRepository empruntRepository;
    private final LivreRepository livreRepository;

    public EmpruntService(EmpruntRepository empruntRepository, LivreRepository livreRepository) {
        this.empruntRepository = empruntRepository;
        this.livreRepository = livreRepository;
    }

    public List<Emprunt> findAll() {
        // On rafraîchit le statut "EN_RETARD" calculé pour les emprunts en cours dépassés
        actualiserRetards();
        return empruntRepository.findAllByOrderByDateEmpruntDesc();
    }

    public Emprunt findById(Long id) {
        return empruntRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Emprunt introuvable : " + id));
    }

    /**
     * Création d'un emprunt : le livre devient indisponible automatiquement.
     */
    public Emprunt creer(Emprunt emprunt) {
        Livre livre = livreRepository.findById(emprunt.getLivre().getId())
                .orElseThrow(() -> new IllegalArgumentException("Livre introuvable"));

        if (!livre.isDisponible()) {
            throw new IllegalStateException("Le livre « " + livre.getTitre() + " » n'est pas disponible.");
        }

        if (emprunt.getDateEmprunt() == null) emprunt.setDateEmprunt(LocalDate.now());
        if (emprunt.getDateRetourPrevue() == null) emprunt.setDateRetourPrevue(LocalDate.now().plusDays(14));
        emprunt.setStatut(StatutEmprunt.EN_COURS);
        emprunt.setLivre(livre);

        livre.setDisponible(false);
        livreRepository.save(livre);

        return empruntRepository.save(emprunt);
    }

    /**
     * Marque un emprunt comme retourné : le livre redevient disponible.
     */
    public Emprunt retourner(Long id) {
        Emprunt e = findById(id);
        if (e.getStatut() == StatutEmprunt.RETOURNE) {
            return e; // déjà retourné
        }
        e.setDateRetourReelle(LocalDate.now());
        e.setStatut(StatutEmprunt.RETOURNE);
        Livre l = e.getLivre();
        l.setDisponible(true);
        livreRepository.save(l);
        return empruntRepository.save(e);
    }

    public void delete(Long id) {
        Emprunt e = findById(id);
        if (e.getStatut() == StatutEmprunt.EN_COURS || e.getStatut() == StatutEmprunt.EN_RETARD) {
            // libérer le livre
            Livre l = e.getLivre();
            l.setDisponible(true);
            livreRepository.save(l);
        }
        empruntRepository.deleteById(id);
    }

    public List<Emprunt> rechercher(StatutEmprunt statut, LocalDate debut, LocalDate fin) {
        actualiserRetards();
        return empruntRepository.rechercher(statut, debut, fin);
    }

    /** Met à jour le statut EN_RETARD pour les emprunts en cours dont la date prévue est dépassée. */
    public void actualiserRetards() {
        LocalDate today = LocalDate.now();
        List<Emprunt> retards = empruntRepository.findEnRetard(today);
        for (Emprunt e : retards) {
            if (e.getStatut() != StatutEmprunt.EN_RETARD) {
                e.setStatut(StatutEmprunt.EN_RETARD);
                empruntRepository.save(e);
            }
        }
    }
}
