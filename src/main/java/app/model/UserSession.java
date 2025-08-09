package app.model;

import java.time.LocalDate;
import java.util.*;

public class UserSession {
    public long chatId;
    public State state = State.IDLE;

    // анкета
    public String name;
    public String gender; // "Мужчина", "Женщина", "Скрыть"
    public String city;
    public String birthDateRaw; // как ввёл пользователь

    // квиз
    public int quizIndex = 0; // 0..19
    public final List<String> quizAnswers = new ArrayList<>(); // "A"/"B"/"C"/"D"

    // лексикон
    public int lexiconIndex = 0; // 0..3
    public final Map<String, String> lexiconVotes = new LinkedHashMap<>(); // тип -> "про меня"/"не про меня"

    public UserSession(long chatId) {
        this.chatId = chatId;
    }

    public void reset() {
        state = State.IDLE;
        name = null; gender = null; city = null; birthDateRaw = null;
        quizIndex = 0; quizAnswers.clear();
        lexiconIndex = 0; lexiconVotes.clear();
    }
}
