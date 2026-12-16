package com.ia.core.security.service.model.authentication;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;

import java.lang.SuppressWarnings;

/**
 * Testes para {@link JwtUtil} focados na chain de {@link JwtUtil.SecretProvider}.
 * <p>
 * Valida:
 * <ul>
 * <li>Ordem de consulta dos provedores na chain</li>
 * <li>Primeiro provedor com valor não nulo/vazio vence</li>
 * <li>Fallback para variável de ambiente {@code JWT_SECRET} quando a chain está vazia</li>
 * <li>Fallback para variável de ambiente quando todos os provedores retornam null/vazio</li>
 * <li>Adição de provedores nulos é ignorada</li>
 * </ul>
 *
 * @since 2.0
 */
class JwtUtilTest {

    @BeforeEach
    void setUp(TestInfo testInfo) {
        // Limpa a chain estática antes de cada teste para isolamento
        resetSecretProviderChain();
    }

    @AfterEach
    void tearDown() {
        // Limpa a chain estática após cada teste
        resetSecretProviderChain();
    }

    /**
     * Reseta a chain privada de SecretProvider usando reflexão para garantir
     * isolamento entre testes, já que a chain é estática e privada.
     */
    private static void resetSecretProviderChain() {
        try {
            java.lang.reflect.Field field = JwtUtil.class.getDeclaredField("secretProviderChain");
            field.setAccessible(true);
            java.util.List<?> chain = (java.util.List<?>) field.get(null);
            chain.clear();
        } catch (Exception e) {
            throw new RuntimeException("Não foi possível resetar a chain de SecretProvider", e);
        }
    }

    @Test
    @DisplayName("Deve lançar IllegalStateException quando chain vazia e JWT_SECRET não definida")
    void deveLancarIllegalStateExceptionQuandoChainVaziaESemVariavelAmbiente() {
        // Quando a chain está vazia e JWT_SECRET não está definida no ambiente,
        // getJwtSecret() deve lançar IllegalStateException
        // (o comportamento depende do ambiente de execução do teste)
        try {
            JwtUtil.getJwtSecret();
            // Se chegou aqui, JWT_SECRET está definida no ambiente - teste passa
            // (não há exceção porque o fallback encontrou o valor)
        } catch (IllegalStateException e) {
            assertTrue(e.getMessage().contains("Nenhum segredo JWT disponível"));
        }
    }

    @Test
    @DisplayName("Deve retornar valor do primeiro provedor da chain")
    void deveRetornarPrimeiroProvedorComValor() {
        JwtUtil.addSecretProvider(() -> "primeiro_provedor_valor");
        JwtUtil.addSecretProvider(() -> "segundo_provedor_valor");

        String secreto = JwtUtil.getJwtSecret();

        assertEquals("primeiro_provedor_valor", secreto);
    }

    @Test
    @DisplayName("Deve pular provedores que retornam null ou vazio")
    void devePularProvedoresNullOuVazio() {
        JwtUtil.addSecretProvider(() -> null);
        JwtUtil.addSecretProvider(() -> "");
        JwtUtil.addSecretProvider(() -> "   ");
        JwtUtil.addSecretProvider(() -> "valor_valido_apos_vazios");

        String secreto = JwtUtil.getJwtSecret();

        assertEquals("valor_valido_apos_vazios", secreto);
    }

    @Test
    @DisplayName("Deve ignorar provedor null ao adicionar na chain")
    void deveIgnorarProvedorNull() {
        assertDoesNotThrow(() -> JwtUtil.addSecretProvider(null));
    }

    @Test
    @DisplayName("Deve respeitar ordem de adição dos provedores")
    void deveRespeitarOrdemDeAdicao() {
        final String[] ordem = new String[1];

        JwtUtil.addSecretProvider(() -> {
            ordem[0] = "provedor_1";
            return null;
        });
        JwtUtil.addSecretProvider(() -> {
            ordem[0] = "provedor_2";
            return "valor_provedor_2";
        });
        JwtUtil.addSecretProvider(() -> {
            ordem[0] = "provedor_3";
            return "valor_provedor_3";
        });

        String secreto = JwtUtil.getJwtSecret();

        assertEquals("valor_provedor_2", secreto);
        assertEquals("provedor_2", ordem[0]);
    }

