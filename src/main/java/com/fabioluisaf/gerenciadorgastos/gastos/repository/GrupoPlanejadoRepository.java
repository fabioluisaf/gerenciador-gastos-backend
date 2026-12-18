package com.fabioluisaf.gerenciadorgastos.gastos.repository;

import com.fabioluisaf.gerenciadorgastos.gastos.model.GrupoPlanejado;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GrupoPlanejadoRepository extends JpaRepository<GrupoPlanejado, UUID> {}
