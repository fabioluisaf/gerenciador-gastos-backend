package com.fabioluisaf.gerenciadorgastos.contas.repository;

import com.fabioluisaf.gerenciadorgastos.contas.model.Usuario;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, UUID> {

  Optional<Usuario> findByProvedorAndSujeito(String provedor, String sujeito);

  Optional<Usuario> findFirstByProvedor(String provedor);
}
