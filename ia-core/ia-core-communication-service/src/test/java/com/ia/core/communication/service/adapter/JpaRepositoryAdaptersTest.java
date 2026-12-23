package com.ia.core.communication.service.adapter;

import com.ia.core.communication.model.contato.ContatoMensagem;
import com.ia.core.communication.model.contato.GrupoContato;
import com.ia.core.communication.model.mensagem.Mensagem;
import com.ia.core.communication.model.mensagem.ModeloMensagem;
import com.ia.core.communication.model.mensagem.StatusMensagem;
import com.ia.core.communication.model.mensagem.TipoCanal;
import com.ia.core.communication.service.contatomensagem.ContatoMensagemRepository;
import com.ia.core.communication.service.contatomensagem.adapter.ContatoMensagemJpaRepositoryAdapter;
import com.ia.core.communication.service.grupocontato.GrupoContatoRepository;
import com.ia.core.communication.service.grupocontato.adapter.GrupoContatoJpaRepositoryAdapter;
import com.ia.core.communication.service.mensagem.MensagemRepository;
import com.ia.core.communication.service.mensagem.adapter.MensagemJpaRepositoryAdapter;
import com.ia.core.communication.service.modelomensagem.ModeloMensagemRepository;
import com.ia.core.communication.service.modelomensagem.adapter.ModeloMensagemJpaRepositoryAdapter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Testes dos adaptadores JPA das portas de persistência.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Adaptadores JPA")
class JpaRepositoryAdaptersTest {

  @Mock
  private MensagemRepository mensagemRepository;
  @Mock
  private GrupoContatoRepository grupoContatoRepository;
  @Mock
  private ModeloMensagemRepository modeloMensagemRepository;
  @Mock
  private ContatoMensagemRepository contatoMensagemRepository;

  @Nested
  @DisplayName("MensagemJpaRepositoryAdapter")
  class MensagemAdapter {

    private MensagemJpaRepositoryAdapter adapter() {
      return new MensagemJpaRepositoryAdapter(mensagemRepository);
    }

    @Test
    @DisplayName("deve delegar operações básicas")
    void deveDelegarOperacoesBasicas() {
      Mensagem entity = new Mensagem();
      when(mensagemRepository.findAll()).thenReturn(List.of(entity));
      when(mensagemRepository.findById(1L)).thenReturn(Optional.of(entity));
      when(mensagemRepository.save(entity)).thenReturn(entity);
      when(mensagemRepository.existsById(1L)).thenReturn(true);
      when(mensagemRepository.count()).thenReturn(1L);
      MensagemJpaRepositoryAdapter adapter = adapter();

      assertThat(adapter.findAll()).containsExactly(entity);
      assertThat(adapter.findById(1L)).contains(entity);
      assertThat(adapter.save(entity)).isSameAs(entity);
      assertThat(adapter.existsById(1L)).isTrue();
      assertThat(adapter.count()).isEqualTo(1L);
      adapter.deleteById(1L);

      verify(mensagemRepository).deleteById(1L);
      assertThat(adapter.getJpaRepository()).isSameAs(mensagemRepository);
    }

    @Test
    @DisplayName("deve delegar consultas específicas")
    void deveDelegarConsultas() {
      Mensagem entity = new Mensagem();
      when(mensagemRepository.findByTipoCanal(TipoCanal.EMAIL)).thenReturn(List.of(entity));
      when(mensagemRepository.findByStatusMensagem(StatusMensagem.ENVIADA)).thenReturn(List.of(entity));
      when(mensagemRepository.findByIdExterno("ext")).thenReturn(Optional.of(entity));
      MensagemJpaRepositoryAdapter adapter = adapter();

      assertThat(adapter.findByTipoCanal(TipoCanal.EMAIL)).containsExactly(entity);
      assertThat(adapter.findByStatus(StatusMensagem.ENVIADA)).containsExactly(entity);
      assertThat(adapter.findByIdExterno("ext")).contains(entity);
    }
  }

  @Nested
  @DisplayName("GrupoContatoJpaRepositoryAdapter")
  class GrupoContatoAdapter {

