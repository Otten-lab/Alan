package app;

import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;

import java.util.Arrays;
import java.util.Collections;

public class Keyboards {
    public static ReplyKeyboardMarkup mainMenu() {
        KeyboardRow r = new KeyboardRow();
        r.add(new KeyboardButton("Начать"));
        r.add(new KeyboardButton("Что внутри?"));
        r.add(new KeyboardButton("Политика данных"));
        ReplyKeyboardMarkup kb = new ReplyKeyboardMarkup();
        kb.setResizeKeyboard(true);
        kb.setKeyboard(Collections.singletonList(r));
        return kb;
    }
    public static ReplyKeyboardMarkup consent() {
        KeyboardRow r1 = new KeyboardRow();
        r1.add(new KeyboardButton("Согласен"));
        r1.add(new KeyboardButton("Отмена"));
        KeyboardRow r2 = new KeyboardRow();
        r2.add(new KeyboardButton("Главное меню"));
        ReplyKeyboardMarkup kb = new ReplyKeyboardMarkup();
        kb.setResizeKeyboard(true);
        kb.setKeyboard(Arrays.asList(r1, r2));
        return kb;
    }
    public static ReplyKeyboardMarkup gender() {
        KeyboardRow r1 = new KeyboardRow();
        r1.add(new KeyboardButton("Мужчина"));
        r1.add(new KeyboardButton("Женщина"));
        r1.add(new KeyboardButton("Скрыть"));
        KeyboardRow r2 = new KeyboardRow();
        r2.add(new KeyboardButton("Главное меню"));
        ReplyKeyboardMarkup kb = new ReplyKeyboardMarkup();
        kb.setResizeKeyboard(true);
        kb.setKeyboard(Arrays.asList(r1, r2));
        return kb;
    }
    public static ReplyKeyboardMarkup skipOrMenu() {
        KeyboardRow r1 = new KeyboardRow();
        r1.add(new KeyboardButton("Пропустить"));
        KeyboardRow r2 = new KeyboardRow();
        r2.add(new KeyboardButton("Главное меню"));
        ReplyKeyboardMarkup kb = new ReplyKeyboardMarkup();
        kb.setResizeKeyboard(true);
        kb.setKeyboard(Arrays.asList(r1, r2));
        return kb;
    }
    public static ReplyKeyboardMarkup abcd() {
        KeyboardRow r1 = new KeyboardRow();
        r1.add(new KeyboardButton("A"));
        r1.add(new KeyboardButton("B"));
        r1.add(new KeyboardButton("C"));
        r1.add(new KeyboardButton("D"));
        KeyboardRow r2 = new KeyboardRow();
        r2.add(new KeyboardButton("Главное меню"));
        ReplyKeyboardMarkup kb = new ReplyKeyboardMarkup();
        kb.setResizeKeyboard(true);
        kb.setKeyboard(Arrays.asList(r1, r2));
        return kb;
    }
    public static ReplyKeyboardMarkup yesNoMenu() {
        KeyboardRow r1 = new KeyboardRow();
        r1.add(new KeyboardButton("Про меня"));
        r1.add(new KeyboardButton("Не про меня"));
        KeyboardRow r2 = new KeyboardRow();
        r2.add(new KeyboardButton("Главное меню"));
        ReplyKeyboardMarkup kb = new ReplyKeyboardMarkup();
        kb.setResizeKeyboard(true);
        kb.setKeyboard(Arrays.asList(r1, r2));
        return kb;
    }
}
