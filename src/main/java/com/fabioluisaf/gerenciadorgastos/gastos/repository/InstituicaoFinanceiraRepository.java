package com.fabioluisaf.gerenciadorgastos.gastos.repository;

import com.fabioluisaf.gerenciadorgastos.gastos.model.pagamento.InstituicaoFinanceira;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InstituicaoFinanceiraRepository
    extends JpaRepository<InstituicaoFinanceira, UUID> {

  boolean existsByNomeIgnoreCase(String nome);

  boolean existsByNomeIgnoreCaseAndIdNot(String nome, UUID id);
}
