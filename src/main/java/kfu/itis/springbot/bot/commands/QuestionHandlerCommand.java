package kfu.itis.springbot.bot.commands;

import kfu.itis.springbot.bot.events.MessageEvent;
import kfu.itis.springbot.bot.model.UserState;
import kfu.itis.springbot.bot.service.UserSessionService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.util.Locale;

@Service
public class QuestionHandlerCommand implements Command {
    private final UserSessionService userSessionService;
    private final ApplicationEventPublisher eventPublisher;

    public QuestionHandlerCommand(
            UserSessionService userSessionService,
            ApplicationEventPublisher eventPublisher
    ) {
        this.userSessionService = userSessionService;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public boolean canHandle(Update update) {
        if (!update.hasMessage() || !update.getMessage().hasText()) {
            return false;
        }
        Long chatId = update.getMessage().getChatId();
        UserState userState = userSessionService.getUserState(chatId);
        return userState.equals(UserState.WAITING_FOR_QUESTION);
    }

    @Override
    public void handle(Update update) {
        Long chatId = update.getMessage().getChatId();
        String question = update.getMessage().getText();
        Locale locale = userSessionService.getLocale(chatId);
        userSessionService.setUserState(chatId, UserState.IDLE);
        SendMessage message = SendMessage.builder()
                .chatId(chatId.toString())
                .text("hard")
                .build();
        eventPublisher.publishEvent(new MessageEvent(this, message));
    }

    @Override
    public String getCommand() {
        return CommandName.QUESTION_HANDLER.getName();
    }
}