package com.fabioluisaf.gerenciadorgastos.contas.acesso;

import org.hibernate.cfg.MultiTenancySettings;
import org.springframework.boot.hibernate.autoconfigure.HibernatePropertiesCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class MultiTenancyConfig {

  @Bean
  HibernatePropertiesCustomizer resolvedorDeConta(ContaTenantResolver resolver) {
    return propriedades ->
        propriedades.put(MultiTenancySettings.MULTI_TENANT_IDENTIFIER_RESOLVER, resolver);
  }
}
