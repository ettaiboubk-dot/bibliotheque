package ma.toubkalit.bibliotheque.service;

import ma.toubkalit.bibliotheque.model.StatutEmprunt;
import ma.toubkalit.bibliotheque.repository.EmpruntRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class StatistiqueService {

    private final EmpruntRepository empruntRepository;
    private final EmpruntService empruntService;

    public StatistiqueService(EmpruntRepository empruntRepository, EmpruntService empruntService) {
        this.empruntRepository = empruntRepository;
        this.empruntService = empruntService;
    }

    /** Nombre d'emprunts par mois (clé "yyyy-MM" → nombre). */
    public Map<String, Long> empruntsParMois() {
        Map<String, Long> map = new LinkedHashMap<>();
        for (Object[] row : empruntRepository.countByMois()) {
            map.put((String) row[0], ((Number) row[1]).longValue());
        }
        return map;
    }

    /** Top auteurs les plus empruntés (nom → nombre). */
    public Map<String, Long> topAuteurs(int limit) {
        Map<String, Long> map = new LinkedHashMap<>();
        List<Object[]> rows = empruntRepository.topAuteurs();
        int n = Math.min(limit, rows.size());
        for (int i = 0; i < n; i++) {
            Object[] row = rows.get(i);
            map.put((String) row[0], ((Number) row[1]).longValue());
        }
        return map;
    }

    /**
     * Taux de retard = (retours en retard) / (total des emprunts terminés ou en retard).
     * Renvoie un pourcentage (0-100).
     */
    @Transactional
    public double tauxRetard() {
        empruntService.actualiserRetards();
        long retards = empruntRepository.countRetoursEnRetard()
                + empruntRepository.countByStatut(StatutEmprunt.EN_RETARD);
        long total = empruntRepository.count();
        if (total == 0) return 0.0;
        return (retards * 100.0) / total;
    }

    public long totalEmprunts() { return empruntRepository.count(); }
    public long enCours()       { return empruntRepository.countByStatut(StatutEmprunt.EN_COURS); }
    public long enRetard()      { return empruntRepository.countByStatut(StatutEmprunt.EN_RETARD); }
    public long retournes()     { return empruntRepository.countByStatut(StatutEmprunt.RETOURNE); }
}
