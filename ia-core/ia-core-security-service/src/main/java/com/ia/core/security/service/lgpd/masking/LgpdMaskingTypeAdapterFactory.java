package com.ia.core.security.service.lgpd.masking;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.google.gson.TypeAdapter;
import com.google.gson.TypeAdapterFactory;
import com.google.gson.annotations.SerializedName;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import com.ia.core.security.model.lgpd.annotations.LgpdPersonalData;
import com.ia.core.security.service.model.lgpd.masking.LgpdMaskingIntrospector;
import com.ia.core.security.service.model.lgpd.masking.LgpdMaskingIntrospector.MaskedField;
import com.ia.core.security.service.model.lgpd.masking.LgpdMaskingService;
import com.ia.core.service.util.JsonUtil;

import java.io.IOException;
import java.lang.reflect.Field;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/**
 * Fábrica de {@link TypeAdapter} do Gson que mascara campos anotados com
 * {@link LgpdPersonalData} ({@code mask != NONE}) na serialização.
 * <p>
 * Para tipos com campos anotados, o adapter delegado é envolvido: o objeto é
 * serializado para uma árvore JSON e somente os campos anotados são
 * substituídos pelo valor mascarado. A desserialização continua delegada sem
 * alteração, portanto requisições de escrita não são afetadas.
 * <p>
 * Usada pela trilha de auditoria ({@code LogOperationService}) através de
 * {@link #maskingGson()}, para que {@code oldValue}/{@code newValue} nunca
 * guardem o valor cru de dados pessoais.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LgpdMaskingService
 */
public final class LgpdMaskingTypeAdapterFactory implements TypeAdapterFactory {

    private LgpdMaskingTypeAdapterFactory() {
    }

    /**
     * Cria uma instância de {@link Gson} com os adaptadores de data/hora do
     * {@link JsonUtil} e o mascaramento LGPD habilitado.
     *
     * @return Gson configurado para mascarar dados pessoais na serialização
     */
    public static Gson maskingGson() {
        return new GsonBuilder()
            .registerTypeAdapter(LocalDateTime.class, new JsonUtil.LocalDateTimeTypeAdapter())
            .registerTypeAdapter(LocalTime.class, new JsonUtil.LocalTimeTypeAdapter())
            .registerTypeAdapter(LocalDate.class, new JsonUtil.LocalDateTypeAdapter())
            .registerTypeAdapterFactory(new LgpdMaskingTypeAdapterFactory())
            .create();
    }

    /**
     * Cria o adapter de mascaramento quando o tipo possui campos anotados.
     *
     * @param gson Gson em construção
     * @param type tipo a ser serializado
     * @param <T>  tipo do adapter
     * @return adapter que mascara os campos anotados, ou {@code null} para
     *         tipos sem anotação
     */
    @Override
    public <T> TypeAdapter<T> create(Gson gson, TypeToken<T> type) {
        if (gson == null || type == null) {
            return null;
        }
        Class<? super T> rawType = type.getRawType();
        List<MaskedField> maskedFields = LgpdMaskingIntrospector.maskedFields(rawType);
        if (maskedFields.isEmpty()) {
            return null;
        }
        TypeAdapter<T> delegate = gson.getDelegateAdapter(this, type);
        return new LgpdMaskingTypeAdapter<>(delegate, maskedFields);
    }

    /**
     * Adapter que mascara os campos anotados após a serialização delegada e
     * mantém a desserialização original.
     *
     * @param <T> tipo serializado
     */
    private static final class LgpdMaskingTypeAdapter<T> extends TypeAdapter<T> {

        private final TypeAdapter<T> delegate;
        private final List<MaskedField> maskedFields;

        private LgpdMaskingTypeAdapter(TypeAdapter<T> delegate, List<MaskedField> maskedFields) {
            this.delegate = delegate;
            this.maskedFields = maskedFields;
        }

        @Override
        public void write(JsonWriter out, T value) throws IOException {
            if (value == null) {
                out.nullValue();
                return;
            }
            JsonElement tree = delegate.toJsonTree(value);
            if (tree instanceof JsonObject object) {
                maskFields(object, value);
            }
            writeElement(out, tree);
        }

        @Override
        public T read(JsonReader in) throws IOException {
            return delegate.read(in);
        }

        private void maskFields(JsonObject object, T value) {
            for (MaskedField maskedField : maskedFields) {
                Field field = maskedField.field();
                String jsonName = jsonName(field);
                JsonElement element = object.get(jsonName);
                if (element == null || element.isJsonNull()) {
                    continue;
                }
                if (!String.class.equals(field.getType())) {
                    LgpdMaskingIntrospector.warnUnsupportedTypeOnce(value.getClass(), field.getName());
                    continue;
                }
                String raw = readField(field, value);
                if (raw != null) {
                    object.addProperty(jsonName, LgpdMaskingService.mask(maskedField.maskType(), raw));
                }
            }
        }

        private static String readField(Field field, Object value) {
            try {
                field.setAccessible(true);
                return (String) field.get(value);
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                // leitura defensiva: campo mantém o valor delegado
                return null;
            }
        }

        private static String jsonName(Field field) {
            SerializedName serializedName = field.getAnnotation(SerializedName.class);
            return serializedName != null ? serializedName.value() : field.getName();
        }

        /**
         * Escreve um {@link JsonElement} usando a API pública de {@link JsonWriter},
         * compatível também com o writer de árvore usado em serializações aninhadas.
         *
         * @param out     writer de destino
         * @param element elemento a escrever
         * @throws IOException em caso de falha de escrita
         */
        private static void writeElement(JsonWriter out, JsonElement element) throws IOException {
            if (element == null || element.isJsonNull()) {
                out.nullValue();
            } else if (element.isJsonPrimitive()) {
                writePrimitive(out, element.getAsJsonPrimitive());
            } else if (element.isJsonArray()) {
                out.beginArray();
                for (JsonElement item : element.getAsJsonArray()) {
                    writeElement(out, item);
                }
                out.endArray();
            } else {
                out.beginObject();
                for (var entry : element.getAsJsonObject().entrySet()) {
                    out.name(entry.getKey());
                    writeElement(out, entry.getValue());
                }
                out.endObject();
            }
        }

        private static void writePrimitive(JsonWriter out, JsonPrimitive primitive) throws IOException {
            if (primitive.isBoolean()) {
                out.value(primitive.getAsBoolean());
            } else if (primitive.isNumber()) {
                out.value(primitive.getAsNumber());
            } else {
                out.value(primitive.getAsString());
            }
        }
    }
}
