package com.fabioluisaf.gerenciadorgastos.gastos.service;

import com.fabioluisaf.gerenciadorgastos.gastos.dto.request.CompraParceladaBody;
import com.fabioluisaf.gerenciadorgastos.gastos.exception.ValoresParcelasInvalidosException;
import com.fabioluisaf.gerenciadorgastos.gastos.model.CompraParcelada;
import com.fabioluisaf.gerenciadorgastos.gastos.model.Gasto;
import com.fabioluisaf.gerenciadorgastos.gastos.model.pagamento.Fatura;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.IntStream;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ParcelamentoComponent {

  private final MetodoPagamentoService metodoPagamentoService;
  private final FaturaService faturaService;

  public Parcelamento planejar(CompraParceladaBody dados) {
    validarValores(dados);

    final var metodo =
        metodoPagamentoService.buscarCreditoPorId(
            dados.metodoPagamentoId(), "COMPRA_PARCELADA_EXIGE_CREDITO");
    final var periodoInicial =
        faturaService.resolverPeriodo(metodo, dados.data(), dados.faturaPeriodo());
    final List<Fatura> faturas =
        IntStream.range(0, dados.quantidadeParcelas())
            .mapToObj(indice ->
                faturaService.obterOuCriar(metodo.getId(), periodoInicial.plusMonths(indice)))
            .toList();

    return new Parcelamento(dados, metodo, faturas);
  }

  public CompraParcelada aplicar(CompraParcelada compra, Parcelamento parcelamento) {
    final var dados = parcelamento.dados();
    final var parcelas = compra.getParcelas();

    for (int numero = parcelas.size() + 1; numero <= dados.quantidadeParcelas(); numero++) {
      parcelas.add(Gasto.parcela(compra, numero));
    }

    final var valores =
        dados.valoresParcelas() == null ? dividirIgualmente(compra) : dados.valoresParcelas();

    for (final var parcela : parcelas) {
      final var indice = parcela.getNumeroParcela() - 1;

      parcela.alterarValor(valores.get(indice));
      parcela.marcarRealizado(dados.estaRealizada());
      parcela.aplicarDadosDaCompra(
          dados.data(),
          dados.nome(),
          dados.categoria(),
          parcelamento.metodo(),
          parcelamento.faturas().get(indice),
          dados.descricao());
    }

    return compra;
  }

  private void validarValores(CompraParceladaBody dados) {
    final var valores = dados.valoresParcelas();

    if (valores == null) {
      return;
    }

    if (valores.size() != dados.quantidadeParcelas()) {
      throw new ValoresParcelasInvalidosException("QUANTIDADE_VALORES_PARCELAS_INVALIDA");
    }

    final var soma = valores.stream().reduce(BigDecimal.ZERO, BigDecimal::add);

    if (soma.compareTo(dados.valorTotal()) != 0) {
      throw new ValoresParcelasInvalidosException("SOMA_PARCELAS_DIFERENTE_DO_TOTAL");
    }
  }

  private List<BigDecimal> dividirIgualmente(CompraParcelada compra) {
    final var quantidade = compra.getParcelas().size();
    final var valorParcela =
        compra.getValorTotal().divide(BigDecimal.valueOf(quantidade), 2, RoundingMode.DOWN);
    final var valorPrimeiraParcela =
        compra.getValorTotal().subtract(valorParcela.multiply(BigDecimal.valueOf(quantidade - 1L)));

    return IntStream.range(0, quantidade)
        .mapToObj(indice -> indice == 0 ? valorPrimeiraParcela : valorParcela)
        .toList();
  }
}
