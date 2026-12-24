# Changelog

## 2.13.1
- Limpeza interna: criar e atualizar compra parcelada seguem o mesmo roteiro, e criar e atualizar gasto usam o mesmo corpo de requisição. Sem mudança na API nem no banco.

## 2.13.0
- `POST /compras-parceladas` aceita `gastoId`: o gasto à vista informado vira a primeira parcela da compra, com o mesmo id e o vínculo com o recorrente, e as outras parcelas são criadas. Recusa se o gasto já for parcela. Sem mudança no banco.

## 2.12.0
- Os gastos das listagens, da criação e da edição trazem `recorrente`: verdadeiro quando o gasto foi lançado por um recorrente ou vinculado a uma data dele. Vale também para os que já existem. Excluir o recorrente desfaz o vínculo, e o gasto volta a ser comum. Sem mudança no banco.

## 2.11.0
- `GET /previsao` aceita `inicio` (mês, como `2026-01`): a previsão começa nesse mês, com até 240 meses. Sem ele, continua do mês atual, com até 24. Sem mudança no banco.

## 2.10.0
- **Antes de publicar:** fazer backup do banco. A migração V19 cria a coluna `mes_planejado` em `gastos` e troca a regra que exigia data ou fatura.
- Gasto planejado sem data em Pix, débito ou boleto guarda o mês escolhido (`mesPlanejado`) e entra na listagem, nos totais, nos períodos e na previsão desse mês. No crédito, o mês continua vindo da fatura.
- Correção: a listagem por período traz cada parcela que cai nele. Antes só aparecia a primeira de cada compra, e a lista não batia com os totais.
- Limpeza interna: código Java formatado com google-java-format, pelo Spotless. O Deploy aponta para o repositório `fab-io-deploy`.

## 2.9.3
- Spring Boot atualizado de 4.1.3 para 4.2.1, springdoc de 3.2.0 para 3.3.0 e `fab-io-spring-boot-starter` para 1.1.0. Sem mudança na API nem no banco.
- `server.forward-headers-strategy` vira `server.request.header.forwarded.strategy`, com `use-prefix: true`: a 4.2 passou a ignorar o `X-Forwarded-Prefix` por padrão, e sem isso o `Location` das respostas 201 perderia o `/api` do nginx. Um teste cobre esse caso.

## 2.9.2
- Respostas, erros, identidade, relógio e `EntidadeBase` passam a vir do `fab-io-spring-boot-starter` 1.0.0 (GitHub Packages), compartilhado com o alongamentos. Sem mudança na API nem no banco: as propriedades continuam em `api.*`.
- O log ao subir passa a ser `gerenciador-gastos versão X.Y.Z` (vem do `spring.application.name`).
- O build precisa de login no GitHub Packages: `~/.m2/settings.xml` com o servidor `github` na máquina, o secret `PACKAGES_TOKEN` na Pipeline, e o `docker compose up --build` usa esse mesmo `settings.xml`.

## 2.9.1
- Limpeza interna: sai do service dos recorrentes uma dependência que ficou sem uso na 2.9.0. Sem mudança na API nem no banco.

## 2.9.0
- **Antes de publicar:** fazer backup do banco. A migração V18 apaga a coluna `automatico_desde` de `gastos_recorrentes`.
- Nenhum recorrente é lançado sozinho: toda data fica pendente até ser lançada, vinculada ou pulada. Sai o agendamento que lançava os de valor fixo.
- `lancamentoAutomatico` sai do corpo de `POST`/`PUT /recorrentes` (se vier, é ignorado), da resposta dos recorrentes e de `GET /recorrentes/pendentes`. Os gastos já lançados sozinhos continuam com `lancadoAutomaticamente`.
- A propriedade que liga os agendamentos passa a ser `api.agendamento.ativo` (`AGENDAMENTO_ATIVO`, padrão `true`), no lugar de `api.recorrentes.lancamento-automatico`.

