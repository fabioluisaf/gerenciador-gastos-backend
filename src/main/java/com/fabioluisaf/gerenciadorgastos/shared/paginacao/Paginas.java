package com.fabioluisaf.gerenciadorgastos.shared.paginacao;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

public final class Paginas {

  private Paginas() {}

  public static <T> Page<T> paginar(List<T> itens, Pageable pageable) {
    if (pageable.isUnpaged()) {
      return new PageImpl<>(itens, pageable, itens.size());
    }

    final var inicio = (int) Math.min(pageable.getOffset(), itens.size());
    final var fim = Math.min(inicio + pageable.getPageSize(), itens.size());

    return new PageImpl<>(itens.subList(inicio, fim), pageable, itens.size());
  }
}
