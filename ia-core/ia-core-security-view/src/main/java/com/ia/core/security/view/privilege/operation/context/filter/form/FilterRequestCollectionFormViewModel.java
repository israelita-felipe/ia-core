package com.ia.core.security.view.privilege.operation.context.filter.form;

import com.ia.core.security.service.model.privilege.PrivilegeDTO;
import com.ia.core.security.view.privilege.operation.context.filter.page.FilterRequestCollectionPageViewModel;
import com.ia.core.service.dto.filter.FilterRequestDTO;
import com.ia.core.service.dto.request.SearchRequestDTO;
import com.ia.core.service.util.JsonUtil;
import com.ia.core.view.components.form.viewModel.FormViewModel;
import com.ia.core.view.utils.DataProviderFactory;

import java.util.Collection;
import java.util.Collections;
import java.util.Set;

/**
 * View Model do formulário de filtros de requisição de contexto de operação de privilégio.
 *
 * <p>Gerencia o estado do formulário de filtros de requisição,
 * incluindo a chave de contexto para filtragem, a conversão
 * JSON de filtros e o data provider para o campo de valor.</p>
 *
 * @author Israel Araújo
 * @since 1.0
 * @see FilterRequestCollectionFormView
 * @see FilterRequestCollectionPageViewModel
 */
public class FilterRequestCollectionFormViewModel
    extends FormViewModel<FilterRequestDTO> {

    private String contextKey;

    /**
     * Constrói uma nova instância do view model do formulário de filtros de requisição.
     *
     * @param config a configuração do view model (não pode ser null)
     */
    public FilterRequestCollectionFormViewModel(FilterRequestCollectionFormViewModelConfig config) {
        super(config);
    }

    /**
     * Retorna a configuração deste view model, tipada como {@link FilterRequestCollectionFormViewModelConfig}.
     *
     * @return a configuração do view model
     */
    @Override
    public FilterRequestCollectionFormViewModelConfig getConfig() {
        return (FilterRequestCollectionFormViewModelConfig) super.getConfig();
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
     * Serializa um filtro de requisição para uma string JSON.
     *
     * @param filter o filtro de requisição a serializar
     * @return a representação JSON do filtro
     */
    public String toJson(FilterRequestDTO filter) {
        return JsonUtil.toJson(filter);
    }

    /**
     * Desserializa uma string JSON para um filtro de requisição.
     *
     * @param json a string JSON a desserializar
     * @return o filtro de requisição desserializado
     */
    public FilterRequestDTO fromJson(String json) {
        return JsonUtil.fromJson(json, FilterRequestDTO.class);
    }

    /**
     * Retorna a coleção de filtros de contexto disponíveis,
     * filtrados pela chave de contexto atual se definida.
     *
     * @return a coleção de filtros de contexto, ou uma coleção vazia se o privilégio não estiver disponível
     */
    public Collection<FilterRequestDTO> getContextFilters() {
        PrivilegeDTO privilege = getConfig().getPrivilege().get();
        if (privilege == null) {
            return Collections.emptyList();
        }
        Collection<FilterRequestDTO> filters = getConfig().getPrivilegeManager().getContextFilters(privilege.getName());
        if (contextKey == null || contextKey.isEmpty()) {
            return filters;
        }
        return filters.stream()
            .filter(f -> f.getKey().equals(contextKey))
            .toList();
    }

    /**
     * Retorna o privilégio atual.
     *
     * @return o privilégio atual, ou {@code null} se não estiver disponível
     */
    public PrivilegeDTO getPrivilege() {
        return getConfig().getPrivilege().get();
    }

    /**
     * Retorna o nome do privilégio atual.
     *
     * @return o nome do privilégio, ou {@code null} se o privilégio não estiver disponível
     */
    public String getPrivilegeName() {
        PrivilegeDTO privilege = getConfig().getPrivilege().get();
        if (privilege == null) {
            return null;
        }
        return privilege.getName();
    }

    /**
     * Retorna o data provider para o campo de valor do filtro.
     *
     * <p>O data provider carrega os valores disponíveis a partir
     * do gerenciador de privilégios, com suporte a busca paginada.</p>
     *
     * @return o data provider para valores de filtro
     */
    public com.vaadin.flow.data.provider.DataProvider<String, String> getValueDataProvider() {
        return DataProviderFactory.createBaseDataProviderFromCallBacks(
            query -> {
                try {
                    PrivilegeDTO privilege = getConfig().getPrivilege().get();
                    if (privilege == null || getConfig().getPrivilegeManager() == null) {
                        return java.util.stream.Stream.empty();
                    }
                    String privilegeName = getPrivilegeName();
                    if (privilegeName == null) {
                        return java.util.stream.Stream.empty();
                    }
                    SearchRequestDTO request = query.getFilter()
                        .orElse(SearchRequestDTO.builder().build());
                    var pageResult = getConfig().getPrivilegeManager()
                        .getContextValues(privilegeName, request);
                    return pageResult.getContent().stream().map(Object::toString);
                } catch (Exception e) {
                    return java.util.stream.Stream.empty();
                }
            },
            query -> {
                try {
                    PrivilegeDTO privilege = getConfig().getPrivilege().get();
                    if (privilege == null || getConfig().getPrivilegeManager() == null) {
                        return 0;
                    }
                    String privilegeName = getPrivilegeName();
                    if (privilegeName == null) {
                        return 0;
                    }
                    SearchRequestDTO request = query.getFilter()
                        .orElse(SearchRequestDTO.builder().build());
                    var pageResult = getConfig().getPrivilegeManager()
                        .getContextValues(privilegeName, request);
                    return (int) pageResult.getTotalElements();
                } catch (Exception e) {
                    return 0;
                }
            },
            Set.of("name")
        );
    }

}
