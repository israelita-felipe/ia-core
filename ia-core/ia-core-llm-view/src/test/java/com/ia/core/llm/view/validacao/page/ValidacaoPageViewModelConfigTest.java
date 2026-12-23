package com.ia.core.llm.view.validacao.page;

import com.ia.core.llm.view.validacao.ValidacaoManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes do {@link ValidacaoPageViewModelConfig}.
 *
 * @author Israel Araujo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ValidacaoPageViewModelConfig")
class ValidacaoPageViewModelConfigTest {

  @Mock
  private ValidacaoManager manager;

  @Test
  @DisplayName("cria o view model com o manager informado")
  void deveCriarViewModel() {
    ValidacaoPageViewModel viewModel = new ValidacaoPageViewModelConfig()
        .validacaoPageViewModel(manager);

    assertThat(viewModel).isNotNull();
    assertThat(viewModel.isReadOnly()).isTrue();
  }
}
