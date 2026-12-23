package com.ia.core.view.manager;

import com.ia.core.service.dto.DTO;
import com.ia.core.service.exception.ServiceException;
import com.ia.core.service.usecase.CrudUseCase;
import com.ia.core.service.usecase.ValidationUseCase;
import com.ia.core.view.exception.ValidationException;

import java.io.Serializable;
import java.util.Collection;
import java.util.Collections;
import java.util.Objects;

/**
 * Interface base para serviços do tipo save.
 *
 * @param <D> Tipo de dado {@link DTO}
 * @author Israel Araújo
 */
public interface SaveBaseManager<D extends Serializable>
    extends BaseManager<D> {

    /**
     * Se é possível editar um objeto
     *
     * @param toSave Objeto a ser editado
     * @return <code>true</code> por padrão
     */
    default boolean canEdit(D toSave) {
        return true;
    }

    /**
     * Se é possível inserir o objeto
     *
     * @param toInsert Objeto a ser inserido
     * @return <code>true</code> por padrão
     */
    default boolean canInsert(D toInsert) {
        return true;
    }

    /**
     * @param dto O objeto {@link Serializable} a ser salvo.
     * @return Objeto <D> do tipo {@link Serializable} salvo.
     * @throws ValidationException exceção de validação.
     * @see CrudUseCase#save(Serializable)
     */
    default D save(D dto)
        throws ValidationException {
        Objects.requireNonNull(dto, "DTO não pode ser null");
        if (canInsert(dto)) {
            try {
                validate(dto);
                return getUseCase().save(dto);
            } catch (Exception e) {
                if (e instanceof ServiceException) {
                    throw new ValidationException((ServiceException) e);
                }
                Throwable cause = e.getCause();
                if (cause != null) {
                    if (cause instanceof ServiceException) {
                        throw new ValidationException((ServiceException) cause);
                    }
                    throw new ValidationException(cause.getMessage());
                }
                throw new ValidationException(e.getMessage());
            }
        }
        return dto;
    }

    /**
     * Atualiza um determinado objeto
     *
     * @param old     Objeto antigo
     * @param updated Novo objeto
     * @return O novo objeto atualizado
     * @throws ValidationException caso ocorram erros de validação
     */
    default D update(D old, D updated)
        throws ValidationException {
        Objects.requireNonNull(old, "Objeto antigo não pode ser null");
        Objects.requireNonNull(updated, "Objeto atualizado não pode ser null");
        if (canEdit(old)) {
            try {
                validate(updated);
                return getUseCase().save(updated);
            } catch (Exception e) {
                Throwable cause = e.getCause();
                if (cause != null) {
                    throw new ValidationException(cause.getMessage());
                }
                throw new ValidationException(e.getMessage());
            }
        }
        return old;
    }

    /**
     * Realiza a validação de um objeto.
     *
     * @param dto {@link DTO} a ser validado.
     * @return Coleção de erros apurados.
     */
    @SuppressWarnings("unchecked")
    default Collection<String> validate(D dto) {
        Objects.requireNonNull(dto, "DTO não pode ser null");
        if (getUseCase() instanceof ValidationUseCase<?> validationUseCase) {
            return ((ValidationUseCase<D>) validationUseCase).validate(dto);
        }
        return Collections.emptyList();
    }
}