    @Test
    @DisplayName("deve delegar operações básicas e consultas")
    void deveDelegar() {
      GrupoContato entity = new GrupoContato();
      when(grupoContatoRepository.findAll()).thenReturn(List.of(entity));
      when(grupoContatoRepository.findById(2L)).thenReturn(Optional.of(entity));
      when(grupoContatoRepository.save(entity)).thenReturn(entity);
      when(grupoContatoRepository.existsById(2L)).thenReturn(true);
      when(grupoContatoRepository.count()).thenReturn(5L);
      when(grupoContatoRepository.findByNome("grupo")).thenReturn(Optional.of(entity));
      when(grupoContatoRepository.findByAtivoTrue()).thenReturn(List.of(entity));
      GrupoContatoJpaRepositoryAdapter adapter =
          new GrupoContatoJpaRepositoryAdapter(grupoContatoRepository);

      assertThat(adapter.findAll()).containsExactly(entity);
      assertThat(adapter.findById(2L)).contains(entity);
      assertThat(adapter.save(entity)).isSameAs(entity);
      assertThat(adapter.existsById(2L)).isTrue();
      assertThat(adapter.count()).isEqualTo(5L);
      assertThat(adapter.findByNome("grupo")).contains(entity);
      assertThat(adapter.findAtivos()).containsExactly(entity);
      adapter.deleteById(2L);

      verify(grupoContatoRepository).deleteById(2L);
      assertThat(adapter.getJpaRepository()).isSameAs(grupoContatoRepository);
    }
  }

  @Nested
  @DisplayName("ModeloMensagemJpaRepositoryAdapter")
  class ModeloMensagemAdapter {

    @Test
    @DisplayName("deve delegar operações básicas e consultas")
    void deveDelegar() {
      ModeloMensagem entity = new ModeloMensagem();
      when(modeloMensagemRepository.findAll()).thenReturn(List.of(entity));
      when(modeloMensagemRepository.findById(3L)).thenReturn(Optional.of(entity));
      when(modeloMensagemRepository.save(entity)).thenReturn(entity);
      when(modeloMensagemRepository.existsById(3L)).thenReturn(true);
      when(modeloMensagemRepository.count()).thenReturn(3L);
      when(modeloMensagemRepository.findByNome("modelo")).thenReturn(Optional.of(entity));
      when(modeloMensagemRepository.findByAtivoTrue()).thenReturn(List.of(entity));
      ModeloMensagemJpaRepositoryAdapter adapter =
          new ModeloMensagemJpaRepositoryAdapter(modeloMensagemRepository);

      assertThat(adapter.findAll()).containsExactly(entity);
      assertThat(adapter.findById(3L)).contains(entity);
      assertThat(adapter.save(entity)).isSameAs(entity);
      assertThat(adapter.existsById(3L)).isTrue();
      assertThat(adapter.count()).isEqualTo(3L);
      assertThat(adapter.findByNome("modelo")).contains(entity);
      assertThat(adapter.findAtivos()).containsExactly(entity);
      adapter.deleteById(3L);

      verify(modeloMensagemRepository).deleteById(3L);
      assertThat(adapter.getJpaRepository()).isSameAs(modeloMensagemRepository);
    }
  }

  @Nested
  @DisplayName("ContatoMensagemJpaRepositoryAdapter")
  class ContatoMensagemAdapter {

    @Test
    @DisplayName("deve delegar operações básicas e consultas")
    void deveDelegar() {
      ContatoMensagem entity = new ContatoMensagem();
      when(contatoMensagemRepository.findAll()).thenReturn(List.of(entity));
      when(contatoMensagemRepository.findById(4L)).thenReturn(Optional.of(entity));
      when(contatoMensagemRepository.save(entity)).thenReturn(entity);
      when(contatoMensagemRepository.existsById(4L)).thenReturn(true);
      when(contatoMensagemRepository.count()).thenReturn(4L);
      when(contatoMensagemRepository.findByGrupoContatoId(9L)).thenReturn(List.of(entity));
      ContatoMensagemJpaRepositoryAdapter adapter =
          new ContatoMensagemJpaRepositoryAdapter(contatoMensagemRepository);

      assertThat(adapter.findAll()).containsExactly(entity);
      assertThat(adapter.findById(4L)).contains(entity);
      assertThat(adapter.save(entity)).isSameAs(entity);
      assertThat(adapter.existsById(4L)).isTrue();
      assertThat(adapter.count()).isEqualTo(4L);
      assertThat(adapter.findByGrupoContato(9L)).containsExactly(entity);
      adapter.deleteById(4L);

      verify(contatoMensagemRepository).deleteById(4L);
      assertThat(adapter.getJpaRepository()).isSameAs(contatoMensagemRepository);
    }
  }
}
