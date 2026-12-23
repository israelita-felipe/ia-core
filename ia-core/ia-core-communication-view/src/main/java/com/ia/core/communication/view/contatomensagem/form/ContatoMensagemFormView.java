package com.ia.core.communication.view.contatomensagem.form;

import com.ia.core.communication.service.model.contatomensagem.dto.ContatoMensagemDTO;
import com.ia.core.communication.service.model.contatomensagem.dto.ContatoMensagemTranslator;
import com.ia.core.communication.service.model.grupocontato.dto.GrupoContatoDTO;
import com.ia.core.view.components.form.FormView;
import com.ia.core.view.components.dialog.factory.ViewFactory;
import com.ia.core.view.components.form.viewModel.IFormViewModel;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Result;
import com.vaadin.flow.data.binder.ValueContext;
import com.vaadin.flow.data.converter.Converter;

/**
 * FormView para entidade ContatoMensagem.
 * <p>
 * Segue o padrão de implementação com métodos separados para criação de campos,
 * incluindo telefone, nome e grupo de contato.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public class ContatoMensagemFormView extends FormView<ContatoMensagemDTO> {

  private TextField telefoneField;
  private TextField nomeField;
  private TextField grupoContatoField;

  /**
   * @param formViewModel ViewModel do formulário
   */
  public ContatoMensagemFormView(IFormViewModel<ContatoMensagemDTO> formViewModel,
                                 ViewFactory viewFactory) {
    super(formViewModel, viewFactory);
  }

  @Override
  public void createLayout() {
    super.createLayout();
    bind(ContatoMensagemDTO.CAMPOS.TELEFONE, createTelefoneField());
    bind(ContatoMensagemDTO.CAMPOS.NOME, createNomeField());
    // BUG: o campo é texto, mas o DTO guarda um GrupoContatoDTO; o binding direto
    // lançava ClassCastException ao abrir um contato com grupo. Exibe o nome do grupo.
    getBinder().forField(createGrupoContatoField())
        .withConverter(new GrupoContatoNomeConverter())
        .bindReadOnly(parseProperty(ContatoMensagemDTO.CAMPOS.GRUPO_CONTATO));
  }

  /**
   * Cria o campo de telefone.
   *
   * @return TextField configurado para telefone
   */
  protected TextField createTelefoneField() {
    telefoneField = createTextField($(ContatoMensagemTranslator.TELEFONE),
                                   $(ContatoMensagemTranslator.HELP.TELEFONE));
    add(telefoneField, 3);
    return telefoneField;
  }

  /**
   * Cria o campo de nome.
   *
   * @return TextField configurado para nome
   */
  protected TextField createNomeField() {
    nomeField = createTextField($(ContatoMensagemTranslator.NOME),
                               $(ContatoMensagemTranslator.HELP.NOME));
    add(nomeField, 3);
    return nomeField;
  }

  /**
   * Cria o campo de grupo de contato.
   *
   * @return TextField configurado para grupo de contato
   */
  protected TextField createGrupoContatoField() {
    grupoContatoField = createTextField($(ContatoMensagemTranslator.GRUPO_CONTATO),
                                        $(ContatoMensagemTranslator.HELP.GRUPO_CONTATO));
    grupoContatoField.setReadOnly(true);
    add(grupoContatoField, 3);
    return grupoContatoField;
  }

  @Override
  public ContatoMensagemFormViewModel getViewModel() {
    return super.getViewModel().cast();
  }

  /**
   * Converte o grupo de contato do modelo para o nome exibido no campo de texto.
   * <p>
   * O campo é somente leitura: a conversão de volta para o modelo não é usada e
   * devolve {@code null}.
   */
  private static class GrupoContatoNomeConverter implements Converter<String, GrupoContatoDTO> {

    @Override
    public Result<GrupoContatoDTO> convertToModel(String value, ValueContext context) {
      return Result.ok(null);
    }

    @Override
    public String convertToPresentation(GrupoContatoDTO value, ValueContext context) {
      return value == null ? "" : value.getNome();
    }
  }
}
