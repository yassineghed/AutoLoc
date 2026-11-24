package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.web.dto.ChiffreAffaireAgenceDTO;

import java.time.LocalDate;
import java.util.List;

public interface IContratRepository extends JpaRepository<Contrat, Long> {
    @Query("""
    select new tn.esprit.autoloc.web.dto.ChiffreAffaireAgenceDTO(
        a.idAgence, a.nom, sum(c.montantTotal)
    )
    from Contrat c
    join c.reservation r
    join r.vehicule v
    join v.agence a
    where c.valide = true
      and c.montantTotal is not null
    group by a.idAgence, a.nom
    order by a.idAgence
    """)
    List<ChiffreAffaireAgenceDTO> chiffreAffaireParAgence();

    @Query("""
    select c from Contrat c
    join c.reservation r
    where r.dateFin between :aujourdhui and :dateLimite
    order by r.dateFin
    """)
    List<Contrat> trouverContratsAEcheanceProche(
            @Param("aujourdhui") LocalDate aujourdhui,
            @Param("dateLimite") LocalDate dateLimite);
}