## 2.8.1
- Limpeza interna: as entidades não têm mais setters e mudam por métodos com nome (`alterar`, `pagarCom`, `renomear`…); a regra de acesso à conta saiu do filtro para um service; a situação dos recorrentes saiu da resposta para o modelo; `Optional` no lugar de null em pontos internos; mais testes. Sem mudança na API nem no banco.

## 2.8.0
- Os totais do mês (por categoria, por método e o filtrado) somam no planejado os recorrentes pendentes, pela data de referência (no crédito, o vencimento da fatura).
- Faturas do crédito com recorrente pendente são criadas do início do ano atual até o fim do ano seguinte: ao salvar o recorrente e por um agendamento (30 s depois de subir e a cada 6 h). Sem migração.

## 2.7.2
- Spring Boot atualizado de 4.1.2 para 4.1.3 (correções de bugs e de segurança). Sem mudança na API nem no banco.

## 2.7.1
- Ordenação por um campo que não existe (`?sort=`) responde 400 `ORDENACAO_INVALIDA` em vez de 500.
- Criar gasto no crédito ou compra parcelada busca a fatura sem carregar todos os gastos dela.
- Correção: um nome do Tailscale com mais de 255 caracteres impedia o login. Agora ele é cortado no tamanho da coluna.
- As datas de criação de usuários e compartilhamentos e o instante dos erros seguem o relógio da aplicação.
- Limpeza interna: Java com tabs e todo o repositório com LF, com `.editorconfig`. Sem mudança no banco.

## 2.7.0
- `GET /faturas/cartao/{id}` traz `valorPlanejado` em cada fatura: a soma dos gastos ainda não realizados, incluindo a parcela de cada mês das compras planejadas. `valorTotal` continua sendo só o realizado. Sem mudança no banco.
- Limpeza interna nos testes: imports organizados e supressões desnecessárias removidas.

## 2.6.0
- **Antes de publicar:** fazer backup do banco. A migração V17 adiciona `pulada` em `ocorrencias_recorrentes`. As ocorrências sem gasto que já existem continuam puladas.
- Uma data de recorrente só é pulada com `PUT .../ocorrencias/{data}/pulo`. Apagar o gasto lançado deixa a data pendente de novo, e ela não é lançada automaticamente outra vez. Ela pode ser lançada, vinculada ou pulada.
- `GET /recorrentes/pendentes` traz `lancamentoAutomatico` em cada data, que indica se ela ainda será lançada sozinha.
- `GET /previsao/{periodo}` (AAAA-MM, do mês atual até 23 meses à frente) lista os gastos do mês, com a parcela daquele mês nas compras parceladas, e os recorrentes previstos. Usa a mesma regra dos totais de `GET /previsao`.

## 2.5.0
- **Antes de publicar:** fazer backup do banco. A migração V16 adiciona `dias_semana` em `gastos_recorrentes` e `grupo_planejamento` em `gastos_recorrentes` e `gastos`, sem alterar os dados que já existem.
- Recorrentes semanais podem repetir em vários dias da semana, com o campo opcional `diasSemana` (`SEGUNDA` a `DOMINGO`). Com intervalo, todos os dias escolhidos caem na mesma semana, contada a partir da semana do início. Sem `diasSemana`, vale o dia da semana do início. Mudar os dias recomeça a repetição, como já acontecia com a frequência e o intervalo.
- Campo opcional `grupoPlanejamento` em gastos e recorrentes, para organizar o planejamento. O gasto lançado por um recorrente recebe o grupo dele. Não tem relação com `/grupos-planejados`. Ao atualizar um gasto ou recorrente sem enviar o campo, o grupo é removido.
- `GET /previsao` também lista os gastos planejados avulsos de cada mês em `planejados`, e os recorrentes trazem a descrição.
- Correção: a data no nome do arquivo do backup segue `FUSO_HORARIO`.