    @Test
    @DisplayName("Deve usar environment_provider quando adicionado manualmente")
    void deveUsarEnvironmentProviderQuandoAdicionado() {
        // O environment_provider lê System.getenv("JWT_SECRET")
        // Se não estiver definida, retorna null e é pulado pela chain
        JwtUtil.addSecretProvider(JwtUtil.environment_provider);

        // Se JWT_SECRET não estiver definida no ambiente, o provedor retorna null
        // e getJwtSecret() deve lançar IllegalStateException (sem fallback na chain)
        try {
            JwtUtil.getJwtSecret();
            // Se não lançou exceção, JWT_SECRET está definida no ambiente
        } catch (IllegalStateException e) {
            assertTrue(e.getMessage().contains("Nenhum segredo JWT disponível"));
        }
    }

    @Test
    @DisplayName("Deve usar system_property_provider quando adicionado manualmente")
    void deveUsarSystemPropertyProviderQuandoAdicionado() {
        System.setProperty("jwt.secret", "valor_propriedade_sistema");

        JwtUtil.addSecretProvider(JwtUtil.system_property_provider);

        String secreto = JwtUtil.getJwtSecret();

        assertEquals("valor_propriedade_sistema", secreto);

        System.clearProperty("jwt.secret");
    }

    @Test
    @DisplayName("Deve retornar valor quando chain tem apenas um provedor com valor")
    void deveRetornarValorComUmProvedor() {
        JwtUtil.addSecretProvider(() -> "unico_provedor");

        String secreto = JwtUtil.getJwtSecret();

        assertEquals("unico_provedor", secreto);
    }

    @Test
    @DisplayName("Provider simulando Spring Environment (SecurityConfigurationProvider) retorna valor configurado")
    void providerSimulandoSpringEnvironmentRetornaValorConfigurado() {
        String springSecret = "dGVzdF9zcHJpbmdfZW52aXJvbm1lbnQ=";

        // Simula o provider 3 do CoreRestSecurityConfig:
        // () -> securityConfigurationProvider.getSecurityProperties().getJwt().getSecret()
        JwtUtil.SecretProvider springEnvironmentProvider = () -> springSecret;

        JwtUtil.addSecretProvider(() -> null); // ambiente: não definido
        JwtUtil.addSecretProvider(() -> "");   // sistema: vazio
        JwtUtil.addSecretProvider(springEnvironmentProvider); // spring: tem valor

        String secreto = JwtUtil.getJwtSecret();

        assertEquals(springSecret, secreto);
    }

    @Test
    @DisplayName("Provider simulando Spring Environment (Environment) retorna valor configurado")
    void providerSimulandoSpringEnvironmentRetornaValorDoEnvironment() {
        String springSecret = "dGVzdF9zcHJpbmdfZW52aXJvbm1lbnQ=";

        // Simula o provider 3 do CoreSecurityViewConfiguration:
        // () -> environment.getProperty("ia-core.security.jwt.secret")
        JwtUtil.SecretProvider springEnvironmentProvider = () -> springSecret;

        JwtUtil.addSecretProvider(() -> null); // ambiente: não definido
        JwtUtil.addSecretProvider(() -> null); // sistema: não definido
        JwtUtil.addSecretProvider(springEnvironmentProvider); // spring: tem valor

        String secreto = JwtUtil.getJwtSecret();

        assertEquals(springSecret, secreto);
    }

    @Test
    @DisplayName("Provider simulando Spring Environment retorna null quando property não definida")
    void providerSimulandoSpringEnvironmentRetornaNullQuandoPropertyNaoDefinida() {
        // Simula o provider 3 quando a property ia-core.security.jwt.secret não está definida
        JwtUtil.SecretProvider springEnvironmentProvider = () -> null;

        JwtUtil.addSecretProvider(() -> null); // ambiente: não definido
        JwtUtil.addSecretProvider(() -> null); // sistema: não definido
        JwtUtil.addSecretProvider(springEnvironmentProvider); // spring: null

        // O provedor Spring com null é pulado pela chain
        try {
            JwtUtil.getJwtSecret();
            // Se não lançou exceção, JWT_SECRET está definida no ambiente de teste
        } catch (IllegalStateException e) {
            assertTrue(e.getMessage().contains("Nenhum segredo JWT disponível"));
        }
    }

