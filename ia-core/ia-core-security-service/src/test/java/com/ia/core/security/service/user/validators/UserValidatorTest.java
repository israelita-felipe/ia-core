package com.ia.core.security.service.user.validators;

import com.ia.core.security.service.model.user.UserDTO;
import com.ia.core.service.rules.BusinessRule;
import com.ia.core.service.translator.Translator;
import com.ia.core.service.validators.ValidationResult;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

/**
 * Testes de {@link UserValidator}: composição das regras de negócio do
 * usuário e execução na validação.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("UserValidator")
class UserValidatorTest {

    @Mock
    private Translator translator;

    @Mock
    private BusinessRule<UserDTO> rule;

    @Test
    @DisplayName("Executa as regras de negócio recebidas")
    void executaRegras() {
        UserValidator validator = new UserValidator(translator, List.of(rule));
        UserDTO dto = UserDTO.builder().userCode("joao").build();
        ValidationResult result = ValidationResult.create();
        org.mockito.Mockito.when(rule.isApplicable(dto)).thenReturn(true);

        validator.validate(dto, result);

        verify(rule).validate(dto, result);
        assertThat(validator.getTranslator()).isSameAs(translator);
        assertThat(validator.getBusinessRules()).containsExactly(rule);
    }

    @Test
    @DisplayName("Aceita lista de regras nula")
    void semRegras() {
        UserValidator validator = new UserValidator(translator, null);

        assertThat(validator.getBusinessRules()).isEmpty();
    }
}
