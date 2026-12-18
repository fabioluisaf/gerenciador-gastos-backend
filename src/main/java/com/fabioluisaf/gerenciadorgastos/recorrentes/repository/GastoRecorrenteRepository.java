package com.fabioluisaf.gerenciadorgastos.recorrentes.repository;

import com.fabioluisaf.gerenciadorgastos.recorrentes.model.GastoRecorrente;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface GastoRecorrenteRepository extends JpaRepository<GastoRecorrente, UUID> {

  @EntityGraph(attributePaths = {"metodoPagamento", "metodoPagamento.instituicaoFinanceira"})
  List<GastoRecorrente> findAllByOrderByNome();

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select r from GastoRecorrente r where r.id = :id")
  Optional<GastoRecorrente> buscarBloqueando(UUID id);

  boolean existsByMetodoPagamentoId(UUID metodoPagamentoId);
}
