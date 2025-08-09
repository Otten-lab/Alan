package app;

import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

public class Main {
    public static void main(String[] args) throws Exception {
        String token = System.getenv("TG_TOKEN");
        String botName = System.getenv("TG_BOT_NAME");
        String n8nWebhook = System.getenv("N8N_WEBHOOK");



        if (token == null || token.isBlank()) throw new IllegalStateException("Env TG_TOKEN is not set");
        if (n8nWebhook == null || n8nWebhook.isBlank()) System.out.println("WARN: N8N_WEBHOOK not set");

        TelegramBotsApi api = new TelegramBotsApi(DefaultBotSession.class);
        api.registerBot(new PersonalityBot(botName, token, n8nWebhook));
        System.out.println("Bot started");
    }
}
