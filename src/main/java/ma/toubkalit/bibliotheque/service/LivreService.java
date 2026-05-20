package ma.toubkalit.bibliotheque.service;

import ma.toubkalit.bibliotheque.model.Categorie;
import ma.toubkalit.bibliotheque.model.Livre;
import ma.toubkalit.bibliotheque.repository.LivreRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class LivreService {

    private final LivreRepository livreRepository;

    public LivreService(LivreRepository livreRepository) {
        this.livreRepository = livreRepository;
    }

    public List<Livre> findAll() {
        return livreRepository.findAllByOrderByTitreAsc();
    }

    public Livre findById(Long id) {
        return livreRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Livre introuvable : " + id));
    }

    public Livre save(Livre livre) {
        return livreRepository.save(livre);
    }

    public void delete(Long id) {
        livreRepository.deleteById(id);
    }

    public Livre toggleDisponibilite(Long id) {
        Livre l = findById(id);
        l.setDisponible(!l.isDisponible());
        return livreRepository.save(l);
    }

    public List<Livre> rechercher(Categorie categorie, Long auteurId, Boolean disponible, String q) {
        String query = (q == null || q.isBlank()) ? null : q.trim();
        return livreRepository.rechercher(categorie, auteurId, disponible, query);
    }

    public long countDisponibles() { return livreRepository.countByDisponibleTrue(); }
    public long countIndisponibles() { return livreRepository.countByDisponibleFalse(); }
    public long countTotal() { return livreRepository.count(); }
}