## 2.4.0
- **Antes de publicar:** fazer backup do banco. A migração V15 cria `gastos_recorrentes` e `ocorrencias_recorrentes` e adiciona `lancado_automaticamente` em `gastos`, sem alterar os gastos que já existem.
- Gastos recorrentes semanais, mensais ou anuais, com intervalo e fim opcional, em `/recorrentes` (listar, buscar, criar, atualizar e excluir). A resposta traz a próxima data, quantas datas estão pendentes e o aumento de preço, quando houver. Excluir um recorrente mantém os gastos já lançados.
- Recorrentes de valor fixo podem ser lançados automaticamente na data; os de valor estimado sempre esperam confirmação. Datas que passaram com o servidor desligado são lançadas com a data certa, cada data é lançada uma única vez, e apagar o gasto lançado conta como data pulada. Nada é criado retroativamente no cadastro.
- Datas de cada recorrente: `GET /recorrentes/pendentes`, `GET /recorrentes/{id}/ocorrencias`, `POST .../ocorrencias/{data}/lancamento`, `PUT .../ocorrencias/{data}/vinculo` (usa um gasto já lançado) e `PUT` e `DELETE .../ocorrencias/{data}/pulo`.
- `GET /recorrentes/sugestoes` sugere recorrentes pelo histórico, sem criar nada. `POST /recorrentes/lote` cria vários de uma vez e pode excluir o grupo planejado de origem; se um falhar, nada muda.
- `GET /previsao` soma, por mês (12 por padrão, até 24), o realizado, as parcelas, o planejado e os recorrentes, sem contar nada duas vezes.
- As listagens de gastos trazem `lancadoAutomaticamente`.
- Um método de pagamento usado por um recorrente não pode ser excluído.
- Variáveis opcionais: `FUSO_HORARIO` (padrão `America/Sao_Paulo`), que define que dia é hoje para os recorrentes e a previsão, e `LANCAMENTO_AUTOMATICO` (padrão `true`).

## 2.3.1
- Refatoração interna, sem mudança no contrato da API nem no banco: erros de negócio com status e código próprios (`NegocioException`), base comum das entidades (`EntidadeBase` e `EntidadeDaConta`), respostas de criação e de erro no `ApiResponsePresenter` e leitura de datas e períodos em `LeitorTemporal`.
- Removidas as exceções `FaturaExistenteException` e `GastoRealizadoSemDataException` e o campo `recursoId` dos erros, que nunca eram usados.

## 2.3.0
- **Quebra de contrato:** toda requisição precisa de um usuário identificado; sem ele a API responde 401 (`NAO_AUTENTICADO`). Em produção a identidade vem do cabeçalho `Tailscale-User-Login`, enviado pelo `tailscale serve`, então o acesso direto por `localhost:8082` deixa de funcionar. No perfil `dev` o usuário é fixo.
- **Antes de publicar:** criar o Secret `gastos-api-identidade` com `DONO_DADOS_LEGADOS` (login que fica com os dados que já existiam) e, opcionalmente, `USUARIOS_PERMITIDOS` (logins aceitos, separados por vírgula; fora da lista a API responde 403).
- O provedor de identidade fica atrás da interface `ProvedorIdentidade` e é escolhido em `api.identidade.provedor` (`tailscale` ou `fixo`).
- Cada usuário tem um UUID próprio, e gastos, compras parceladas, faturas, métodos de pagamento, instituições e grupos planejados passam a ter dono. A migração V14 cria `usuarios` e `compartilhamentos`, adiciona `dono_id` e deixa o nome da instituição único por usuário.
- Compartilhamento de contas com permissão `LEITURA` ou `EDICAO`: `GET /compartilhamentos`, `PUT` e `DELETE /compartilhamentos/{usuarioId}` e `DELETE /compartilhamentos/recebidos/{donoId}`. `GET /me` devolve o usuário e as contas que ele acessa.
- O cabeçalho opcional `X-Conta-Id` escolhe a conta usada na requisição; sem ele, vale a do próprio usuário. Alterar uma conta só de leitura responde 403 (`CONTA_SOMENTE_LEITURA`).
- `GET /backup` exporta só os dados da conta em uso.

