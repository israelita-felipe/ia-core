package com.ia.core.quartz.service.model.recorrencia.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Testes unitários para LibRecurOccurrenceCalculator")
class LibRecurOccurrenceCalculatorTest {

  @Test
  @DisplayName("Deve instanciar LibRecurOccurrenceCalculator diretamente")
  void deveInstanciarDireto() {
    // Não é mais singleton estático - construtor público permite instanciação direta
    LibRecurOccurrenceCalculator calculator = new LibRecurOccurrenceCalculator();
    org.junit.jupiter.api.Assertions.assertNotNull(calculator);
  }

  @Test
  @DisplayName("Não deve ter método get() estático")
  void naoDeveTerMetodoGetEstatico() {
    // Verifica que não existe método estático get()
    boolean temGetEstatico = false;
    try {
      LibRecurOccurrenceCalculator.class.getMethod("get");
      temGetEstatico = true;
    } catch (NoSuchMethodException e) {
      // Esperado - não deve existir get() estático
    }
    org.junit.jupiter.api.Assertions.assertFalse(temGetEstatico, "método get() estático não deve existir");
  }
}
