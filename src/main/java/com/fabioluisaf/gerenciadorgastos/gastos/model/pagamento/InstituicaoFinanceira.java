package com.fabioluisaf.gerenciadorgastos.gastos.model.pagamento;

import com.fabioluisaf.gerenciadorgastos.contas.model.EntidadeDaConta;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "instituicoes_financeiras")
@Getter
@NoArgsConstructor
public class InstituicaoFinanceira extends EntidadeDaConta {

  public static final int TAMANHO_MAXIMO_ICONE = 1024 * 1024;

  @Column(nullable = false)
  private String nome;

  @Column(length = TAMANHO_MAXIMO_ICONE)
  private byte[] icone;

  @Column(name = "icone_tipo", length = 100)
  private String iconeTipo;

  @Column(length = 7)
  private String cor;

  public InstituicaoFinanceira(String nome) {
    this.nome = nome;
  }

  public InstituicaoFinanceira(String nome, String cor) {
    this.nome = nome;
    this.cor = cor;
  }

  public void alterar(String nome, String cor) {
    this.nome = nome;
    this.cor = cor;
  }

  public boolean possuiIcone() {
    return icone != null;
  }

  public void atualizarIcone(byte[] conteudo, String tipo) {
    this.icone = conteudo;
    this.iconeTipo = conteudo == null ? null : tipo;
  }
}
