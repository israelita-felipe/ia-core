package com.ia.core.security.model.lgpd.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marca uma entidade ou campo com as categorias de titulares de dados conforme LGPD.
 * <p>
 * Indica quais tipos de titulares têm seus dados tratados nesta entidade,
 * sendo relevante para o Relatório de Impacto à Proteção de Dados (RIPD)
 * conforme Artigo 38 da LGPD.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LgpdPersonalData
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.FIELD, ElementType.METHOD})
public @interface LgpdDataSubjects {

  /**
   * Categorias de titulares de dados cujos dados pessoais são tratados.
   *
   * @return array de categorias de titulares
   */
  DataSubjectCategory[] categories();

  /**
   * Categorias de titulares de dados conforme LGPD.
   */
  enum DataSubjectCategory {
    CUSTOMER,          // Cliente
    EMPLOYEE,          // Funcionário
    SUPPLIER,          // Fornecedor
    PARTNER,           // Parceiro
    PROSPECT,          // Potencial cliente
    WEBSITE_VISITOR,   // Visitante do site
    STUDENT,           // Estudante
    PATIENT,           // Paciente
    MEMBER,            // Membro/associado
    PUBLIC_OFFICIAL,   // Agente público
    OTHER              // Outro
  }
}
