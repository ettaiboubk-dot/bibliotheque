package ma.toubkalit.bibliotheque.repository;

import ma.toubkalit.bibliotheque.model.Categorie;
import ma.toubkalit.bibliotheque.model.Livre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LivreRepository extends JpaRepository<Livre, Long> {

    List<Livre> findAllByOrderByTitreAsc();

    long countByDisponibleTrue();

    long countByDisponibleFalse();

    /**
     * Recherche multi-critères : catégorie, auteur, disponibilité.
     * Tous les paramètres sont optionnels (null = ignoré).
     */
    @Query("""
            SELECT l FROM Livre l
            WHERE (:categorie IS NULL OR l.categorie = :categorie)
              AND (:auteurId  IS NULL OR l.auteur.id = :auteurId)
              AND (:disponible IS NULL OR l.disponible = :disponible)
              AND (:q IS NULL OR LOWER(l.titre) LIKE LOWER(CONCAT('%', :q, '%')))
            ORDER BY l.titre ASC
            """)
    List<Livre> rechercher(@Param("categorie") Categorie categorie,
                           @Param("auteurId") Long auteurId,
                           @Param("disponible") Boolean disponible,
                           @Param("q") String q);
}