## 2.2.2
- Pipeline e Release com as actions do Docker nas versões que rodam em Node 24 (`setup-buildx-action@v4`, `login-action@v4`, `metadata-action@v6`, `build-push-action@v7`), sem o aviso de descontinuação do Node 20. Sem mudança no sistema.

## 2.2.1
- Removidos os avisos de nulidade em `GrupoPlanejado` e `GrupoPlanejadoService`, sem mudança de comportamento.

## 2.2.0
- Grupos de gastos planejados: modelos com vários gastos (nome, valor, categoria e descrição), em `/grupos-planejados` (listar, buscar, criar, atualizar e excluir). A migração V13 cria as tabelas dos grupos e dos seus itens.
- `POST /grupos-planejados/{id}/aplicacoes` cria um gasto planejado para cada item enviado, todos com o mesmo método de pagamento e na mesma data (`data`) ou fatura (`faturaPeriodo`), seguindo as regras da criação de gasto. Os itens vêm no corpo, então valores ajustados e itens deixados de fora não alteram o grupo; se um gasto falhar, nenhum é criado.
- A versão (`VERSAO_APP`) aparece no log de inicialização.

## 2.1.0
- Filtro `nome` em `GET /gastos`, `GET /gastos/planejados`, `GET /gastos/periodos` e `GET /gastos/planejados/periodos`: busca o texto em qualquer parte do nome, sem diferenciar maiúsculas nem acentos.
- `GET /gastos/totais` soma os gastos de um intervalo (`inicio` e `fim` obrigatórios), com os filtros opcionais `metodoPagamentoId`, `categoria` e `nome`; devolve `realizado` e `planejado` (realizado mais planejado). Crédito conta pelo vencimento da fatura e compras parceladas entram pela parcela do período.
- `GET /backup` baixa um zip com um CSV por tabela do banco (sem a tabela do Flyway), lido numa única transação somente leitura.

## 2.0.0
- Gasto precisa ter data ou mês da fatura (`DATA_OU_FATURA_OBRIGATORIA`, validado no corpo da requisição); como só o crédito aceita fatura, fora dele a data passa a ser obrigatória também nos planejados. O banco ganhou a mesma regra (V12).
- Gastos planejados sem data entram no mês do vencimento da fatura, tanto em `GET /gastos/planejados/periodos` quanto na ordem de `GET /gastos/planejados`; a listagem passa a devolver `dataVencimentoFatura` nos gastos no crédito.
- **Quebra de contrato:** removidos `GET /metodos-pagamento/{id}` e `GET /instituicoes-financeiras/{id}`, que só repetiam o que as listagens já devolvem (o ícone em `GET /instituicoes-financeiras/{id}/icone` continua).
- **Quebra de contrato:** instituição financeira deixa de ser um enum (`NUBANK`/`CAIXA`) e vira um cadastro próprio com nome, ícone e cor (CRUD em `/instituicoes-financeiras`, ícone em `GET /instituicoes-financeiras/{id}/icone`, cor opcional no formato `#RRGGBB`).
  - Métodos de pagamento passam a receber `instituicaoFinanceiraId` e a devolver `instituicaoFinanceira` como objeto `{ id, nome, possuiIcone, cor }`.
  - Migrações criam Nubank e Caixa com os ícones que estavam no frontend e as cores das marcas, e ligam os métodos de pagamento existentes a elas.
