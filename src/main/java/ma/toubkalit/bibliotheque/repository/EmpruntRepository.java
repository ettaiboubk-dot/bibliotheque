package ma.toubkalit.bibliotheque.repository;

import ma.toubkalit.bibliotheque.model.Emprunt;
import ma.toubkalit.bibliotheque.model.StatutEmprunt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface EmpruntRepository extends JpaRepository<Emprunt, Long> {

    List<Emprunt> findAllByOrderByDateEmpruntDesc();

    /**
     * Filtrage des emprunts : statut + intervalle de dates (sur dateEmprunt).
     */
    @Query("""
            SELECT e FROM Emprunt e
            WHERE (:statut IS NULL OR e.statut = :statut)
              AND (:debut  IS NULL OR e.dateEmprunt >= :debut)
              AND (:fin    IS NULL OR e.dateEmprunt <= :fin)
            ORDER BY e.dateEmprunt DESC
            """)
    List<Emprunt> rechercher(@Param("statut") StatutEmprunt statut,
                             @Param("debut") LocalDate debut,
                             @Param("fin") LocalDate fin);

    long countByStatut(StatutEmprunt statut);

    /** Emprunts en cours dont la date prévue est dépassée (calcul du retard "vrai"). */
    @Query("""
            SELECT e FROM Emprunt e
            WHERE e.statut = ma.toubkalit.bibliotheque.model.StatutEmprunt.EN_COURS
              AND e.dateRetourPrevue < :today
            """)
    List<Emprunt> findEnRetard(@Param("today") LocalDate today);

    /**
     * Statistique : nombre d'emprunts groupés par mois (yyyy-MM).
     * Renvoie [yearMonth(String), count(Long)].
     */
    @Query(value = """
            SELECT FORMATDATETIME(e.date_emprunt, 'yyyy-MM') AS mois,
                   COUNT(*) AS total
            FROM emprunts e
            GROUP BY mois
            ORDER BY mois ASC
            """, nativeQuery = true)
    List<Object[]> countByMois();

    /**
     * Statistique : auteurs les plus empruntés (top N).
     * Renvoie [nomAuteur(String), count(Long)].
     */
    @Query("""
            SELECT a.nom, COUNT(e)
            FROM Emprunt e JOIN e.livre l JOIN l.auteur a
            GROUP BY a.nom
            ORDER BY COUNT(e) DESC
            """)
    List<Object[]> topAuteurs();

    /** Nombre d'emprunts dont le retour réel est postérieur à la date prévue. */
    @Query("""
            SELECT COUNT(e) FROM Emprunt e
            WHERE e.dateRetourReelle IS NOT NULL
              AND e.dateRetourReelle > e.dateRetourPrevue
            """)
    long countRetoursEnRetard();
}
