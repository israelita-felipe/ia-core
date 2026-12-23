package com.ia.core.service.attachment.dto;

import com.ia.core.model.attachment.Attachment;
import com.ia.core.service.dto.entity.AbstractBaseEntityDTO;
import com.ia.core.service.dto.request.SearchRequestDTO;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.Set;

/**
 * @author Israel Araújo
 * @param <T> tipo do anexo
 */
@Data
@SuperBuilder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class AttachmentDTO<T extends Attachment>
  extends AbstractBaseEntityDTO<T> {
  /** Serial UID */
  private static final long serialVersionUID = -603284728960194977L;
  /**
   * @return {@link SearchRequestDTO} de busca
   */
  public static final SearchRequestDTO getSearchRequest() {
    return new AttachmentSearchRequestDTO();
  }

  /**
   * @return Propriedades filtráveis
   */
  public static Set<String> propertyFilters() {
    return getSearchRequest().propertyFilters();
  }

  /**
   * Descrição
   */
  private String description;

  /**
   * Nome do arquivo.
   */
  @NotNull(message = AttachmentTranslator.VALIDATION.FILE_NAME_NOT_NULL)
  @NotBlank(message = AttachmentTranslator.VALIDATION.FILE_NAME_NOT_BLANK)
  private String filename;

  /**
   * Tamanho do arquivo em <i>bytes</i>.
   */
  @NotNull(message = AttachmentTranslator.VALIDATION.SIZE_NOT_NULL)
  private Long size;

  /**
   * É o MIME Type do arquivo
   */
  @NotNull(message = AttachmentTranslator.VALIDATION.MEDIA_TYPE_NOT_NULL)
  @NotBlank(message = AttachmentTranslator.VALIDATION.MEDIA_TYPE_NOT_BLANK)
  private String mediaType;

  /** Conteúdo base64 */
  @Transient
  private String content;

  @Override
  public AttachmentDTO<T> cloneObject() {
    return toBuilder().build();
  }

  /**
   * @return <code>true</code> se houver conteúdo no anexo
   */
  public boolean hasContent() {
    return content != null;
  }

  /**
   * @return <code>true</code> Se for vazio
   */
  public boolean isEmpty() {
    return size == null;
  }

  @Override
  public String toString() {
    StringBuilder builder = new StringBuilder();
    builder.append("AttachmentDTO [");
    if (filename != null) {
      builder.append("filename=");
      builder.append(filename);
      builder.append(", ");
    }
    if (mediaType != null) {
      builder.append("mediaType=");
      builder.append(mediaType);
      builder.append(", ");
    }
    if (size != null) {
      builder.append("size=");
      builder.append(size);
      builder.append(", ");
    }
    if (content != null) {
      builder.append("content=");
      builder.append(content);
    }
    builder.append("]");
    return builder.toString();
  }

  /**
   * Executa conjunto descrição.
   *
   * @param description descrição
   */
  public void setDescription(String description) {
      firePropertyChange(CAMPOS.DESCRIPTION, this.description, description);
      this.description = description;
  }

  /**
   * Define filename do anexo.
   *
   * @param filename valor de filename
   */
  public void setFilename(String filename) {
      firePropertyChange(CAMPOS.FILE_NAME, this.filename, filename);
      this.filename = filename;
  }

  /**
   * Define content do anexo.
   *
   * @param content valor de content
   */
  public void setContent(String content) {
      firePropertyChange(CAMPOS.CONTENT, this.content, content);
      this.content = content;
  }

  /**
   * Define size do anexo.
   *
   * @param size valor de size
   */
  public void setSize(Long size) {
      firePropertyChange(CAMPOS.SIZE, this.size, size);
      this.size = size;
  }

  /**
   * Define mediaType do anexo.
   *
   * @param mediaType valor de mediaType
   */
  public void setMediaType(String mediaType) {
      firePropertyChange(CAMPOS.MEDIA_TYPE, this.mediaType, mediaType);
      this.mediaType = mediaType;
  }

  @SuppressWarnings("javadoc")
  public static class CAMPOS
    extends AbstractBaseEntityDTO.CAMPOS {
    public static final String DESCRIPTION = "description";
    public static final String FILE_NAME = "filename";
    public static final String CONTENT = "content";
    public static final String SIZE = "size";
    public static final String MEDIA_TYPE = "mediaType";

    /**
     * @return todos os nomes de campos deste DTO
     */
    public static Set<String> values() {
        return Set.of(DESCRIPTION, FILE_NAME, CONTENT, SIZE, MEDIA_TYPE);
    }
  }
}
