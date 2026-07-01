package kfu.itis.springbot.bot.commands;

import kfu.itis.springbot.bot.events.MessageEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;


@Component
public class AboutCommand implements Command {

    private final ApplicationEventPublisher eventPublisher;

    public AboutCommand(ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    @Override
    public boolean canHandle(Update update) {
        if (!update.hasMessage() || !update.getMessage().hasText()) {
            return false;
        }

        return update.getMessage().getText().equals("/about");

    }

    @Override
    public void handle(Update update) {
        if (update.hasMessage() && update.getMessage().hasText()) {
            long chatId = update.getMessage().getChatId();

            SendMessage message = SendMessage
                    .builder()
                    .chatId(chatId)
                    .text("Ghbdtn")
                    .build();
            eventPublisher.publishEvent(new MessageEvent(this, message));

        }
    }

    @Override
    public String getCommand() {
        return CommandName.ABOUT.getName();
    }
}
