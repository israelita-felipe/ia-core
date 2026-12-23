package com.ia.core.service.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Testes do overload {@link JsonUtil#toJson(Object, Gson)}: serialização com o
 * Gson fornecido e rejeição de Gson nulo.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@DisplayName("JsonUtil.toJson(Object, Gson)")
class JsonUtilGsonOverloadTest {

    @Test
    @DisplayName("Serializa usando os adaptadores do Gson fornecido")
    void serializaComGsonFornecido() {
        Gson gson = new GsonBuilder()
            .registerTypeAdapter(LocalDate.class, new JsonUtil.LocalDateTypeAdapter())
            .create();

        String json = JsonUtil.toJson(new Registro(LocalDate.of(2026, 1, 2)), gson);

        assertThat(json).isEqualTo("{\"data\":\"2026-01-02\"}");
    }

    @Test
    @DisplayName("Gson nulo é rejeitado")
    void gsonNuloEhRejeitado() {
        assertThatThrownBy(() -> JsonUtil.toJson("valor", null))
            .isInstanceOf(NullPointerException.class);
    }

    private record Registro(LocalDate data) {
    }
}