- **Quebra de contrato:** `GET /gastos/intervalo` foi substituído por duas listagens paginadas, com os mesmos filtros opcionais (`inicio`, `fim`, `metodoPagamentoId`, `categoria` e o novo `faturaId`). `metodoPagamentoId` e `categoria` aceitam vários valores (repetindo o parâmetro): valores do mesmo filtro se somam, filtros diferentes se combinam:
  - `GET /gastos`: gastos realizados, dos mais recentes para os mais antigos;
  - `GET /gastos/planejados`: gastos ainda não realizados, dos mais próximos para os mais distantes, com os sem data no fim.
  - Compras parceladas aparecem uma vez só, com a quantidade de parcelas e o valor total da compra; filtrando por fatura, aparece a parcela daquela fatura.
- **Quebra de contrato:** nos totais e no filtro de período da listagem, gastos no crédito passam a contar pela data de **vencimento** da fatura (antes era a de fechamento); os demais métodos continuam pela data do gasto.
- **Quebra de contrato:** `GET /gastos/periodos` passa a listar só os meses com gastos realizados, com a quantidade de cada mês (contando cada compra parcelada uma vez), e aceita os mesmos filtros de `metodoPagamentoId` e `categoria` da listagem.
- `GET /gastos/planejados/periodos` lista os meses com gastos planejados, dos mais próximos para os mais distantes, com os mesmos filtros; os gastos sem data vêm num grupo próprio no fim, com `ano` e `mes` nulos.
- `POST /compras-parceladas` aceita `realizado` (opcional, padrão `true`) para planejar uma compra parcelada; as parcelas são criadas como planejadas.
- `GET /gastos/categorias` lista as categorias já usadas, da mais usada para a menos usada, com a quantidade de gastos de cada uma (cada compra parcelada conta uma vez).
- `GET /metodos-pagamento/uso` devolve quantos gastos cada método de pagamento tem, contando cada compra parcelada uma vez; métodos sem gastos não aparecem.
- Gastos avulsos aceitam valor negativo, para registrar estornos; eles abatem dos totais e da fatura. Compras parceladas continuam só com valores positivos ou zero.

## 1.4.10
- Primeira versão publicada como imagem Docker: `Dockerfile`, `compose.yaml` e `.env.example` para subir a API com o Postgres.
- Configuração separada nos perfis `dev` e `prod`.
- Workflows Pipeline (testes e imagem no GHCR) e Release (publica no prod), os dois disparados a partir de uma tag. Sem mudança na API nem no banco.

## 1.4.9
- Valores personalizados por parcela também na criação, com validação da soma.
- Recálculo automático das parcelas ao atualizar a compra sem informar valores individuais.
- Atualização de compras parceladas passa a exigir o estado de realização, aplicado a todas as parcelas.
- Todas as parcelas mantêm a data da compra; apenas as faturas avançam mensalmente.
- Migração das parcelas existentes para a data da primeira, preservando as faturas e impedindo datas divergentes na mesma compra.

## 1.4.8
- Compras parceladas limitadas a 1000 parcelas.
- Valores monetários limitados a duas casas decimais; nomes e descrições, a 255 caracteres.
- Proteção contra criação concorrente de faturas por método de pagamento.

## 1.4.7
- Padronização dos DTOs de requisição e da conversão de datas.

## 1.4.6
- Remoção de código não utilizado.

## 1.4.5
- Ajustes nos testes

## 1.4.4
- Removidos endpoints redundantes/não utilizados.

## 1.4.3

- Incluída a descrição nas respostas resumidas de gastos.

## 1.4.2

- Totalizações por categoria e método de pagamento passam a exigir `inicio` e `fim`, substituindo `periodo` e `faturaId`.
- Totalizações seguem a regra da listagem por intervalo: crédito pelo fechamento da fatura, demais métodos pela data do gasto, incluindo as datas-limite.

## 1.4.1

- Adicionados filtros por categoria e método de pagamento à listagem de gastos por intervalo de datas.

## 1.4.0

- Adicionado endpoint de listagem de gastos por intervalo de datas: crédito pelo fechamento da fatura, demais métodos pela data do gasto.
- Adicionado endpoint para criar faturas escolhendo o cartão e o mês de fechamento.
- Tentativa de criar fatura duplicada retorna conflito com o identificador da fatura existente em `recursoId`.
- Refatorações internas.

