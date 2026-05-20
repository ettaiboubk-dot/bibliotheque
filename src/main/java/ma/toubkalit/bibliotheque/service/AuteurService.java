package ma.toubkalit.bibliotheque.service;

import ma.toubkalit.bibliotheque.model.Auteur;
import ma.toubkalit.bibliotheque.repository.AuteurRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class AuteurService {

    private final AuteurRepository auteurRepository;

    public AuteurService(AuteurRepository auteurRepository) {
        this.auteurRepository = auteurRepository;
    }

    public List<Auteur> findAll() {
        return auteurRepository.findAllByOrderByNomAsc();
    }

    public Auteur findById(Long id) {
        return auteurRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Auteur introuvable : " + id));
    }

    public Auteur save(Auteur auteur) {
        return auteurRepository.save(auteur);
    }

    public void delete(Long id) {
        Auteur a = findById(id);
        if (a.getLivres() != null && !a.getLivres().isEmpty()) {
            throw new IllegalStateException(
                    "Impossible de supprimer : l'auteur possède " + a.getLivres().size() + " livre(s).");
        }
        auteurRepository.deleteById(id);
    }
}
