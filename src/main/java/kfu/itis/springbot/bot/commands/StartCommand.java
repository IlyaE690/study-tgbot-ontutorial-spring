package kfu.itis.springbot.bot.commands;

import kfu.itis.springbot.bot.events.MessageEvent;
import kfu.itis.springbot.bot.service.KeyBoardService;
import kfu.itis.springbot.bot.service.LocalizationService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;


@Component
public class StartCommand implements Command {

    private final ApplicationEventPublisher eventPublisher;
    private final LocalizationService localizationService;
    private final KeyBoardService keyBoardService;

    public StartCommand(ApplicationEventPublisher eventPublisher, LocalizationService localizationService, KeyBoardService keyBoardService) {
        this.eventPublisher = eventPublisher;
        this.localizationService = localizationService;
        this.keyBoardService = keyBoardService;
    }

    @Override
    public boolean canHandle(Update update) {
        if (!update.hasMessage() || !update.getMessage().hasText()) {
            return false;
        }
        Long chatId = update.getMessage().getChatId();
        String localizedMessage = localizationService.getLocalizedMessage(chatId, "menu.start");

        return update.getMessage().getText().equals(localizedMessage);

    }

    @Override
    public void handle(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            long chatId = update.getMessage().getChatId();

            String localizedMessage = localizationService.getLocalizedMessage(chatId, "menu.welcome");

            SendMessage message = SendMessage
                    .builder()
                    .chatId(chatId)
                    .text(localizedMessage)
                    .replyMarkup(keyBoardService.mainMenu(chatId))
                    .build();
            eventPublisher.publishEvent(new MessageEvent(this, message));

        }
    }

    @Override
    public String getCommand() {
        return CommandName.START.getName();
    }
}
