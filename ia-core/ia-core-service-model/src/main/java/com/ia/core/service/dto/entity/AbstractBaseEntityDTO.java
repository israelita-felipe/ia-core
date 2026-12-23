package com.ia.core.service.dto.entity;

import com.ia.core.model.BaseEntity;
import com.ia.core.model.HasVersion;
import com.ia.core.service.dto.AbstractDTO;
import com.ia.core.service.dto.DTO;
import lombok.AllArgsConstructor;
import lombok.Builder.Default;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import java.io.Serializable;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * Classe base para DTO
 *
 * @param <T> {@link BaseEntity}
 * @author Israel Araújo
 * @see DTO
 */
@Data
@SuperBuilder(toBuilder = true)
@AllArgsConstructor
@NoArgsConstructor
public abstract class AbstractBaseEntityDTO<T extends Serializable>
    extends AbstractDTO<T>
    implements BaseEntityDTO<T>, Comparable<AbstractBaseEntityDTO<T>> {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AbstractBaseEntityDTO.class);

    /**
     * Serial UID
     */
    private static final long serialVersionUID = -2328890490324670831L;

    /**
     * Id padrão.
     */
    protected Long id;
    /**
     * Versão padrão do DTO
     */
    @Default
    protected Long version = HasVersion.DEFAULT_VERSION;

    /**
     * @param id {@link UUID}
     */
    public void setId(Long id) {
        firePropertyChange(CAMPOS.ID, this.id, id);
        this.id = id;
    }

    /**
     * @param version versão
     */
    @Override
    public void setVersion(Long version) {
        firePropertyChange(CAMPOS.VERSION, this.version, version);
        this.version = version;
    }

    @Override
    public AbstractBaseEntityDTO<T> copyObject() {
        AbstractBaseEntityDTO<T> copyObject = (AbstractBaseEntityDTO<T>) super.copyObject();
        copyObject.setId(null);
        copyObject.setVersion(HasVersion.DEFAULT_VERSION);
        return copyObject;
    }

    @Override
    public int compareTo(AbstractBaseEntityDTO<T> o) {
        if (this.id == null) {
            if (o.id == null) {
                return 0;
            }
            return -1;
        }
        if (o.id == null) {
            return 1;
        }
        return this.id.compareTo(o.id);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        AbstractBaseEntityDTO<?> other = (AbstractBaseEntityDTO<?>) obj;
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return id != null ? Objects.hash(id) : getClass().hashCode();
    }

    @SuppressWarnings("javadoc")
    public static class CAMPOS extends AbstractDTO.CAMPOS {
        public static final String ID = "id";
        public static final String VERSION = "version";

        /**
         * @return todos os nomes de campos deste DTO
         */
        public static Set<String> values() {
            return Set.of(ID, VERSION);
        }
    }

}
