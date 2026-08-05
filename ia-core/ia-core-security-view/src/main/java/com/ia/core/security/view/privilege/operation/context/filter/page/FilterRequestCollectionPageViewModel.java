package com.ia.core.security.view.privilege.operation.context.filter.page;

import com.ia.core.security.service.model.privilege.PrivilegeOperationContextDTO;
import com.ia.core.security.view.privilege.operation.context.filter.form.FilterRequestCollectionFormViewModel;
import com.ia.core.service.dto.filter.FilterRequestDTO;
import com.ia.core.view.components.form.viewModel.FormViewModelConfig;
import com.ia.core.view.components.page.viewModel.CollectionPageViewModel;

import java.util.Collection;

/**
 * View Model da página de coleção para filtros de requisição de contexto de operação de privilégio.
 *
 * <p>Gerencia o estado da página de coleção de filtros de requisição,
 * incluindo a chave de contexto para filtragem e a criação de
 * view models de formulário e lista.</p>
 *
 * @author Israel Araújo
 * @since 1.0
 * @see FilterRequestCollectionPageView
 * @see FilterRequestCollectionFormViewModel
 */
public class FilterRequestCollectionPageViewModel
    extends CollectionPageViewModel<FilterRequestDTO> {

    private String contextKey;

    /**
     * Constrói uma nova instância do view model da página de coleção de filtros de requisição.
     *
     * @param config a configuração do view model (não pode ser null)
     */
    public FilterRequestCollectionPageViewModel(FilterRequestCollectionPageViewModelConfig config) {
        super(config);
    }

    /**
     * Retorna a configuração deste view model, tipada como {@link FilterRequestCollectionPageViewModelConfig}.
     *
     * @return a configuração do view model
     */
    @Override
    public FilterRequestCollectionPageViewModelConfig getConfig() {
        return (FilterRequestCollectionPageViewModelConfig) super.getConfig();
    }

    /**
     * Define a chave de contexto para filtrar os filtros disponíveis.
     *
     * @param contextKey a chave de contexto do filtro selecionado
     */
    public void setContextKey(String contextKey) {
        this.contextKey = contextKey;
    }

    /**
     * Retorna a chave de contexto atualmente definida para filtragem.
     *
     * @return a chave de contexto, ou {@code null} se não definida
     */
    public String getContextKey() {
        return contextKey;
    }

    /**
     * Cria o view model do formulário para edição de um filtro de requisição.
     *
     * <p>O view model do formulário é criado com uma sobrescrita de
     * {@link #getContextFilters()} que filtra os filtros pela chave de contexto.</p>
     *
     * @param config a configuração do view model do formulário (não pode ser null)
     * @return o view model do formulário criado
     */
    @Override
    public FilterRequestCollectionFormViewModel createFormViewModel(FormViewModelConfig<FilterRequestDTO> config) {
        return new FilterRequestCollectionFormViewModel(config.cast()) {
            @Override
            public Collection<FilterRequestDTO> getContextFilters() {
                var filters = super.getContextFilters();
                if (contextKey == null || contextKey.isEmpty()) {
                    return filters;
                }
                return filters.stream()
                    .filter(f -> f.getKey().equals(contextKey))
                    .toList();
            }
        };
    }

    /**
     * Cria uma nova instância de {@link FilterRequestDTO} para uso como objeto temporário.
     *
     * @return uma nova instância de {@link FilterRequestDTO}
     */
    @Override
    public FilterRequestDTO createNewObject() {
        return FilterRequestDTO.builder().build();
    }

    /**
     * Cria a requisição de busca padrão para este view model.
     *
     * @return a requisição de busca padrão
     */
    @Override
    protected com.ia.core.service.dto.request.SearchRequestDTO createSearchRequest() {
        return PrivilegeOperationContextDTO.getSearchRequest();
    }

    /**
     * Retorna o tipo de dado gerenciado por este view model.
     *
     * @return o tipo {@link FilterRequestDTO}
     */
    @Override
    public Class<FilterRequestDTO> getType() {
        return FilterRequestDTO.class;
    }

    /**
     * Cria uma cópia do objeto fornecido.
     *
     * @param object o objeto a ser copiado
     * @return uma cópia do objeto
     */
    @Override
    public FilterRequestDTO cloneObject(FilterRequestDTO object) {
        return object.cloneObject();
    }

    /**
     * Cria uma cópia profunda do objeto fornecido.
     *
     * @param object o objeto a ser copiado
     * @return uma cópia profunda do objeto
     */
    @Override
    public FilterRequestDTO copyObject(FilterRequestDTO object) {
        return object.copyObject();
    }
}