## 1.3.1

- Corrigida a associação de faturas às parcelas de compras parceladas.

## 1.3.0

- Adicionado endpoint para listar os meses e anos que possuem gastos.

## 1.2.5

- Data de vencimento da fatura incluída nas informações retornadas junto a gastos e parcelas.

## 1.2.4

- Dia de vencimento obrigatório no cadastro e atualização de cartões de crédito.
- Faturas incluem data de vencimento baseada no dia configurado no cartão, também retornada na listagem resumida.
- Faturas existentes recebem vencimento sete dias após o fechamento; a sugestão de período continua baseada no fechamento.

## 1.2.3

- Pequenos ajustes de organização no código.

## 1.2.2

- Adicionados os métodos de pagamento boleto, DOC e TED; o tipo não pode ser alterado após o cadastro.
- Faturas selecionadas por mês e ano, com fechamento calculado pelo dia configurado no cartão.
- Consultas mensais e totalizações recebem `periodo` em vez de `mes` e `ano`, aceitando hífen ou ponto na URL.
- Datas e períodos aceitam múltiplos formatos, com validação estrita de valores inválidos.
- Nome, categoria, método de pagamento e descrição ficam na resposta da compra parcelada, sem repetição nas parcelas.
- Listagem por fatura mantém apenas o filtro de categoria e a paginação.
- Refatorações internas e reorganização dos DTOs por uso.

## 1.2.1

- Gastos resumidos incluem o estado de realização, a parcela atual e o total de parcelas.
- Totais planejados passam a incluir gastos realizados e não realizados.
- O valor total das faturas resumidas considera apenas os gastos realizados.
- Validação das totalizações informa a necessidade de fornecer mês e ano ou ID da fatura, sem expor campos internos.

## 1.2.0

- Cadastro e manutenção de métodos de pagamento com tipo e instituição financeira.
- Faturas mensais de crédito, com listagem por cartão e consulta paginada dos gastos por fatura.
- Gastos resumidos nas listagens e alterações; informações completas apenas na consulta por ID.
- Filtros por categoria e método de pagamento nas listagens do mês ou da fatura.
- Totais realizados e planejados por categoria e método de pagamento, considerando todo o mês ou fatura.
- Edição de compras parceladas com valores personalizados por parcela, mantendo a soma igual ao total da compra.
- Gastos planejados podem ficar sem data; gastos realizados exigem data.
- Respostas da API unificadas, com paginação nas listagens.
- Refatorações internas e ajustes nos testes, sem uso de banco real.

## 1.1.4

- Mensagens de erro e códigos de validação padronizados em português no formato `UPPER_SNAKE_CASE`.

## 1.1.3

- Atualização do estado de realização de gastos, incluindo parcelas, sem alterar os demais dados.

## 1.1.2

- A primeira parcela usa a data informada; as seguintes ficam no primeiro dia dos meses subsequentes.
- A data passa a ser obrigatória na atualização de compras parceladas.

## 1.1.1

- Respostas de gastos incluem informações da parcela e da compra vinculada.
- Swagger e OpenAPI desativados no perfil de produção.

## 1.1.0

- Cadastro, consulta, atualização e exclusão de compras parceladas.
- Geração de parcelas como gastos realizados no primeiro dia de cada mês.
- Alterações e exclusões de parcelas feitas pela compra parcelada.

## 1.0.1

- Aceito o formato de data `yyyy-MM-dd` nas requisições de gastos.
- Datas inválidas retornam erro de validação com o código `InvalidFormat`.
- Encerramento adequado das requisições em andamento.
- Refatorações internas.

## 1.0.0

- Cadastro, consulta, atualização e exclusão de gastos.
- Listagem paginada de gastos por mês e ano.
- Identificação de gastos planejados e realizados e registro do método de pagamento.
- Validação dos dados e respostas de erro estruturadas para o aplicativo cliente.
