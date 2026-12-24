package com.ia.core.view.components.form;

import com.ia.core.view.components.form.viewModel.FormViewModel;
import com.ia.core.view.components.form.viewModel.IFormViewModel;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.binder.PropertyDefinition;
import com.vaadin.flow.data.binder.ValidationResult;
import com.vaadin.flow.data.binder.Validator;
import com.vaadin.flow.data.validator.BeanValidator;
import jakarta.validation.Validation;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.io.Serializable;
import java.lang.annotation.Annotation;
import java.lang.reflect.Array;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * {@link Binder} de formulários de {@link FormViewModel} que aplica as
 * anotações Bean Validation do DTO do modelo aos bindings
 * {@code model.<propriedade>}.
 * <p>
 * O bean do binder é o próprio view model e a propriedade {@code model} é
 * genérica: em tempo de execução o tipo do DTO é apagado (erasure), então o
 * {@link com.vaadin.flow.data.binder.BeanValidationBinder} padrão não enxerga as
 * restrições declaradas no DTO. Este binder resolve o tipo do modelo a partir
 * do argumento genérico de {@link FormViewModel} (ou do modelo em memória) e,
 * para cada propriedade do modelo:
 * <ul>
 *   <li>aplica {@link Binder.BindingBuilder#asRequired(Validator)} quando o
 *       DTO declara {@link NotNull}, {@link NotEmpty}, {@link NotBlank} ou
 *       {@link Size} com {@code min() > 0}, deixando
 *       {@link Binder.Binding#isAsRequiredEnabled()} verdadeiro;</li>
 *   <li>adiciona um {@link BeanValidator} para o campo, validando também
 *       {@code @Size(max)}, padrões e demais restrições declaradas.</li>
 * </ul>
 *
 * @param <T> Tipo do modelo do formulário
 * @author Israel Araújo
 * @since 1.0.0
 */
public class FormModelBinder<T extends Serializable>
  extends Binder<IFormViewModel<T>> {

  /**
   * Serial UID.
   */
  private static final long serialVersionUID = 7307435510640688005L;

  /**
   * @param beanType tipo concreto do view model
   */
  @SuppressWarnings("unchecked")
  public FormModelBinder(Class<? extends IFormViewModel<T>> beanType) {
    super((Class<IFormViewModel<T>>) beanType, true);
  }

  @Override
  protected BindingBuilder<IFormViewModel<T>, ?> configureBinding(
    BindingBuilder<IFormViewModel<T>, ?> binding,
    PropertyDefinition<IFormViewModel<T>, ?> definition) {
    BindingBuilder<IFormViewModel<T>, ?> configured =
      super.configureBinding(binding, definition);
    return configureModelBinding(configured, definition.getName());
  }

  /**
   * Aplica as restrições do DTO ao binding de {@code model.<propriedade>}.
   *
   * @param binding      binding a configurar
   * @param propertyPath caminho da propriedade no bean do binder
   * @return binding configurado
   */
  @SuppressWarnings({"rawtypes", "unchecked"})
  private BindingBuilder<IFormViewModel<T>, ?> configureModelBinding(
    BindingBuilder<IFormViewModel<T>, ?> binding, String propertyPath) {
    String property = modelProperty(propertyPath);
    Class<?> modelType = getModelType();
    if (property == null || modelType == null) {
      return binding;
    }
    Class<?> holderType = resolveHolderType(modelType, property);
    if (holderType == null) {
      return binding;
    }
    String propertyName = leafProperty(property);
    BindingBuilder configured = binding;
    Validator beanValidator = createBeanValidator(holderType, propertyName);
    if (beanValidator != null) {
      configured = configured.withValidator(beanValidator);
    }
    if (isRequired(holderType, propertyName)) {
      String message = requiredMessage(holderType, propertyName);
      Validator<Object> requiredValidator = (value, context) ->
        isEmpty(value) ? ValidationResult.error(message) : ValidationResult.ok();
      configured = configured.asRequired(requiredValidator);
    }
    return configured;
  }

  /**
   * @param propertyPath caminho completo do binding
   * @return propriedade relativa ao modelo, ou {@code null} se o binding não
   *         aponta para o modelo
   */
  private String modelProperty(String propertyPath) {
    IFormViewModel<T> bean = getBean();
    String prefix = bean == null ? null : bean.getModelPrefix();
    if (propertyPath == null || prefix == null || prefix.isEmpty()) {
      return null;
    }
    String start = prefix + ".";
    return propertyPath.startsWith(start)
      ? propertyPath.substring(start.length())
      : null;
  }

  /**
   * @return tipo do DTO do modelo, resolvido pelo argumento genérico ou pelo
   *         modelo em memória
   */
  private Class<?> getModelType() {
    IFormViewModel<T> bean = getBean();
    if (bean == null) {
      return null;
    }
    Class<?> type = resolveModelType(bean.getClass());
    if (type == null && bean.getModel() != null) {
      type = bean.getModel().getClass();
    }
    return type;
  }

  /**
   * Resolve {@code T} de {@link FormViewModel} na hierarquia da classe.
   *
   * @param type classe do view model
   * @return tipo do modelo ou {@code null} se não resolvido
   */
  private static Class<?> resolveModelType(Class<?> type) {
    Map<TypeVariable<?>, Type> arguments = new HashMap<>();
    Class<?> current = type;
    while (current != null && !FormViewModel.class.equals(current)) {
      Type superType = current.getGenericSuperclass();
      if (!(superType instanceof ParameterizedType parameterized)) {
        current = current.getSuperclass();
        continue;
      }
      Class<?> raw = (Class<?>) parameterized.getRawType();
      TypeVariable<?>[] variables = raw.getTypeParameters();
      Type[] values = parameterized.getActualTypeArguments();
      for (int i = 0; i < variables.length; i++) {
        arguments.put(variables[i], resolveType(values[i], arguments));
      }
      current = raw;
    }
    if (current == null) {
      return null;
    }
    Type model = arguments.get(FormViewModel.class.getTypeParameters()[0]);
    return model instanceof Class<?> clazz ? clazz : null;
  }

  /**
   * @param type      tipo a resolver
   * @param arguments mapa de variáveis de tipo já resolvidas
   * @return tipo resolvido
   */
  private static Type resolveType(Type type, Map<TypeVariable<?>, Type> arguments) {
    Type resolved = type;
    while (resolved instanceof TypeVariable<?> variable
      && arguments.containsKey(variable)) {
      resolved = arguments.get(variable);
    }
    return resolved;
  }

  /**
   * Navega o caminho da propriedade (possivelmente aninhada) a partir do DTO.
   *
   * @param modelType tipo do DTO
   * @param property  caminho da propriedade
   * @return tipo que declara a última propriedade do caminho, ou {@code null}
   */
  private static Class<?> resolveHolderType(Class<?> modelType, String property) {
    String[] segments = property.split("\\.");
    Class<?> holder = modelType;
    for (int i = 0; i < segments.length; i++) {
      Class<?> type = propertyType(holder, segments[i]);
      if (type == null) {
        return null;
      }
      if (i < segments.length - 1) {
        holder = type;
      }
    }
    return holder;
  }

  /**
   * @param type     tipo do bean
   * @param property nome da propriedade
   * @return tipo da propriedade, ou {@code null} se não existir
   */
  private static Class<?> propertyType(Class<?> type, String property) {
    try {
      for (java.beans.PropertyDescriptor descriptor :
        java.beans.Introspector.getBeanInfo(type).getPropertyDescriptors()) {
        if (descriptor.getName().equals(property)) {
          return descriptor.getPropertyType();
        }
      }
    } catch (java.beans.IntrospectionException e) {
      return null;
    }
    return null;
  }

  /**
   * @param property caminho da propriedade
   * @return última propriedade do caminho
   */
  private static String leafProperty(String property) {
    int index = property.lastIndexOf('.');
    return index < 0 ? property : property.substring(index + 1);
  }

  /**
   * Cria um {@link BeanValidator} tolerante a valores cujo tipo em tempo de
   * execução não é compatível com a propriedade do DTO (ex.: binding direto de
   * uma entidade a um campo de id): nesse caso a validação do campo é
   * delegada às demais regras do binding.
   *
   * @param holderType   tipo que declara a propriedade
   * @param propertyName nome da propriedade
   * @return validador ou {@code null} quando Bean Validation não está
   *         disponível
   */
  @SuppressWarnings({"rawtypes", "unchecked"})
  private static Validator createBeanValidator(Class<?> holderType,
                                               String propertyName) {
    if (getJakartaValidator() == null) {
      return null;
    }
    Class<?> propertyType = propertyType(holderType, propertyName);
    if (propertyType == null) {
      return null;
    }
    BeanValidator beanValidator = new BeanValidator(holderType, propertyName);
    Validator<Object> validator = (value, context) -> {
      if (value != null && !box(propertyType).isInstance(value)) {
        return ValidationResult.ok();
      }
      return beanValidator.apply(value, context);
    };
    return validator;
  }

  /**
   * @param type tipo a converter
   * @return tipo boxed quando primitivo
   */
  private static Class<?> box(Class<?> type) {
    if (!type.isPrimitive()) {
      return type;
    }
    if (type == boolean.class) {
      return Boolean.class;
    }
    if (type == byte.class) {
      return Byte.class;
    }
    if (type == char.class) {
      return Character.class;
    }
    if (type == short.class) {
      return Short.class;
    }
    if (type == int.class) {
      return Integer.class;
    }
    if (type == long.class) {
      return Long.class;
    }
    if (type == float.class) {
      return Float.class;
    }
    if (type == double.class) {
      return Double.class;
    }
    return Void.class;
  }

  /**
   * @param holderType tipo que declara a propriedade
   * @param property   nome da propriedade
   * @return {@code true} se o DTO exige valor para a propriedade
   */
  private static boolean isRequired(Class<?> holderType, String property) {
    var descriptor = constraints(holderType, property);
    if (descriptor == null) {
      return false;
    }
    return descriptor.getConstraintDescriptors().stream()
      .map(jakarta.validation.metadata.ConstraintDescriptor::getAnnotation)
      .anyMatch(FormModelBinder::isRequiredAnnotation);
  }

  /**
   * @param annotation anotação de restrição
   * @return {@code true} para as restrições que indicam obrigatoriedade
   */
  private static boolean isRequiredAnnotation(Annotation annotation) {
    if (annotation instanceof NotNull || annotation instanceof NotEmpty
      || annotation instanceof NotBlank) {
      return true;
    }
    return annotation instanceof Size size && size.min() > 0;
  }

  /**
   * @param holderType tipo que declara a propriedade
   * @param property   nome da propriedade
   * @return mensagem da primeira restrição de obrigatoriedade, ou vazia
   */
  private static String requiredMessage(Class<?> holderType, String property) {
    var descriptor = constraints(holderType, property);
    if (descriptor == null) {
      return "";
    }
    for (jakarta.validation.metadata.ConstraintDescriptor<?> constraint :
      descriptor.getConstraintDescriptors()) {
      if (isRequiredAnnotation(constraint.getAnnotation())) {
        Object message = constraint.getAttributes().get("message");
        return message == null ? "" : message.toString();
      }
    }
    return "";
  }

  /**
   * @param holderType tipo que declara a propriedade
   * @param property   nome da propriedade
   * @return metadados das restrições, ou {@code null}
   */
  private static jakarta.validation.metadata.PropertyDescriptor constraints(
    Class<?> holderType, String property) {
    var validator = getJakartaValidator();
    if (validator == null) {
      return null;
    }
    return validator.getConstraintsForClass(holderType)
      .getConstraintsForProperty(property);
  }

  /**
   * @return validador Jakarta compartilhado, ou {@code null} quando não há
   *         implementação de Bean Validation no classpath
   */
  private static jakarta.validation.Validator getJakartaValidator() {
    return JakartaValidatorHolder.VALIDATOR;
  }

  /**
   * @param value valor do campo
   * @return {@code true} se o valor representa ausência de conteúdo
   */
  private static boolean isEmpty(Object value) {
    if (value == null) {
      return true;
    }
    if (value instanceof CharSequence sequence) {
      return sequence.toString().isBlank();
    }
    if (value instanceof Collection<?> collection) {
      return collection.isEmpty();
    }
    if (value instanceof Map<?, ?> map) {
      return map.isEmpty();
    }
    return value.getClass().isArray() && Array.getLength(value) == 0;
  }

  /**
   * Inicialização preguiçosa do validador Jakarta: a ausência de uma
   * implementação de Bean Validation no classpath não impede o uso do binder,
   * apenas desliga a validação do DTO.
   */
  private static final class JakartaValidatorHolder {
    private static final jakarta.validation.Validator VALIDATOR = create();

    private JakartaValidatorHolder() {
    }

    private static jakarta.validation.Validator create() {
      try {
        return Validation.buildDefaultValidatorFactory().getValidator();
      } catch (RuntimeException e) {
        return null;
      }
    }
  }
}
