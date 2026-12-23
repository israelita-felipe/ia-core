package com.ia.core.security.model.lgpd.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marca um campo de entidade como dado pessoal conforme LGPD (Lei 13.709/2018).
 * <p>
 * Este annotation indica que o campo contém dados pessoais que devem ser
 * tratados com as proteções exigidas pela LGPD, incluindo consentimento,
 * limitação de finalidade e direito de eliminação.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LgpdDataSubjects
 * @see LgpdLegalBasis
 * @see LgpdRetention
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.TYPE, ElementType.METHOD})
public @interface LgpdPersonalData {

  /**
   * Descrição do dado pessoal e sua finalidade de tratamento.
   *
   * @return descrição do dado pessoal
   */
  String description() default "";

  /**
   * Indica se o dado é uma categoria especial (dado sensível) conforme Art. 11 da LGPD.
   * Dados sensíveis incluem origem racial/étnica, convicção religiosa, opinião
   * política, filiação sindical, dados de saúde, vida sexual, genético ou biométrico.
   *
   * @return true se é dado sensível, false caso contrário
   */
  boolean specialCategory() default false;

  /**
   * Categoria do dado pessoal para classificação e relatório de impacto (RIPD).
   *
   * @return categoria do dado pessoal
   */
  Category category() default Category.UNCATEGORISED;

  /**
   * Estratégia de armazenamento do dado pessoal.
   *
   * @return estratégia de armazenamento
   */
  Storage storage() default Storage.INLINE;

  /**
   * Indica se o dado foi pseudonimizado conforme LGPD.
   * Pseudonimização é o tratamento de dados pessoais de forma que não possam
   * ser associados a um titular específico sem o uso de informação adicional.
   *
   * @return true se o dado está pseudonimizado
   */
  boolean pseudonymized() default false;

  /**
   * Estratégia de mascaramento para exibição do dado pessoal.
   * <p>
   * O mascaramento é aplicado nas bordas de saída: listagens Vaadin, respostas
   * REST de listagem e JSON da trilha de auditoria. O valor persistido, o
   * formulário de edição e as requisições de escrita permanecem completos.
   * <p>
   * O default é {@link MaskType#NONE}: nenhum DTO existente muda de
   * comportamento sem adoção explícita. Apenas valores {@code String} são
   * mascarados nesta versão; campos anotados de outros tipos são ignorados
   * (com aviso único no log).
   *
   * @return estratégia de mascaramento do campo
   * @see MaskType
   */
  MaskType mask() default MaskType.NONE;

  /**
   * Categorias de dados pessoais para classificação LGPD.
   */
  enum Category {
    IDENTIFICATION,      // Dados de identificação (nome, CPF, RG)
    CONTACT,             // Dados de contato (telefone, email, endereço)
    COMMERCIAL,          // Dados comerciais (histórico de compras, preferências)
    SENSITIVE,           // Dados sensíveis (Art. 11 LGPD)
    BIOMETRIC,           // Dados biométricos
    HEALTH,              // Dados de saúde
    FINANCIAL,           // Dados financeiros
    LOCATION,            // Dados de localização
    ONLINE,              // Dados online (IP, cookies, dados de navegação)
    UNCATEGORISED        // Não categorizado
  }

  /**
   * Estratégias de armazenamento de dados pessoais.
   */
  enum Storage {
    INLINE,      // Armazenado na mesma tabela/coluna
    ENCRYPTED,   // Armazenado criptografado
    SEPARATE,    // Armazenado em tabela separada (Forgettable Payload)
    HASHED       // Armazenado com hash (irreversível)
  }
}
