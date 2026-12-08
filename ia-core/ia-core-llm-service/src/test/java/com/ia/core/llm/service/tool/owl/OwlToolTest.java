package com.ia.core.llm.service.tool.owl;

import com.ia.core.llm.model.tool.OwlToolType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Testes unitários para {@link OwlTool}.
 */
class OwlToolTest {

    @Test
    @DisplayName("subclassOf cria ferramenta com tipo correto")
    void subclassOf() {
        OwlTool t = OwlTool.subclassOf("A", "B");
        t.setId("id1");
        assertThat(t.getTipo()).isEqualTo(OwlToolType.SUBCLASS_OF);
        assertThat(t.getParametros()).containsEntry("subClass", "A");
        assertThat(t.getParametros()).containsEntry("superClass", "B");
        assertThat(t.execute()).isNotNull();
    }

    @Test
    @DisplayName("equivalentClasses cria ferramenta com tipo correto")
    void equivalentClasses() {
        OwlTool t = OwlTool.equivalentClasses("A", "B");
        t.setId("id2");
        assertThat(t.getTipo()).isEqualTo(OwlToolType.EQUIVALENT_CLASSES);
        assertThat(t.getParametros()).containsEntry("class1", "A");
        assertThat(t.getParametros()).containsEntry("class2", "B");
        assertThat(t.execute()).isNotNull();
    }

    @Test
    @DisplayName("objectPropertyDomain cria ferramenta")
    void objectPropertyDomain() {
        OwlTool t = OwlTool.objectPropertyDomain("p", "d");
        t.setId("id3");
        assertThat(t.getTipo()).isEqualTo(OwlToolType.OBJECT_PROPERTY_DOMAIN);
        assertThat(t.getParametros()).containsEntry("property", "p");
        assertThat(t.getParametros()).containsEntry("domain", "d");
        assertThat(t.execute()).isNotNull();
    }

    @Test
    @DisplayName("execute sem id lança exceção")
    void executeNoId() {
        OwlTool t = OwlTool.subclassOf("A", "B");
        assertThatThrownBy(t::execute).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("execute seta resultado")
    void executeSetsResult() {
        OwlTool t = OwlTool.subclassOf("A", "B");
        t.setId("id4");
        t.execute();
        assertThat(t.getResultado()).isNotNull();
    }
}
