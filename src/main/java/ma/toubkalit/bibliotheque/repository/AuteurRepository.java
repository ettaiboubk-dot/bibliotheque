package ma.toubkalit.bibliotheque.repository;

import ma.toubkalit.bibliotheque.model.Auteur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AuteurRepository extends JpaRepository<Auteur, Long> {

    List<Auteur> findAllByOrderByNomAsc();

    List<Auteur> findByNomContainingIgnoreCase(String nom);
}
