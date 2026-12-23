package com.ia.core.owl.service.axioma;

import com.ia.core.owl.model.axiom.Axioma;
import com.ia.core.service.repository.BaseEntityRepository;
import java.util.List;
/**
 * Repositório para acesso a dados de axioma.
 * <p>
 * Fornece métodos específicos para buscar e manipular axiomas OWL no banco de dados.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public interface AxiomaRepository
  extends BaseEntityRepository<Axioma> {

    List<Axioma> findByAtivoTrue();
}
