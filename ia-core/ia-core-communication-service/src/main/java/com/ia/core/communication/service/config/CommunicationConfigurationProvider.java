package com.ia.core.communication.service.config;

import com.ia.core.communication.model.CommunicationModel;
import com.ia.core.model.configuracao.TipoConfiguracao;
import com.ia.core.service.configuracao.ConfigurationProvider;
import com.ia.core.service.configuracao.ConfigPropertyUtils;
import com.ia.core.service.configuracao.dto.ConfiguracaoSistemaDTO;
import lombok.Getter;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.Set;

/**
 * Provider de configuração para o módulo Communication.
 * <p>
 * Fornece configurações específicas para comunicação do sistema,
 * incluindo SMS, e-mail, WhatsApp e Telegram.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Component
@EnableConfigurationProperties(CommunicationProperties.class)
public class CommunicationConfigurationProvider implements ConfigurationProvider {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(CommunicationConfigurationProvider.class);


    private static final Set<String> ALLOWED_CHAVES = Set.of(
        CommunicationPropertiesConstants.SMS_ENABLED,
        CommunicationPropertiesConstants.SMS_PROVIDER,
        CommunicationPropertiesConstants.SMS_ACCOUNT_SID,
        CommunicationPropertiesConstants.SMS_AUTH_TOKEN,
        CommunicationPropertiesConstants.SMS_FROM_NUMBER,
        CommunicationPropertiesConstants.SMS_TIMEOUT,
        CommunicationPropertiesConstants.SMS_API_VERSION,
        CommunicationPropertiesConstants.SMS_MESSAGING_SERVICE_SID,
        CommunicationPropertiesConstants.EMAIL_ENABLED,
        CommunicationPropertiesConstants.EMAIL_HOST,
        CommunicationPropertiesConstants.EMAIL_PORT,
        CommunicationPropertiesConstants.EMAIL_USERNAME,
        CommunicationPropertiesConstants.EMAIL_PASSWORD,
        CommunicationPropertiesConstants.EMAIL_FROM_ADDRESS,
        CommunicationPropertiesConstants.EMAIL_USE_TLS,
        CommunicationPropertiesConstants.EMAIL_PROTOCOL,
        CommunicationPropertiesConstants.EMAIL_CONNECTION_TIMEOUT,
        CommunicationPropertiesConstants.EMAIL_WRITE_TIMEOUT,
        CommunicationPropertiesConstants.EMAIL_READ_TIMEOUT,
        CommunicationPropertiesConstants.EMAIL_DEBUG,
        CommunicationPropertiesConstants.WHATSAPP_ENABLED,
        CommunicationPropertiesConstants.WHATSAPP_API_URL,
        CommunicationPropertiesConstants.WHATSAPP_API_KEY,
        CommunicationPropertiesConstants.WHATSAPP_PHONE_NUMBER_ID,
        CommunicationPropertiesConstants.WHATSAPP_BUSINESS_ACCOUNT_ID,
         CommunicationPropertiesConstants.TELEGRAM_ENABLED,
         CommunicationPropertiesConstants.TELEGRAM_BOT_TOKEN,
         CommunicationPropertiesConstants.TELEGRAM_API_URL,
         CommunicationPropertiesConstants.TELEGRAM_PARSE_MODE,
         CommunicationPropertiesConstants.TELEGRAM_WEBHOOK_URL,
         CommunicationPropertiesConstants.TELEGRAM_CHAT_ID,
         CommunicationPropertiesConstants.TELEGRAM_ENABLE_HTML,
         CommunicationPropertiesConstants.TELEGRAM_TIMEOUT,
         CommunicationPropertiesConstants.FACEBOOK_ENABLED,
         CommunicationPropertiesConstants.FACEBOOK_API_URL,
         CommunicationPropertiesConstants.FACEBOOK_PAGE_ACCESS_TOKEN,
         CommunicationPropertiesConstants.FACEBOOK_PAGE_ID,
         CommunicationPropertiesConstants.TWITTER_X_ENABLED,
         CommunicationPropertiesConstants.TWITTER_X_API_URL,
         CommunicationPropertiesConstants.TWITTER_X_ACCESS_TOKEN,
         CommunicationPropertiesConstants.TWITTER_X_API_VERSION,
         CommunicationPropertiesConstants.INSTAGRAM_ENABLED,
         CommunicationPropertiesConstants.INSTAGRAM_API_URL,
         CommunicationPropertiesConstants.INSTAGRAM_ACCESS_TOKEN,
         CommunicationPropertiesConstants.INSTAGRAM_IG_USER_ID,
         CommunicationPropertiesConstants.INSTAGRAM_PAGE_ID,
        CommunicationPropertiesConstants.NOTIFICATION_DEFAULT_CHANNEL,
        CommunicationPropertiesConstants.NOTIFICATION_ASYNC_ENABLED,
        CommunicationPropertiesConstants.NOTIFICATION_RETRY_ATTEMPTS,
        CommunicationPropertiesConstants.NOTIFICATION_RETRY_DELAY,
        CommunicationPropertiesConstants.NOTIFICATION_TEMPLATES_ENABLED
    );

    @Getter
    private final CommunicationProperties communicationProperties;

    @Getter
    private final Properties properties;

    @Getter
    private List<ConfiguracaoSistemaDTO<?>> configurations;

    public CommunicationConfigurationProvider(CommunicationProperties communicationProperties) {
        this.communicationProperties = communicationProperties;
        this.properties = createProperties();
        this.configurations = buildConfigurations();
    }

    @Override
    public List<ConfiguracaoSistemaDTO<?>> getConfigurations() {
        return configurations;
    }

    @Override
    public String getModulo() {
        return CommunicationModel.NAME;
    }

    @Override
    public void validar(ConfiguracaoSistemaDTO<?> config) {
        if (!ALLOWED_CHAVES.contains(config.getChave())) {
            log.debug("Chave de configuração ignorada: {}", config.getChave());
            return;
        }

        switch (config.getChave()) {
            case CommunicationPropertiesConstants.SMS_TIMEOUT:
            case CommunicationPropertiesConstants.EMAIL_PORT:
                if (config.getValor() != null) {
                    try {
                        int value = Integer.parseInt(config.getValor());
                        if (value <= 0 || value > 65535) {
                            throw new IllegalArgumentException(
                                "Valor deve estar entre 1 e 65535: " + config.getValor());
                        }
                    } catch (NumberFormatException e) {
                        throw new IllegalArgumentException("Valor inválido: " + config.getValor());
                    }
                }
                break;
            case CommunicationPropertiesConstants.SMS_ENABLED,
                 CommunicationPropertiesConstants.EMAIL_ENABLED,
                 CommunicationPropertiesConstants.WHATSAPP_ENABLED,
                 CommunicationPropertiesConstants.TELEGRAM_ENABLED,
                 CommunicationPropertiesConstants.EMAIL_USE_TLS,
                 CommunicationPropertiesConstants.NOTIFICATION_ASYNC_ENABLED,
                 CommunicationPropertiesConstants.NOTIFICATION_TEMPLATES_ENABLED,
                 CommunicationPropertiesConstants.TELEGRAM_ENABLE_HTML,
                 CommunicationPropertiesConstants.FACEBOOK_ENABLED,
                 CommunicationPropertiesConstants.TWITTER_X_ENABLED,
                 CommunicationPropertiesConstants.INSTAGRAM_ENABLED:
                if (config.getValor() != null) {
                    Boolean.parseBoolean(config.getValor());
                }
                break;
            case CommunicationPropertiesConstants.EMAIL_CONNECTION_TIMEOUT,
                 CommunicationPropertiesConstants.EMAIL_WRITE_TIMEOUT,
                 CommunicationPropertiesConstants.EMAIL_READ_TIMEOUT,
                 CommunicationPropertiesConstants.NOTIFICATION_RETRY_ATTEMPTS,
                 CommunicationPropertiesConstants.TELEGRAM_TIMEOUT:
                if (config.getValor() != null) {
                    try {
                        int value = Integer.parseInt(config.getValor());
                        if (value < 0) {
                            throw new IllegalArgumentException(
                                "Valor deve ser não negativo: " + config.getValor());
                        }
                    } catch (NumberFormatException e) {
                        throw new IllegalArgumentException("Valor inválido: " + config.getValor());
                    }
                }
                break;
            default:
                break;
        }
        log.debug("Validação concluída para configuração Communication: {}", config.getChave());
    }

    @Override
    public void aplicar(ConfiguracaoSistemaDTO<?> config) {
        validar(config);

        String chave = config.getChave();
        String valor = config.getValor();

        ConfigPropertyUtils.aplicarConfiguracao(configurations, config);

        CommunicationProperties.SmsConfig sms = communicationProperties.getSms();
        CommunicationProperties.EmailConfig email = communicationProperties.getEmail();
        CommunicationProperties.WhatsAppConfig whatsapp = communicationProperties.getWhatsapp();
        CommunicationProperties.TelegramConfig telegram = communicationProperties.getTelegram();
        CommunicationProperties.FacebookConfig facebook = communicationProperties.getFacebook();
        CommunicationProperties.TwitterXConfig twitterX = communicationProperties.getTwitterX();
        CommunicationProperties.InstagramConfig instagram = communicationProperties.getInstagram();
        CommunicationProperties.NotificationConfig notification = communicationProperties.getNotification();

        switch (chave) {
            case CommunicationPropertiesConstants.SMS_ENABLED -> sms.setEnabled(Boolean.parseBoolean(valor));
            case CommunicationPropertiesConstants.SMS_PROVIDER -> sms.setProvider(valor);
            case CommunicationPropertiesConstants.SMS_ACCOUNT_SID -> sms.setAccountSid(valor);
            case CommunicationPropertiesConstants.SMS_AUTH_TOKEN -> sms.setAuthToken(valor);
            case CommunicationPropertiesConstants.SMS_FROM_NUMBER -> sms.setFromNumber(valor);
            case CommunicationPropertiesConstants.SMS_TIMEOUT -> sms.setTimeout(Integer.parseInt(valor));
            case CommunicationPropertiesConstants.SMS_API_VERSION -> sms.setApiVersion(valor);
            case CommunicationPropertiesConstants.SMS_MESSAGING_SERVICE_SID -> sms.setMessagingServiceSid(valor);
            case CommunicationPropertiesConstants.EMAIL_ENABLED -> email.setEnabled(Boolean.parseBoolean(valor));
            case CommunicationPropertiesConstants.EMAIL_HOST -> email.setHost(valor);
            case CommunicationPropertiesConstants.EMAIL_PORT -> email.setPort(Integer.parseInt(valor));
            case CommunicationPropertiesConstants.EMAIL_USERNAME -> email.setUsername(valor);
            case CommunicationPropertiesConstants.EMAIL_PASSWORD -> email.setPassword(valor);
            case CommunicationPropertiesConstants.EMAIL_FROM_ADDRESS -> email.setFromAddress(valor);
            case CommunicationPropertiesConstants.EMAIL_USE_TLS -> email.setUseTls(Boolean.parseBoolean(valor));
            case CommunicationPropertiesConstants.EMAIL_PROTOCOL -> email.setProtocol(valor);
            case CommunicationPropertiesConstants.EMAIL_CONNECTION_TIMEOUT -> email.setConnectionTimeout(Integer.parseInt(valor));
            case CommunicationPropertiesConstants.EMAIL_WRITE_TIMEOUT -> email.setWriteTimeout(Integer.parseInt(valor));
            case CommunicationPropertiesConstants.EMAIL_READ_TIMEOUT -> email.setReadTimeout(Integer.parseInt(valor));
            case CommunicationPropertiesConstants.EMAIL_DEBUG -> email.setDebug(Boolean.parseBoolean(valor));
            case CommunicationPropertiesConstants.WHATSAPP_ENABLED -> whatsapp.setEnabled(Boolean.parseBoolean(valor));
            case CommunicationPropertiesConstants.WHATSAPP_API_URL -> whatsapp.setApiUrl(valor);
            case CommunicationPropertiesConstants.WHATSAPP_API_KEY -> whatsapp.setApiKey(valor);
            case CommunicationPropertiesConstants.WHATSAPP_PHONE_NUMBER_ID -> whatsapp.setPhoneNumberId(valor);
            case CommunicationPropertiesConstants.WHATSAPP_BUSINESS_ACCOUNT_ID -> whatsapp.setBusinessAccountId(valor);
            case CommunicationPropertiesConstants.TELEGRAM_ENABLED -> telegram.setEnabled(Boolean.parseBoolean(valor));
            case CommunicationPropertiesConstants.TELEGRAM_BOT_TOKEN -> telegram.setBotToken(valor);
            case CommunicationPropertiesConstants.TELEGRAM_API_URL -> telegram.setApiUrl(valor);
            case CommunicationPropertiesConstants.TELEGRAM_PARSE_MODE -> telegram.setParseMode(valor);
            case CommunicationPropertiesConstants.TELEGRAM_WEBHOOK_URL -> telegram.setWebhookUrl(valor);
            case CommunicationPropertiesConstants.TELEGRAM_CHAT_ID -> telegram.setChatId(valor);
            case CommunicationPropertiesConstants.TELEGRAM_ENABLE_HTML -> telegram.setEnableHtml(Boolean.parseBoolean(valor));
            case CommunicationPropertiesConstants.TELEGRAM_TIMEOUT -> telegram.setTimeout(Integer.parseInt(valor));
            case CommunicationPropertiesConstants.FACEBOOK_ENABLED -> facebook.setEnabled(Boolean.parseBoolean(valor));
            case CommunicationPropertiesConstants.FACEBOOK_API_URL -> facebook.setApiUrl(valor);
            case CommunicationPropertiesConstants.FACEBOOK_PAGE_ACCESS_TOKEN -> facebook.setPageAccessToken(valor);
            case CommunicationPropertiesConstants.FACEBOOK_PAGE_ID -> facebook.setPageId(valor);
            case CommunicationPropertiesConstants.TWITTER_X_ENABLED -> twitterX.setEnabled(Boolean.parseBoolean(valor));
            case CommunicationPropertiesConstants.TWITTER_X_API_URL -> twitterX.setApiUrl(valor);
            case CommunicationPropertiesConstants.TWITTER_X_ACCESS_TOKEN -> twitterX.setAccessToken(valor);
            case CommunicationPropertiesConstants.TWITTER_X_API_VERSION -> twitterX.setApiVersion(valor);
            case CommunicationPropertiesConstants.INSTAGRAM_ENABLED -> instagram.setEnabled(Boolean.parseBoolean(valor));
            case CommunicationPropertiesConstants.INSTAGRAM_API_URL -> instagram.setApiUrl(valor);
            case CommunicationPropertiesConstants.INSTAGRAM_ACCESS_TOKEN -> instagram.setAccessToken(valor);
            case CommunicationPropertiesConstants.INSTAGRAM_IG_USER_ID -> instagram.setIgUserId(valor);
            case CommunicationPropertiesConstants.INSTAGRAM_PAGE_ID -> instagram.setPageId(valor);
            case CommunicationPropertiesConstants.NOTIFICATION_DEFAULT_CHANNEL -> notification.setDefaultChannel(valor);
            case CommunicationPropertiesConstants.NOTIFICATION_ASYNC_ENABLED -> notification.setAsyncEnabled(Boolean.parseBoolean(valor));
            case CommunicationPropertiesConstants.NOTIFICATION_RETRY_ATTEMPTS -> notification.setRetryAttempts(Integer.parseInt(valor));
            case CommunicationPropertiesConstants.NOTIFICATION_RETRY_DELAY -> notification.setRetryDelay(Long.parseLong(valor));
            case CommunicationPropertiesConstants.NOTIFICATION_TEMPLATES_ENABLED -> notification.setTemplatesEnabled(Boolean.parseBoolean(valor));
            default -> {
                log.debug("Chave de configuração Communication não mapeada para aplicação: {}", chave);
                return;
            }
        }

        this.properties.clear();
        this.properties.putAll(createProperties());

        log.info("Configuração Communication aplicada: chave={}, valor={}", chave, valor);
    }

    private List<ConfiguracaoSistemaDTO<?>> buildConfigurations() {
        List<ConfiguracaoSistemaDTO<?>> configs = new ArrayList<>();

        CommunicationProperties.SmsConfig sms = communicationProperties.getSms();
        CommunicationProperties.EmailConfig email = communicationProperties.getEmail();
        CommunicationProperties.WhatsAppConfig whatsapp = communicationProperties.getWhatsapp();
        CommunicationProperties.TelegramConfig telegram = communicationProperties.getTelegram();
        CommunicationProperties.FacebookConfig facebook = communicationProperties.getFacebook();
        CommunicationProperties.TwitterXConfig twitterX = communicationProperties.getTwitterX();
        CommunicationProperties.InstagramConfig instagram = communicationProperties.getInstagram();
        CommunicationProperties.NotificationConfig notification = communicationProperties.getNotification();

        // SMS
        add(configs, CommunicationPropertiesConstants.SMS_ENABLED, sms.isEnabled(), TipoConfiguracao.BOOLEAN, "SMS", "Habilitar envio de SMS", false);
        add(configs, CommunicationPropertiesConstants.SMS_PROVIDER, sms.getProvider(), TipoConfiguracao.STRING, "SMS", "Provedor de SMS", true);
        add(configs, CommunicationPropertiesConstants.SMS_ACCOUNT_SID, sms.getAccountSid(), TipoConfiguracao.STRING, "SMS", "Account SID do provedor", false);
        add(configs, CommunicationPropertiesConstants.SMS_AUTH_TOKEN, sms.getAuthToken(), TipoConfiguracao.STRING, "SMS", "Auth token do provedor", false);
        add(configs, CommunicationPropertiesConstants.SMS_FROM_NUMBER, sms.getFromNumber(), TipoConfiguracao.STRING, "SMS", "Número de origem", true);
        add(configs, CommunicationPropertiesConstants.SMS_TIMEOUT, sms.getTimeout(), TipoConfiguracao.INTEGER, "SMS", "Timeout em milissegundos", false);
        add(configs, CommunicationPropertiesConstants.SMS_API_VERSION, sms.getApiVersion(), TipoConfiguracao.STRING, "SMS", "Versão da API", true);
        add(configs, CommunicationPropertiesConstants.SMS_MESSAGING_SERVICE_SID, sms.getMessagingServiceSid(), TipoConfiguracao.STRING, "SMS", "SID do serviço de mensagens", true);

        // Email
        add(configs, CommunicationPropertiesConstants.EMAIL_ENABLED, email.isEnabled(), TipoConfiguracao.BOOLEAN, "E-mail", "Habilitar envio de e-mail", false);
        add(configs, CommunicationPropertiesConstants.EMAIL_HOST, email.getHost(), TipoConfiguracao.STRING, "E-mail", "Servidor SMTP", true);
        add(configs, CommunicationPropertiesConstants.EMAIL_PORT, email.getPort(), TipoConfiguracao.INTEGER, "E-mail", "Porta SMTP", false);
        add(configs, CommunicationPropertiesConstants.EMAIL_USERNAME, email.getUsername(), TipoConfiguracao.STRING, "E-mail", "Usuário SMTP", true);
        add(configs, CommunicationPropertiesConstants.EMAIL_PASSWORD, email.getPassword(), TipoConfiguracao.STRING, "E-mail", "Senha SMTP", false);
        add(configs, CommunicationPropertiesConstants.EMAIL_FROM_ADDRESS, email.getFromAddress(), TipoConfiguracao.STRING, "E-mail", "E-mail de origem", true);
        add(configs, CommunicationPropertiesConstants.EMAIL_USE_TLS, email.isUseTls(), TipoConfiguracao.BOOLEAN, "E-mail", "Usar TLS", false);
        add(configs, CommunicationPropertiesConstants.EMAIL_PROTOCOL, email.getProtocol(), TipoConfiguracao.STRING, "E-mail", "Protocolo SMTP", true);
        add(configs, CommunicationPropertiesConstants.EMAIL_CONNECTION_TIMEOUT, email.getConnectionTimeout(), TipoConfiguracao.INTEGER, "E-mail", "Timeout de conexão em ms", false);
        add(configs, CommunicationPropertiesConstants.EMAIL_WRITE_TIMEOUT, email.getWriteTimeout(), TipoConfiguracao.INTEGER, "E-mail", "Timeout de escrita em ms", false);
        add(configs, CommunicationPropertiesConstants.EMAIL_READ_TIMEOUT, email.getReadTimeout(), TipoConfiguracao.INTEGER, "E-mail", "Timeout de leitura em ms", false);
        add(configs, CommunicationPropertiesConstants.EMAIL_DEBUG, email.isDebug(), TipoConfiguracao.BOOLEAN, "E-mail", "Habilitar debug de e-mail", false);

        // WhatsApp
        add(configs, CommunicationPropertiesConstants.WHATSAPP_ENABLED, whatsapp.isEnabled(), TipoConfiguracao.BOOLEAN, "WhatsApp", "Habilitar WhatsApp", false);
        add(configs, CommunicationPropertiesConstants.WHATSAPP_API_URL, whatsapp.getApiUrl(), TipoConfiguracao.STRING, "WhatsApp", "URL da API", true);
        add(configs, CommunicationPropertiesConstants.WHATSAPP_API_KEY, whatsapp.getApiKey(), TipoConfiguracao.STRING, "WhatsApp", "Chave da API", false);
        add(configs, CommunicationPropertiesConstants.WHATSAPP_PHONE_NUMBER_ID, whatsapp.getPhoneNumberId(), TipoConfiguracao.STRING, "WhatsApp", "ID do número de telefone", true);
        add(configs, CommunicationPropertiesConstants.WHATSAPP_BUSINESS_ACCOUNT_ID, whatsapp.getBusinessAccountId(), TipoConfiguracao.STRING, "WhatsApp", "ID da conta business", true);

        // Telegram
        add(configs, CommunicationPropertiesConstants.TELEGRAM_ENABLED, telegram.isEnabled(), TipoConfiguracao.BOOLEAN, "Telegram", "Habilitar Telegram", false);
        add(configs, CommunicationPropertiesConstants.TELEGRAM_BOT_TOKEN, telegram.getBotToken(), TipoConfiguracao.STRING, "Telegram", "Token do bot", false);
        add(configs, CommunicationPropertiesConstants.TELEGRAM_API_URL, telegram.getApiUrl(), TipoConfiguracao.STRING, "Telegram", "URL da API", true);
        add(configs, CommunicationPropertiesConstants.TELEGRAM_PARSE_MODE, telegram.getParseMode(), TipoConfiguracao.STRING, "Telegram", "Modo de parse", true);
        add(configs, CommunicationPropertiesConstants.TELEGRAM_WEBHOOK_URL, telegram.getWebhookUrl(), TipoConfiguracao.STRING, "Telegram", "URL do webhook", true);
        add(configs, CommunicationPropertiesConstants.TELEGRAM_CHAT_ID, telegram.getChatId(), TipoConfiguracao.STRING, "Telegram", "ID do chat padrão", true);
        add(configs, CommunicationPropertiesConstants.TELEGRAM_ENABLE_HTML, telegram.isEnableHtml(), TipoConfiguracao.BOOLEAN, "Telegram", "Habilitar HTML", false);
        add(configs, CommunicationPropertiesConstants.TELEGRAM_TIMEOUT, telegram.getTimeout(), TipoConfiguracao.INTEGER, "Telegram", "Timeout em milissegundos", false);

        // Facebook
        add(configs, CommunicationPropertiesConstants.FACEBOOK_ENABLED, facebook.isEnabled(), TipoConfiguracao.BOOLEAN, "Facebook", "Habilitar Facebook", false);
        add(configs, CommunicationPropertiesConstants.FACEBOOK_API_URL, facebook.getApiUrl(), TipoConfiguracao.STRING, "Facebook", "URL da API", true);
        add(configs, CommunicationPropertiesConstants.FACEBOOK_PAGE_ACCESS_TOKEN, facebook.getPageAccessToken(), TipoConfiguracao.STRING, "Facebook", "Token da página", false);
        add(configs, CommunicationPropertiesConstants.FACEBOOK_PAGE_ID, facebook.getPageId(), TipoConfiguracao.STRING, "Facebook", "ID da página", true);

        // Twitter/X
        add(configs, CommunicationPropertiesConstants.TWITTER_X_ENABLED, twitterX.isEnabled(), TipoConfiguracao.BOOLEAN, "Twitter/X", "Habilitar Twitter/X", false);
        add(configs, CommunicationPropertiesConstants.TWITTER_X_API_URL, twitterX.getApiUrl(), TipoConfiguracao.STRING, "Twitter/X", "URL da API", true);
        add(configs, CommunicationPropertiesConstants.TWITTER_X_ACCESS_TOKEN, twitterX.getAccessToken(), TipoConfiguracao.STRING, "Twitter/X", "Token de acesso", false);
        add(configs, CommunicationPropertiesConstants.TWITTER_X_API_VERSION, twitterX.getApiVersion(), TipoConfiguracao.STRING, "Twitter/X", "Versão da API", true);

        // Instagram
        add(configs, CommunicationPropertiesConstants.INSTAGRAM_ENABLED, instagram.isEnabled(), TipoConfiguracao.BOOLEAN, "Instagram", "Habilitar Instagram", false);
        add(configs, CommunicationPropertiesConstants.INSTAGRAM_API_URL, instagram.getApiUrl(), TipoConfiguracao.STRING, "Instagram", "URL da API", true);
        add(configs, CommunicationPropertiesConstants.INSTAGRAM_ACCESS_TOKEN, instagram.getAccessToken(), TipoConfiguracao.STRING, "Instagram", "Token de acesso", false);
        add(configs, CommunicationPropertiesConstants.INSTAGRAM_IG_USER_ID, instagram.getIgUserId(), TipoConfiguracao.STRING, "Instagram", "ID do usuário", true);
        add(configs, CommunicationPropertiesConstants.INSTAGRAM_PAGE_ID, instagram.getPageId(), TipoConfiguracao.STRING, "Instagram", "ID da página", true);

        // Notificações gerais
        add(configs, CommunicationPropertiesConstants.NOTIFICATION_DEFAULT_CHANNEL, notification.getDefaultChannel(), TipoConfiguracao.STRING, "Notificações", "Canal padrão", false);
        add(configs, CommunicationPropertiesConstants.NOTIFICATION_ASYNC_ENABLED, notification.isAsyncEnabled(), TipoConfiguracao.BOOLEAN, "Notificações", "Envio assíncrono", false);
        add(configs, CommunicationPropertiesConstants.NOTIFICATION_RETRY_ATTEMPTS, notification.getRetryAttempts(), TipoConfiguracao.INTEGER, "Notificações", "Tentativas de reenvio", false);
        add(configs, CommunicationPropertiesConstants.NOTIFICATION_RETRY_DELAY, notification.getRetryDelay(), TipoConfiguracao.STRING, "Notificações", "Atraso entre reenvios em ms", false);
        add(configs, CommunicationPropertiesConstants.NOTIFICATION_TEMPLATES_ENABLED, notification.isTemplatesEnabled(), TipoConfiguracao.BOOLEAN, "Notificações", "Habilitar templates", false);

        return configs;
    }

    private void add(List<ConfiguracaoSistemaDTO<?>> configs, String chave, Object valor, TipoConfiguracao tipo, String categoria, String descricao, boolean somenteLeitura) {
        configs.add(ConfigPropertyUtils.criarConfiguracao(
                getModulo(), chave, valor, tipo, categoria, descricao, somenteLeitura));
    }

    private String convertValue(Object valor) {
        return ConfigPropertyUtils.convertValue(valor);
    }

    private Properties createProperties() {
        Properties properties = new Properties();

        CommunicationProperties.SmsConfig sms = communicationProperties.getSms();
        CommunicationProperties.EmailConfig email = communicationProperties.getEmail();
        CommunicationProperties.WhatsAppConfig whatsapp = communicationProperties.getWhatsapp();
        CommunicationProperties.TelegramConfig telegram = communicationProperties.getTelegram();
        CommunicationProperties.FacebookConfig facebook = communicationProperties.getFacebook();
        CommunicationProperties.TwitterXConfig twitterX = communicationProperties.getTwitterX();
        CommunicationProperties.InstagramConfig instagram = communicationProperties.getInstagram();
        CommunicationProperties.NotificationConfig notification = communicationProperties.getNotification();

        // SMS
        ConfigPropertyUtils.setBooleanProperty(properties, CommunicationPropertiesConstants.SMS_ENABLED, sms.isEnabled());
        ConfigPropertyUtils.setProperty(properties, CommunicationPropertiesConstants.SMS_PROVIDER, sms.getProvider());
        ConfigPropertyUtils.setProperty(properties, CommunicationPropertiesConstants.SMS_ACCOUNT_SID, sms.getAccountSid());
        ConfigPropertyUtils.setProperty(properties, CommunicationPropertiesConstants.SMS_AUTH_TOKEN, sms.getAuthToken());
        ConfigPropertyUtils.setProperty(properties, CommunicationPropertiesConstants.SMS_FROM_NUMBER, sms.getFromNumber());
        ConfigPropertyUtils.setProperty(properties, CommunicationPropertiesConstants.SMS_TIMEOUT, String.valueOf(sms.getTimeout()));
        ConfigPropertyUtils.setProperty(properties, CommunicationPropertiesConstants.SMS_API_VERSION, sms.getApiVersion());
        ConfigPropertyUtils.setProperty(properties, CommunicationPropertiesConstants.SMS_MESSAGING_SERVICE_SID, sms.getMessagingServiceSid());

        // Email
        ConfigPropertyUtils.setBooleanProperty(properties, CommunicationPropertiesConstants.EMAIL_ENABLED, email.isEnabled());
        ConfigPropertyUtils.setProperty(properties, CommunicationPropertiesConstants.EMAIL_HOST, email.getHost());
        ConfigPropertyUtils.setProperty(properties, CommunicationPropertiesConstants.EMAIL_PORT, String.valueOf(email.getPort()));
        ConfigPropertyUtils.setProperty(properties, CommunicationPropertiesConstants.EMAIL_USERNAME, email.getUsername());
        ConfigPropertyUtils.setProperty(properties, CommunicationPropertiesConstants.EMAIL_PASSWORD, email.getPassword());
        ConfigPropertyUtils.setProperty(properties, CommunicationPropertiesConstants.EMAIL_FROM_ADDRESS, email.getFromAddress());
        ConfigPropertyUtils.setBooleanProperty(properties, CommunicationPropertiesConstants.EMAIL_USE_TLS, email.isUseTls());
        ConfigPropertyUtils.setProperty(properties, CommunicationPropertiesConstants.EMAIL_PROTOCOL, email.getProtocol());
        ConfigPropertyUtils.setProperty(properties, CommunicationPropertiesConstants.EMAIL_CONNECTION_TIMEOUT, String.valueOf(email.getConnectionTimeout()));
        ConfigPropertyUtils.setProperty(properties, CommunicationPropertiesConstants.EMAIL_WRITE_TIMEOUT, String.valueOf(email.getWriteTimeout()));
        ConfigPropertyUtils.setProperty(properties, CommunicationPropertiesConstants.EMAIL_READ_TIMEOUT, String.valueOf(email.getReadTimeout()));
        ConfigPropertyUtils.setBooleanProperty(properties, CommunicationPropertiesConstants.EMAIL_DEBUG, email.isDebug());

        // WhatsApp
        ConfigPropertyUtils.setBooleanProperty(properties, CommunicationPropertiesConstants.WHATSAPP_ENABLED, whatsapp.isEnabled());
        ConfigPropertyUtils.setProperty(properties, CommunicationPropertiesConstants.WHATSAPP_API_URL, whatsapp.getApiUrl());
        ConfigPropertyUtils.setProperty(properties, CommunicationPropertiesConstants.WHATSAPP_API_KEY, whatsapp.getApiKey());
        ConfigPropertyUtils.setProperty(properties, CommunicationPropertiesConstants.WHATSAPP_PHONE_NUMBER_ID, whatsapp.getPhoneNumberId());
        ConfigPropertyUtils.setProperty(properties, CommunicationPropertiesConstants.WHATSAPP_BUSINESS_ACCOUNT_ID, whatsapp.getBusinessAccountId());

        // Telegram
        ConfigPropertyUtils.setBooleanProperty(properties, CommunicationPropertiesConstants.TELEGRAM_ENABLED, telegram.isEnabled());
        ConfigPropertyUtils.setProperty(properties, CommunicationPropertiesConstants.TELEGRAM_BOT_TOKEN, telegram.getBotToken());
        ConfigPropertyUtils.setProperty(properties, CommunicationPropertiesConstants.TELEGRAM_API_URL, telegram.getApiUrl());
        ConfigPropertyUtils.setProperty(properties, CommunicationPropertiesConstants.TELEGRAM_PARSE_MODE, telegram.getParseMode());
        ConfigPropertyUtils.setProperty(properties, CommunicationPropertiesConstants.TELEGRAM_WEBHOOK_URL, telegram.getWebhookUrl());
        ConfigPropertyUtils.setProperty(properties, CommunicationPropertiesConstants.TELEGRAM_CHAT_ID, telegram.getChatId());
        ConfigPropertyUtils.setBooleanProperty(properties, CommunicationPropertiesConstants.TELEGRAM_ENABLE_HTML, telegram.isEnableHtml());
        ConfigPropertyUtils.setProperty(properties, CommunicationPropertiesConstants.TELEGRAM_TIMEOUT, String.valueOf(telegram.getTimeout()));

        // Facebook
        ConfigPropertyUtils.setBooleanProperty(properties, CommunicationPropertiesConstants.FACEBOOK_ENABLED, facebook.isEnabled());
        ConfigPropertyUtils.setProperty(properties, CommunicationPropertiesConstants.FACEBOOK_API_URL, facebook.getApiUrl());
        ConfigPropertyUtils.setProperty(properties, CommunicationPropertiesConstants.FACEBOOK_PAGE_ACCESS_TOKEN, facebook.getPageAccessToken());
        ConfigPropertyUtils.setProperty(properties, CommunicationPropertiesConstants.FACEBOOK_PAGE_ID, facebook.getPageId());

        // Twitter/X
        ConfigPropertyUtils.setBooleanProperty(properties, CommunicationPropertiesConstants.TWITTER_X_ENABLED, twitterX.isEnabled());
        ConfigPropertyUtils.setProperty(properties, CommunicationPropertiesConstants.TWITTER_X_API_URL, twitterX.getApiUrl());
        ConfigPropertyUtils.setProperty(properties, CommunicationPropertiesConstants.TWITTER_X_ACCESS_TOKEN, twitterX.getAccessToken());
        ConfigPropertyUtils.setProperty(properties, CommunicationPropertiesConstants.TWITTER_X_API_VERSION, twitterX.getApiVersion());

        // Instagram
        ConfigPropertyUtils.setBooleanProperty(properties, CommunicationPropertiesConstants.INSTAGRAM_ENABLED, instagram.isEnabled());
        ConfigPropertyUtils.setProperty(properties, CommunicationPropertiesConstants.INSTAGRAM_API_URL, instagram.getApiUrl());
        ConfigPropertyUtils.setProperty(properties, CommunicationPropertiesConstants.INSTAGRAM_ACCESS_TOKEN, instagram.getAccessToken());
        ConfigPropertyUtils.setProperty(properties, CommunicationPropertiesConstants.INSTAGRAM_IG_USER_ID, instagram.getIgUserId());
        ConfigPropertyUtils.setProperty(properties, CommunicationPropertiesConstants.INSTAGRAM_PAGE_ID, instagram.getPageId());

        // Notificações gerais
        ConfigPropertyUtils.setProperty(properties, CommunicationPropertiesConstants.NOTIFICATION_DEFAULT_CHANNEL, notification.getDefaultChannel());
        ConfigPropertyUtils.setBooleanProperty(properties, CommunicationPropertiesConstants.NOTIFICATION_ASYNC_ENABLED, notification.isAsyncEnabled());
        ConfigPropertyUtils.setProperty(properties, CommunicationPropertiesConstants.NOTIFICATION_RETRY_ATTEMPTS, String.valueOf(notification.getRetryAttempts()));
        ConfigPropertyUtils.setProperty(properties, CommunicationPropertiesConstants.NOTIFICATION_RETRY_DELAY, String.valueOf(notification.getRetryDelay()));
        ConfigPropertyUtils.setBooleanProperty(properties, CommunicationPropertiesConstants.NOTIFICATION_TEMPLATES_ENABLED, notification.isTemplatesEnabled());

        return properties;
    }
}
