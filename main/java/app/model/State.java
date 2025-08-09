package app.model;

public enum State {
    IDLE,            // главное меню
    CONSENT,         // минимальное согласие
    ATTR_NAME,       // имя (обязательно)
    ATTR_GENDER,     // пол (опц.)
    ATTR_CITY,       // город (опц.)
    ATTR_BIRTHDATE,  // ДР (опц.)
    QUIZ,            // 20 вопросов
    LEXICON,         // 4 набора слов ("про меня/не про меня")
    DONE             // финал
}
