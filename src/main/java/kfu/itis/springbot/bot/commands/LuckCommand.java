package kfu.itis.springbot.bot.commands;

import kfu.itis.springbot.bot.events.MemberEvent;
import kfu.itis.springbot.bot.events.MessageEvent;
import kfu.itis.springbot.bot.service.LocalizationService;
import kfu.itis.springbot.bot.service.PromoService;
import kfu.itis.springbot.bot.service.UserSessionService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

@Service
public class LuckCommand implements Command {

    private final LocalizationService localizationService;
    private final UserSessionService userSessionService;
    private final ApplicationEventPublisher eventPublisher;
    private final PromoService promoService;

    @Value("${javalib.channel}")
    private String javalibChannel;

    public LuckCommand(LocalizationService localizationService,
                       UserSessionService userSessionService,
                       ApplicationEventPublisher eventPublisher,
                       PromoService promoService
    ) {
        this.localizationService = localizationService;
        this.userSessionService = userSessionService;
        this.eventPublisher = eventPublisher;
        this.promoService = promoService;
    }

    @Override
    public boolean canHandle(Update update) {
        if (!update.hasMessage() || !update.getMessage().hasText()) {
            return false;
        }
        String messageText = update.getMessage().getText();
        Long chatId = update.getMessage().getChatId();
        return messageText.equals(localizationService.getLocalizedMessage(chatId, "menu.luck"));
    }

    @Override
    public void handle(Update update) {
        Long chatId = update.getMessage().getChatId();
        if (userSessionService.isPromocodeActivated(chatId)) {
            replyPromoAlreadyActivated(chatId);
            return;
        }
        checkSubscription(chatId);
    }

    private void checkSubscription(Long chatId) {
        MemberEvent event = new MemberEvent(
                this,
                javalibChannel,
                chatId
        );
        eventPublisher.publishEvent(event);


        CompletableFuture<Void> done = CompletableFuture.allOf(
                event.getIsMember()
        );

        done.thenRun(() -> {
            try {
                Boolean isMember = event.getIsMember().get();

                if (!isMember) {
                    replyNotSubscribed(chatId);
                    return;
                }
                givePromocode(chatId);
            }
            catch (InterruptedException | ExecutionException e) {
                throw new RuntimeException(e);
            }
        });
    }

    private void givePromocode(Long chatId) {
        String promocode = promoService.getAndActivatePromocode();
        if (promocode == null) {
            sendNoPromosMessage(chatId);
            return;
        }
        userSessionService.setPromoActivated(chatId);
        replySuccess(chatId, promocode);
    }

    private void replySuccess(Long chatId, String promocode) {
        String luckSuccessMsg = localizationService.getLocalizedMessage(
                chatId,
                "luck.success"
        );
        String successMessage = String.format(luckSuccessMsg, promocode);
        SendMessage message = SendMessage.builder()
                .chatId(chatId.toString())
                .text(successMessage)
                .build();
        eventPublisher.publishEvent(new MessageEvent(this, message));
    }

    private void sendNoPromosMessage(Long chatId) {
        String lackMessage = localizationService.getLocalizedMessage(
                chatId,
                "luck.lack.of.promos"
        );
        SendMessage message = SendMessage.builder()
                .chatId(chatId.toString())
                .text(lackMessage)
                .build();
        eventPublisher.publishEvent(new MessageEvent(this, message));
    }

    private void replyNotSubscribed(Long chatId) {
        String subscribeMessage = String.format(
                localizationService.getLocalizedMessage(chatId, "luck.subscribe.required"),
                javalibChannel
        );
        SendMessage message = SendMessage.builder()
                .chatId(chatId.toString())
                .text(subscribeMessage)
                .build();
        eventPublisher.publishEvent(new MessageEvent(this, message));
    }

    private void replyPromoAlreadyActivated(Long chatId) {
        String alreadyReceivedMessage = localizationService.getLocalizedMessage(
                chatId,
                "luck.already.received"
        );
        SendMessage message = SendMessage.builder()
                .chatId(chatId.toString())
                .text(alreadyReceivedMessage)
                .build();
        eventPublisher.publishEvent(new MessageEvent(this, message));
    }

    @Override
    public String getCommand() {
        return "";
    }
}