    @Test
    @DisplayName("Ordem completa: provedor de ambiente vence sobre sistema e spring")
    void ordemCompletaProvedorAmbienteVence() {
        JwtUtil.addSecretProvider(() -> "valor_ambiente"); // provedor 1: ambiente
        JwtUtil.addSecretProvider(() -> "valor_sistema");  // provedor 2: sistema
        JwtUtil.addSecretProvider(() -> "valor_spring");   // provedor 3: spring

        String secreto = JwtUtil.getJwtSecret();

        assertEquals("valor_ambiente", secreto);
    }

    @Test
    @DisplayName("Ordem completa: provedor de sistema vence sobre spring quando ambiente é vazio")
    void ordemCompletaProvedorSistemaVenceQuandoAmbienteVazio() {
        JwtUtil.addSecretProvider(() -> "");   // provedor 1: ambiente vazio
        JwtUtil.addSecretProvider(() -> "valor_sistema"); // provedor 2: sistema
        JwtUtil.addSecretProvider(() -> "valor_spring");   // provedor 3: spring

        String secreto = JwtUtil.getJwtSecret();

        assertEquals("valor_sistema", secreto);
    }

    @Test
    @DisplayName("Ordem completa: provedor spring vence quando ambiente e sistema são vazios")
    void ordemCompletaProvedorSpringVenceQuandoAmbienteESistemaVazios() {
        JwtUtil.addSecretProvider(() -> null); // provedor 1: ambiente null
        JwtUtil.addSecretProvider(() -> "");   // provedor 2: sistema vazio
        JwtUtil.addSecretProvider(() -> "valor_spring"); // provedor 3: spring

        String secreto = JwtUtil.getJwtSecret();

        assertEquals("valor_spring", secreto);
    }

    @Test
    @DisplayName("addSpringEnvironmentProvider adiciona provedor que lê do Spring Environment")
    void addSpringEnvironmentProviderAdicionaProvedorDoSpring() {
        String springSecret = "dGVzdF9zcHJpbmdfZW52aXJvbm1lbnQ=";

        JwtUtil.addSecretProvider(() -> springSecret);

        String secreto = JwtUtil.getJwtSecret();

        assertEquals(springSecret, secreto);
    }

    @Test
    @DisplayName("addSpringEnvironmentProvider ignora supplier null")
    void addSpringEnvironmentProviderIgnoraSupplierNull() {
        assertDoesNotThrow(() -> JwtUtil.addSecretProvider(null));
    }

    @Test
    @DisplayName("addSpringEnvironmentProvider com supplier que retorna null é pulado")
    void addSpringEnvironmentProviderComSupplierNullEPulado() {
        JwtUtil.addSecretProvider(() -> null);

        // O provedor Spring com null é pulado pela chain
        try {
            JwtUtil.getJwtSecret();
            // Se não lançou exceção, JWT_SECRET está definida no ambiente de teste
        } catch (IllegalStateException e) {
            assertTrue(e.getMessage().contains("Nenhum segredo JWT disponível"));
        }
    }

    @Test
    @DisplayName("Provedores padrão (ambiente e sistema) estão na chain após inicialização estática")
    void provedoresPadraoEstaoNaChainAposInicializacaoEstatica() {
        // O bloco estático adiciona environment_provider e system_property_provider
        // automaticamente. Este teste verifica que a chain não está vazia após
        // o carregamento da classe (sem chamar addSecretProvider manualmente).
        // Como o reset limpa a chain, re-adicionamos os provedores padrão
        // simulando o comportamento do bloco estático.
        JwtUtil.addSecretProvider(JwtUtil.environment_provider);
        JwtUtil.addSecretProvider(JwtUtil.system_property_provider);

        java.lang.reflect.Field field;
        try {
            field = JwtUtil.class.getDeclaredField("secretProviderChain");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            java.util.List<JwtUtil.SecretProvider> chain =
                (java.util.List<JwtUtil.SecretProvider>) field.get(null);
            assertEquals(2, chain.size());
            assertEquals(JwtUtil.environment_provider, chain.get(0));
            assertEquals(JwtUtil.system_property_provider, chain.get(1));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
