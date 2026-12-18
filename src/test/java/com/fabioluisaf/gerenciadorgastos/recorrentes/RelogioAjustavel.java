package com.fabioluisaf.gerenciadorgastos.recorrentes;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;

public class RelogioAjustavel extends Clock {

  private LocalDate hoje = LocalDate.of(2026, 11, 30);

  public void irPara(String data) {
    hoje = LocalDate.parse(data);
  }

  @Override
  public ZoneId getZone() {
    return ZoneOffset.UTC;
  }

  @Override
  public Clock withZone(ZoneId zona) {
    return this;
  }

  @Override
  public Instant instant() {
    return hoje.atTime(12, 0).toInstant(ZoneOffset.UTC);
  }
}
