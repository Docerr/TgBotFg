package tg.bot.javabot;

import org.springframework.stereotype.Component;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Component
public class UpdateConsumer implements LongPollingSingleThreadUpdateConsumer {
    private static final String TOKEN = "8420835399:AAFDXjjrCPEdHXFPpNe0rHCPx5Fj3bSfyY8";

    private final TelegramClient telegramClient;

    public UpdateConsumer() {
        this.telegramClient = new OkHttpTelegramClient(TOKEN);
    }

    @Override
    public void consume(Update update) {
        if (update.hasMessage()) {
            String msgText = update.getMessage().getText();
            Long chatId = update.getMessage().getChatId();

            if (msgText.equals("/start")) {
                try {
                    sendMainMenu(chatId);
                } catch (TelegramApiException e) {
                    throw new RuntimeException(e);
                }
            } else {
                sendMessage(chatId, "Чел напиши /start и иди помойся");
            }
        }
        else if (update.hasCallbackQuery()) {
            handleCallbackQuery(update.getCallbackQuery());
        }
    }

    private void handleCallbackQuery(CallbackQuery callbackQuery) {
        var data = callbackQuery.getData();
        var chatId = callbackQuery.getFrom().getId();
//        var user = callbackQuery.getFrom();
        switch (data) {
            case "my_name" -> sendMyName(chatId);
            case "random" -> sendRandom(chatId);
            case "sanya" -> sendSanya(chatId);
            default -> sendMessage(chatId, "Чел иди помойся");
        }
    }

    private void sendMessage(Long chatId, String msg) {
        SendMessage message = SendMessage
                .builder()
                .text(msg)
                .chatId(chatId)
                .build();

        try {
            telegramClient.execute(message);
        } catch (TelegramApiException e) {
            throw new RuntimeException(e);
        }
    }

    private void sendSanya(Long chatId) {
        String negative = "Саня - лучший гей";
        String positive = "Саня - лучший";
        if (Math.random() > 0.5) {
            sendMessage(chatId, positive);
        } else sendMessage(chatId, negative);
    }

    private void sendRandom(Long chatId) {
        var randomInt = ThreadLocalRandom.current().nextInt();
        sendMessage(chatId, "Какой же хуйней ты маешься, число: " + randomInt);
    }

    private void sendMyName(Long chatId) {
        sendMessage(chatId, "Walter White");
    }

    private void sendMainMenu(Long chatId) throws TelegramApiException {
        SendMessage msg = SendMessage
                .builder()
                .text("Привет, ты сегодня: " + getRandomNickname())
                .chatId(chatId)
                .build();

        var buttonName = InlineKeyboardButton.builder()
                .text("Как меня зовут?")
                .callbackData("my_name")
                .build();

        var buttonRandom = InlineKeyboardButton.builder()
                .text("Случайное число")
                .callbackData("random")
                .build();

        var buttonSanya = InlineKeyboardButton.builder()
                .text("Саня - ???")
                .callbackData("sanya")
                .build();

        List<InlineKeyboardRow> keyboardRows = List.of(
                new InlineKeyboardRow(buttonName),
                new InlineKeyboardRow(buttonRandom),
                new InlineKeyboardRow(buttonSanya)
        );


        InlineKeyboardMarkup markup = new InlineKeyboardMarkup(keyboardRows);
        msg.setReplyMarkup(markup);
        telegramClient.execute(msg);

    }

    private String getRandomNickname() {
        if (Math.random() > 0.5) {
            return "Красава";
        } else return "Залупа";
    }
}
