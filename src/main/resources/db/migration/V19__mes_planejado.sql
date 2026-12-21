-- Gasto planejado sem data fora do crédito fica no mês escolhido.
--
-- Guarda o primeiro dia do mês. Só é usado quando o gasto não tem data
-- e não é pago no crédito (no crédito o mês vem da fatura).

ALTER TABLE gastos ADD COLUMN mes_planejado DATE;

ALTER TABLE gastos DROP CONSTRAINT ck_gastos_data_ou_fatura;

ALTER TABLE gastos
    ADD CONSTRAINT ck_gastos_data_fatura_ou_mes
    CHECK (data IS NOT NULL OR fatura_id IS NOT NULL OR mes_planejado IS NOT NULL);
