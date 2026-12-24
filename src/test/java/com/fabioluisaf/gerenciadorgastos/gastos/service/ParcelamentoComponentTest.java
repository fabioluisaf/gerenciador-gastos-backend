package com.fabioluisaf.gerenciadorgastos.gastos.service;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.fabioluisaf.gerenciadorgastos.gastos.dto.request.criacao.CriarCompraParceladaBody;
import com.fabioluisaf.gerenciadorgastos.gastos.model.CompraParcelada;
import com.fabioluisaf.gerenciadorgastos.gastos.model.Gasto;
import com.fabioluisaf.gerenciadorgastos.gastos.model.pagamento.Fatura;
import com.fabioluisaf.gerenciadorgastos.gastos.model.pagamento.InstituicoesTeste;
import com.fabioluisaf.gerenciadorgastos.gastos.model.pagamento.MetodoPagamento;
import com.fabioluisaf.gerenciadorgastos.gastos.model.pagamento.TipoMetodoPagamento;
import com.fabioluisaf.gerenciadorgastos.gastos.model.pagamento.metodos.Credito;
import com.fabioluisaf.gerenciadorgastos.shared.model.IdsTeste;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ParcelamentoComponentTest {

  @Test
  void resolveFaturasAntesDeAssociarParcelasEAplicaCadaUmaAoMesCorrespondente() {
    final var faturaService = mock(FaturaService.class);
    final var metodo = MetodoPagamento.criar(TipoMetodoPagamento.CREDITO, 31, 7);
    IdsTeste.definir(metodo, UUID.randomUUID());
    metodo.setInstituicaoFinanceira(InstituicoesTeste.nubank());
    final var primeiraFatura = new Fatura();
    final var segundaFatura = new Fatura();
    when(faturaService.obterOuCriar(metodo.getId(), YearMonth.of(2024, 1)))
        .thenReturn(primeiraFatura);
    when(faturaService.obterOuCriar(metodo.getId(), YearMonth.of(2024, 2)))
        .thenReturn(segundaFatura);
    final var primeira = Gasto.parcela(null, 1);
    primeira.alterarValor(BigDecimal.ONE);
    final var segunda = Gasto.parcela(null, 2);
    segunda.alterarValor(BigDecimal.ONE);
    final var parcelas = List.of(primeira, segunda);
    final var compra = new CompraParcelada();
    compra.getParcelas().addAll(parcelas);
    final var metodoPagamentoService = mock(MetodoPagamentoService.class);
    final var dados =
        new CriarCompraParceladaBody(
            LocalDate.of(2024, 1, 31),
            "Compra",
            new BigDecimal("2"),
            2,
            "Casa",
            metodo.getId(),
            null,
            null,
            List.of(BigDecimal.ONE, BigDecimal.ONE));
    when(metodoPagamentoService.buscarCreditoPorId(
            metodo.getId(), "COMPRA_PARCELADA_EXIGE_CREDITO"))
        .thenReturn((Credito) metodo);
    when(faturaService.resolverPeriodo(metodo, dados.data(), null))
        .thenReturn(YearMonth.of(2024, 1));
    final var component = new ParcelamentoComponent(metodoPagamentoService, faturaService);

    component.aplicar(compra, component.planejar(dados));

    assertSame(metodo, primeira.getMetodoPagamento());
    assertSame(metodo, segunda.getMetodoPagamento());
    assertSame(primeiraFatura, primeira.getFatura());
    assertSame(segundaFatura, segunda.getFatura());
  }
}
