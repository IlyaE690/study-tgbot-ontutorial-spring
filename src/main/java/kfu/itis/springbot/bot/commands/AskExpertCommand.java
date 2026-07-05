package kfu.itis.springbot.bot.commands;

import kfu.itis.springbot.bot.events.MessageEvent;
import kfu.itis.springbot.bot.model.UserState;
import kfu.itis.springbot.bot.service.AiService;
import kfu.itis.springbot.bot.service.LocalizationService;
import kfu.itis.springbot.bot.service.UserSessionService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;


@Component
public class AskExpertCommand implements Command {

    private final UserSessionService userSessionService;
    private final ApplicationEventPublisher eventPublisher;
    private final AiService aiService;

    public AskExpertCommand(
            UserSessionService userSessionService,
            ApplicationEventPublisher eventPublisher,
            AiService aiService) {
        this.userSessionService = userSessionService;
        this.eventPublisher = eventPublisher;
        this.aiService = aiService;
    }

    @Override
    public boolean canHandle(Update update) {
        if (!update.hasMessage() || !update.getMessage().hasText()) {
            return false;
        }
        Long chatId = update.getMessage().getChatId();
        UserState userState = userSessionService.getUserState(chatId);
        return userState != null &&
                userState.equals(UserState.WAITING_FOR_EXPERT_QUESTION);
    }

    @Override
    public void handle(Update update) {
        Long chatId = update.getMessage().getChatId();
        String question = update.getMessage().getText();
        String selectedExpertId = userSessionService.getSelectedExpertId(chatId);
        String answer = aiService.answerExpert(selectedExpertId, question, userSessionService.getLocale(chatId));

        userSessionService.setUserState(chatId, UserState.IDLE);
        SendMessage message = SendMessage.builder()
                .chatId(chatId.toString())
                .text(answer)
                .build();
        eventPublisher.publishEvent(new MessageEvent(this, message));
    }

    @Override
    public String getCommand() {
        return CommandName.ASK_EXPERT.getName();
    }
}
