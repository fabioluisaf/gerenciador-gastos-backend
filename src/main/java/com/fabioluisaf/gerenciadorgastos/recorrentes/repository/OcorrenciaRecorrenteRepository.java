package com.fabioluisaf.gerenciadorgastos.recorrentes.repository;

import com.fabioluisaf.gerenciadorgastos.recorrentes.model.OcorrenciaRecorrente;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface OcorrenciaRecorrenteRepository extends JpaRepository<OcorrenciaRecorrente, UUID> {

  @Query("select o from OcorrenciaRecorrente o left join fetch o.gasto order by o.data desc")
  List<OcorrenciaRecorrente> listarTodas();

  @Query(
      """
          select o from OcorrenciaRecorrente o left join fetch o.gasto
          where o.recorrente.id = :recorrenteId
          order by o.data desc
      """)
  List<OcorrenciaRecorrente> listarPorRecorrente(UUID recorrenteId);

  Optional<OcorrenciaRecorrente> findByRecorrenteIdAndData(UUID recorrenteId, LocalDate data);

  boolean existsByGastoId(UUID gastoId);
}
