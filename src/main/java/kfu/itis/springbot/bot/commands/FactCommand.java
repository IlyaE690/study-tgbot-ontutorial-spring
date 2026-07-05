package kfu.itis.springbot.bot.commands;

import kfu.itis.springbot.bot.events.MessageEvent;
import kfu.itis.springbot.bot.service.LocalizationService;
import kfu.itis.springbot.bot.service.UserSessionService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;

@Service
public class FactCommand implements Command {
    private final LocalizationService localizationService;
    private final ApplicationEventPublisher eventPublisher;
    private final UserSessionService userSessionService;

    public FactCommand(LocalizationService localization,
                       ApplicationEventPublisher eventPublisher,
                       UserSessionService userSessionService
    ) {
        this.localizationService = localization;
        this.eventPublisher = eventPublisher;
        this.userSessionService = userSessionService;
    }

    @Override
    public boolean canHandle(Update update) {
        if (!update.hasMessage() || !update.getMessage().hasText()) {
            return false;
        }
        String messageText = update.getMessage().getText();
        Long chatId = update.getMessage().getChatId();
        return messageText.equals(localizationService.getLocalizedMessage(chatId, "menu.fact"));
    }

    @Override
    public void handle(Update update) {
        Long chatId = update.getMessage().getChatId();
        SendMessage message = SendMessage.builder()
                .chatId(chatId.toString())
                .text("hard")
                .build();
        eventPublisher.publishEvent(new MessageEvent(this, message));
    }

    @Override
    public String getCommand() {
        return CommandName.FACT.getName();
    }
}