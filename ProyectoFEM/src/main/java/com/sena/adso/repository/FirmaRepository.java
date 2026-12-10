package com.sena.adso.repository;

import com.sena.adso.model.Firma;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FirmaRepository extends JpaRepository<Firma, Long> {

    Firma findFirstByDocTipoAndReferenciaIdAndFirmanteOrderByEnviadoElDesc(
            String docTipo, Integer referenciaId, String firmante);

    boolean existsByDocTipoAndReferenciaIdAndFirmanteAndEstado(
            String docTipo, Integer referenciaId, String firmante, String estado);
}
