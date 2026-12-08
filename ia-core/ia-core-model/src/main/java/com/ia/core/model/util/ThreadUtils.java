package com.ia.core.model.util;

/**
 * Utilitários para manipulação de threads.
 * <p>
 * Fornece métodos auxiliares para operações relacionadas a threads.
 *
 * @author Israel Araújo
 */
public class ThreadUtils {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ThreadUtils.class);

  /** Loga o nome da thread atual */
  public static void logThreadName() {
    log.info("{}", Thread.currentThread().getName());
  }
}
