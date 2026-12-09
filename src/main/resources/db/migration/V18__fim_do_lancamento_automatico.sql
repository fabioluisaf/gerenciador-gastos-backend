-- Nenhum gasto recorrente é lançado sozinho: toda data vai para "Precisa de você".
--
-- Os gastos que já foram lançados automaticamente continuam marcados em
-- gastos.lancado_automaticamente, como histórico.

ALTER TABLE gastos_recorrentes DROP CONSTRAINT ck_gastos_recorrentes_estimado_manual;

ALTER TABLE gastos_recorrentes DROP COLUMN automatico_desde;
