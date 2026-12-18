package com.fabioluisaf.gerenciadorgastos.contas.repository;

import com.fabioluisaf.gerenciadorgastos.contas.model.Compartilhamento;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompartilhamentoRepository
    extends JpaRepository<Compartilhamento, Compartilhamento.Chave> {

  @EntityGraph(attributePaths = "convidado")
  List<Compartilhamento> findByDonoIdOrderByConvidadoNome(UUID donoId);

  @EntityGraph(attributePaths = "dono")
  List<Compartilhamento> findByConvidadoIdOrderByDonoNome(UUID convidadoId);
}
