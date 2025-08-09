package app;

import app.data.Lexicon;
import app.data.Questions;
import app.model.State;
import app.model.UserSession;

import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class PersonalityBot extends TelegramLongPollingBot {
    private final String botName;
    private final String token;
    private final String n8nWebhook;
    private final Map<Long, UserSession> sessions = new ConcurrentHashMap<>();

    public PersonalityBot(String botName, String token, String n8nWebhook) {
        this.botName = botName;
        this.token = token;
        this.n8nWebhook = n8nWebhook;
    }

    @Override public String getBotUsername() { return botName; }
    @Override public String getBotToken() { return token; }

    @Override
    public void onUpdateReceived(Update update) {
        if (!update.hasMessage()) return;
        Message msg = update.getMessage();
        if (!msg.hasText()) return;

        long chatId = msg.getChatId();
        String text = msg.getText().trim();
        sessions.putIfAbsent(chatId, new UserSession(chatId));
        UserSession s = sessions.get(chatId);

        // глобальный сброс
        if ("/start".equals(text) || "Главное меню".equalsIgnoreCase(text)) {
            s.reset();
            s.state = State.IDLE;
            send(chatId,
                    "Привет! Цель бота — сделать персональный портрет по нескольким моделям (DISC, OCEAN, PAEI, Алан).\n" +
                            "Мы попросим имя (обязательно), а также опционально пол/город/дату рождения — " +
                            "чтобы учесть культурный и возрастной контекст.",
                    Keyboards.mainMenu());
            return;
        }

        // главное меню
        if (s.state == State.IDLE) {
            switch (text) {
                case "Начать" -> {
                    s.state = State.CONSENT;
                    send(chatId,
                            "Минимальное согласие: \n" +
                                    "• Имя (обязательно)\n" +
                                    "• Пол, Город, Дата рождения (опционально)\n\n" +
                                    "Данные используются только для формирования профиля и отправляются в ваш n8n.\n" +
                                    "Согласны?",
                            Keyboards.consent());
                    return;
                }
                case "Что внутри?" -> {
                    send(chatId,
                            "Сценарий: анкета → 20 вопросов (A/B/C/D) → базовый лексикон (4 набора слов) → " +
                                    "отправка в n8n → интегральный отчёт.",
                            Keyboards.mainMenu());
                    return;
                }
                case "Политика данных" -> {
                    send(chatId,
                            "Мы не храним данные на сервере бота: ответы держим только в оперативной памяти " +
                                    "до отправки в n8n по Webhook.",
                            Keyboards.mainMenu());
                    return;
                }
                default -> {
                    send(chatId, "Выберите действие из меню.", Keyboards.mainMenu());
                    return;
                }
            }
        }

        // согласие
        if (s.state == State.CONSENT) {
            if ("Согласен".equalsIgnoreCase(text)) {
                s.state = State.ATTR_NAME;
                send(chatId, "Отлично! Укажите, пожалуйста, ваше имя (обязательно).", Keyboards.skipOrMenu());
            } else if ("Отмена".equalsIgnoreCase(text)) {
                s.reset(); s.state = State.IDLE;
                send(chatId, "Ок, возвращаемся в главное меню.", Keyboards.mainMenu());
            } else {
                send(chatId, "Нажмите «Согласен» или «Отмена».", Keyboards.consent());
            }
            return;
        }

        // анкета
        switch (s.state) {
            case ATTR_NAME -> {
                if (text.equalsIgnoreCase("Пропустить") || text.isBlank()) {
                    send(chatId, "Имя — обязательное. Пожалуйста, введите имя.");
                    return;
                }
                s.name = text;
                s.state = State.ATTR_GENDER;
                send(chatId, "Пол (опционально): выберите или «Скрыть».", Keyboards.gender());
                return;
            }
            case ATTR_GENDER -> {
                if ("Мужчина".equalsIgnoreCase(text) || "Женщина".equalsIgnoreCase(text) || "Скрыть".equalsIgnoreCase(text)) {
                    s.gender = text;
                } else {
                    s.gender = "Скрыть";
                }
                s.state = State.ATTR_CITY;
                send(chatId, "Город (опционально). Можно «Пропустить».", Keyboards.skipOrMenu());
                return;
            }
            case ATTR_CITY -> {
                if (!"Пропустить".equalsIgnoreCase(text)) s.city = text;
                s.state = State.ATTR_BIRTHDATE;
                send(chatId, "Дата рождения (опц.), формат ДД.ММ.ГГГГ или «Пропустить».", Keyboards.skipOrMenu());
                return;
            }
            case ATTR_BIRTHDATE -> {
                if (!"Пропустить".equalsIgnoreCase(text)) s.birthDateRaw = text;
                // старт квиза
                s.state = State.QUIZ; s.quizIndex = 0; s.quizAnswers.clear();
                askQuestion(chatId, s);
                return;
            }
        }

        // квиз
        if (s.state == State.QUIZ) {
            if (!text.matches("[ABCD]")) {
                send(chatId, "Пожалуйста, выберите A / B / C / D или «Главное меню».", Keyboards.abcd());
                return;
            }
            s.quizAnswers.add(text);
            s.quizIndex++;
            if (s.quizIndex < Questions.size()) {
                askQuestion(chatId, s);
            } else {
                // переходим к лексикону
                s.state = State.LEXICON; s.lexiconIndex = 0; s.lexiconVotes.clear();
                askLexicon(chatId, s);
            }
            return;
        }

        // лексикон
        if (s.state == State.LEXICON) {
            if (!"Про меня".equalsIgnoreCase(text) && !"Не про меня".equalsIgnoreCase(text)) {
                send(chatId, "Выберите «Про меня» или «Не про меня», либо «Главное меню».", Keyboards.yesNoMenu());
                return;
            }
            String vote = text;
            String type = Lexicon.get(s.lexiconIndex).type;
            s.lexiconVotes.put(type, vote);
            s.lexiconIndex++;
            if (s.lexiconIndex < Lexicon.size()) {
                askLexicon(chatId, s);
            } else {
                // отправляем в n8n
                s.state = State.DONE;
                submitAndFinish(chatId, s);
                s.reset(); s.state = State.IDLE;
                send(chatId, "Готово! Отправили ответы в n8n. Вернуться в меню:", Keyboards.mainMenu());
            }
        }
    }

    private void askQuestion(long chatId, UserSession s) {
        var q = Questions.get(s.quizIndex);
        String msg = "Вопрос " + (s.quizIndex + 1) + " из " + Questions.size() + ":\n\n" + q.render() + "\n\nОтвет: A / B / C / D";
        send(chatId, msg, Keyboards.abcd());
    }

    private void askLexicon(long chatId, UserSession s) {
        var set = Lexicon.get(s.lexiconIndex);
        String msg = "Базовый лексикон (" + (s.lexiconIndex + 1) + " из " + Lexicon.size() + ")\n\n" +
                set.render() + "\n\nОтметьте: «Про меня» или «Не про меня».";
        send(chatId, msg, Keyboards.yesNoMenu());
    }

    private void submitAndFinish(long chatId, UserSession s) {
        record Payload(long chatId, String name, String gender, String city, String birthDate,
                       java.util.List<String> quizAnswers, java.util.Map<String,String> lexiconVotes) {}

        String safeName   = (s.name != null && !s.name.isBlank()) ? s.name.trim() : "Аноним";
        String safeGender = toHidden(s.gender);       // ← всегда "скрыто", если пусто/скрыто/пропущено
        String safeCity   = toHidden(s.city);         // ← всегда "скрыто", если пусто/пропущено
        String safeBirth  = toHidden(s.birthDateRaw); // ← всегда "скрыто", если пусто/пропущено

        Payload payload = new Payload(
                s.chatId, safeName, safeGender, safeCity, safeBirth, s.quizAnswers, s.lexiconVotes
        );
        try {
            N8nClient.postJson(n8nWebhook, payload);
            send(chatId, "Спасибо! Ответы отправлены на обработку.");
        } catch (Exception e) {
            send(chatId, "Не удалось отправить в n8n: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static String toHidden(String v) {
        if (v == null) return "скрыто";
        String t = v.trim();
        if (t.isEmpty()) return "скрыто";
        String low = t.toLowerCase(Locale.ROOT);
        if (low.equals("скрыто") || low.equals("скрыть") || low.equals("пропустить") || low.equals("—") || low.equals("-")) {
            return "скрыто";
        }
        return t;
    }

    private void send(long chatId, String text, org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup kb) {
        SendMessage sm = new SendMessage(String.valueOf(chatId), text);
        sm.setReplyMarkup(kb);
        exec(sm);
    }
    private void send(long chatId, String text) {
        exec(new SendMessage(String.valueOf(chatId), text));
    }
    private void exec(SendMessage sm) {
        try { execute(sm); } catch (TelegramApiException e) { e.printStackTrace(); }
    }
}
