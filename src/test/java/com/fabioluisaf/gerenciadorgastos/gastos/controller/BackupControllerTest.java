package com.fabioluisaf.gerenciadorgastos.gastos.controller;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fabioluisaf.gerenciadorgastos.gastos.service.BackupService;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class BackupControllerTest {

  @Test
  void baixaOZipComoAnexoComADataDoFusoConfigurado() throws Exception {
    final var service = mock(BackupService.class);
    final var zip = new byte[] {'P', 'K', 3, 4};
    when(service.gerar()).thenReturn(zip);
    final var relogio =
        Clock.fixed(Instant.parse("2026-12-01T01:00:00Z"), ZoneId.of("America/Sao_Paulo"));
    final var mvc = MockMvcBuilders.standaloneSetup(new BackupController(service, relogio)).build();

    mvc.perform(get("/backup"))
        .andExpect(status().isOk())
        .andExpect(content().contentType("application/zip"))
        .andExpect(content().bytes(zip))
        .andExpect(header().string("Cache-Control", "no-store"))
        .andExpect(
            header()
                .string(
                    "Content-Disposition",
                    "attachment; filename=\"backup-gastos-2026-11-30.zip\""));
  }
}
