package com.ia.core.service.rules;

import com.ia.core.service.translator.Translator;
import com.ia.core.service.validators.ValidationResult;
import com.ia.test.CoreBaseUnitTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes avançados para BusinessRuleChain cobrindo cenários não cobertos.
 */
@DisplayName("BusinessRuleChain Advanced Tests")
class BusinessRuleChainAdvancedTest extends CoreBaseUnitTest {

    private BusinessRuleChain<String> chain;

    @BeforeEach
    void setUp() {
        chain = BusinessRuleChain.create();
    }

    static class PassingRule implements BusinessRule<String> {
        private final String code;
        boolean executed = false;

        PassingRule(String code) {
            this.code = code;
        }

        @Override
        public String getCode() {
            return code;
        }

        @Override
        public String getName() {
            return "PassingRule";
        }

        @Override
        public String getDescription() {
            return "Always passes";
        }

        @Override
        public Translator getTranslator() {
            return null;
        }

        @Override
        public void validate(String object, ValidationResult result) {
            executed = true;
        }
    }

    static class FailingRule implements BusinessRule<String> {
        private final String code;
        boolean executed = false;

        FailingRule(String code) {
            this.code = code;
        }

        @Override
        public String getCode() {
            return code;
        }

        @Override
        public String getName() {
            return "FailingRule";
        }

        @Override
        public String getDescription() {
            return "Always fails";
        }

        @Override
        public Translator getTranslator() {
            return null;
        }

        @Override
        public void validate(String object, ValidationResult result) {
            executed = true;
            result.addError(new com.ia.core.service.validators.ValidationError("field", "error"));
        }
    }

    @Nested
    @DisplayName("validate")
    class ValidateTests {

        @Test
        @DisplayName("Deve acumular erros no resultado quando há erros")
        void deveAcumularErrosNoResultadoQuandoHaErros() {
            chain.addRule(new FailingRule("RULE_001"));
            ValidationResult result = ValidationResult.create();

            chain.validate("test", result);
            assertThat(result.hasErrors()).isTrue();
            assertThat(result.getErrors()).hasSize(1);
        }

        @Test
        @DisplayName("Não deve lançar exceção quando não há erros")
        void naoDeveLancarExcecaoQuandoNaoHaErros() {
            chain.addRule(new PassingRule("RULE_002"));
            ValidationResult result = ValidationResult.create();

            chain.validate("test", result);
            assertThat(result.hasErrors()).isFalse();
        }

        @Test
        @DisplayName("Deve parar execução quando stopCondition é atendida")
        void devePararExecucaoQuandoStopConditionEhAtendida() {
            FailingRule rule1 = new FailingRule("RULE_001");
            FailingRule rule2 = new FailingRule("RULE_002");
            chain.addRule(rule1);
            chain.addRule(rule2);
            chain.stopWhen(obj -> obj.equals("stop"));

            ValidationResult result = ValidationResult.create();
            chain.validate("stop", result);

            // Apenas a primeira regra deve ter sido executada antes do stop
            assertThat(rule1.executed).isTrue();
            assertThat(rule2.executed).isFalse();
        }
    }

    @Nested
    @DisplayName("validateAndCollect")
    class ValidateAndCollectTests {

        @Test
        @DisplayName("Deve retornar exceção quando há erros")
        void deveRetornarExcecaoQuandoHaErros() {
            chain.addRule(new FailingRule("RULE_001"));

            com.ia.core.service.exception.ValidationException exception = chain.validateAndCollect("test");
            assertThat(exception).isNotNull();
            assertThat(exception.getErrors()).hasSize(1);
        }

        @Test
        @DisplayName("Deve retornar null quando não há erros")
        void deveRetornarNullQuandoNaoHaErros() {
            chain.addRule(new PassingRule("RULE_002"));

            com.ia.core.service.exception.ValidationException exception = chain.validateAndCollect("test");
            assertThat(exception).isNull();
        }
    }

    @Nested
    @DisplayName("addRules")
    class AddRulesTests {

        @Test
        @DisplayName("addRules via varargs deve adicionar todas as regras")
        void addRulesVarargsDeveAdicionarTodasAsRegras() {
            chain.addRules(new PassingRule("R1"), new PassingRule("R2"), new PassingRule("R3"));
            assertThat(chain.size()).isEqualTo(3);
        }

        @Test
        @DisplayName("addRules via lista deve adicionar todas as regras")
        void addRulesListaDeveAdicionarTodasAsRegras() {
            java.util.List<BusinessRule<? super String>> rules = java.util.List.of(new PassingRule("R1"), new PassingRule("R2"));
            chain.addRules(rules);
            assertThat(chain.size()).isEqualTo(2);
        }

        @Test
        @DisplayName("addRule com null não deve adicionar")
        void addRuleComNullNaoDeveAdicionar() {
            chain.addRule(null);
            assertThat(chain.size()).isEqualTo(0);
        }
    }

    @Nested
    @DisplayName("create")
    class CreateTests {

        @Test
        @DisplayName("create(BusinessRule) deve criar cadeia com regra inicial")
        void createComRegraInicialDeveFuncionar() {
            var rule = new PassingRule("R1");
            var newChain = BusinessRuleChain.create(rule);
            assertThat(newChain.size()).isEqualTo(1);
            assertThat(newChain.isEmpty()).isFalse();
        }
    }
}
