package kfu.itis.springbot.bot.commands;

import kfu.itis.springbot.bot.events.MessageEvent;
import kfu.itis.springbot.bot.model.UserSession;
import kfu.itis.springbot.bot.service.KeyBoardService;
import kfu.itis.springbot.bot.service.LocalizationService;
import kfu.itis.springbot.bot.service.MessageTrackerService;
import kfu.itis.springbot.bot.service.UserSessionService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboard;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow;

import java.util.ArrayList;
import java.util.List;

@Component
public class LanguageCallbackCommand implements Command {

    private final ApplicationEventPublisher eventPublisher;
    private final LocalizationService localizationService;
    private final UserSessionService userSessionService;
    private final KeyBoardService keyboardService;
    private final MessageTrackerService messageTrackerService;

    public LanguageCallbackCommand(ApplicationEventPublisher eventPublisher,
                                   LocalizationService localizationService,
                                   UserSessionService userSessionService,
                                   KeyBoardService keyboardService,
                                   MessageTrackerService messageTrackerService) {
        this.eventPublisher = eventPublisher;
        this.localizationService = localizationService;
        this.userSessionService = userSessionService;
        this.keyboardService = keyboardService;
        this.messageTrackerService = messageTrackerService;
    }

    @Override
    public boolean canHandle(Update update) {
        if (!update.hasCallbackQuery()) {
            return false;
        }

        String callbackData = update.getCallbackQuery().getData();

        return callbackData.equals(LanguageCommand.LANG_RU) || callbackData.equals(LanguageCommand.LANG_EN);
    }

    @Override
    public void handle(Update update) {
        Long chatId = update.getCallbackQuery().getMessage().getChatId();
        String callbackData = update.getCallbackQuery().getData();
        messageTrackerService.deleteLastMessage(chatId);
        if (callbackData.equals(LanguageCommand.LANG_RU)) {
            userSessionService.setLocale(chatId, "ru");
            String switched = localizationService.getLocalizedMessage(
                    chatId,
                    "language.switched"
            );
            SendMessage message = SendMessage.builder()
                    .chatId(chatId.toString())
                    .replyMarkup(keyboardService.mainMenu(chatId))
                    .text(switched)
                    .build();
            eventPublisher.publishEvent(new MessageEvent(this, message));
        }
        else if (callbackData.equals(LanguageCommand.LANG_EN)) {
            userSessionService.setLocale(chatId, "en");
            String switched = localizationService.getLocalizedMessage(
                    chatId,
                    "language.switched"
            );
            SendMessage message = SendMessage.builder()
                    .chatId(chatId.toString())
                    .replyMarkup(keyboardService.mainMenu(chatId))
                    .text(switched)
                    .build();
            eventPublisher.publishEvent(new MessageEvent(this, message));
        }
    }


    @Override
    public String getCommand() {
        return CommandName.LANGUAGE.getName();
    }
}
