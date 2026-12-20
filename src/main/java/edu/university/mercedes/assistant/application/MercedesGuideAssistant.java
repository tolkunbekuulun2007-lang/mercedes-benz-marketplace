package edu.university.mercedes.assistant.application;

import java.util.List;
import java.util.Locale;

/** Small offline guide used when the optional remote model is not configured. */
final class MercedesGuideAssistant {
    String reply(List<AssistantProvider.Turn> turns) {
        String input = turns.stream().filter(turn -> "user".equals(turn.role()))
                .reduce((first, second) -> second).map(AssistantProvider.Turn::content).orElse("");
        String normalized = input.toLowerCase(Locale.ROOT);
        String language = normalized.contains("language=ky") ? "ky" : normalized.contains("language=ru") ? "ru" : "en";
        String answer;
        if (contains(normalized, "s-class", "s class", "s-класс", "s класс", "s-классы", "с-класс")) {
            answer = language.equals("ru")
                    ? "S-Класс обычно выбирают ради максимального комфорта, пространства и представительского характера. E-Класс компактнее и практичнее для ежедневных поездок. Сравните конкретные год, состояние и комплектацию в объявлениях: оснащение зависит от автомобиля."
                    : language.equals("ky")
                    ? "S-Class көбүнчө ыңгайлуулук, кенен салон жана өкүлчүлүк деңгээли үчүн тандалат. E-Class күнүмдүк жүрүүгө чаканыраак жана практикалуураак. Жарыядагы жылын, абалын жана жабдылышын салыштырыңыз — комплектация унаага жараша өзгөрөт."
                    : "S-Class is generally chosen for maximum comfort, space and a flagship feel. E-Class is more compact and practical for daily driving. Compare the exact year, condition and equipment in each listing because specification varies by car.";
        } else if (contains(normalized, "e-class", "e class", "e-класс", "e класс")) {
            answer = language.equals("ru")
                    ? "E-Класс — сбалансированный выбор для ежедневных поездок и дальних дорог. Если важнее простор и представительский комфорт, сравните его с S-Классом. Проверьте историю обслуживания и комплектацию конкретного автомобиля."
                    : language.equals("ky")
                    ? "E-Class күнүмдүк сапарларга жана алыс жолго тең салмактуу тандоо. Кенендик жана жогорку комфорт маанилүү болсо, S-Class менен салыштырыңыз. Так унаанын тейлөө тарыхын жана комплектациясын текшериңиз."
                    : "E-Class is a balanced choice for everyday driving and longer trips. If cabin space and flagship comfort matter most, compare it with the S-Class. Check the individual car's service history and equipment.";
        } else if (contains(normalized, "amg", "самый мощ", "powerful", "күчтүү")) {
            answer = language.equals("ru")
                    ? "AMG — линейка автомобилей Mercedes-Benz с акцентом на динамику. Точная мощность зависит от модели, года и рынка; я не буду угадывать характеристики. Сравнивайте данные конкретного объявления и документы автомобиля."
                    : language.equals("ky")
                    ? "AMG — динамикага басым жасаган Mercedes-Benz моделдеринин линиясы. Так кубаттуулук модельге, жылына жана рынокко жараша болот; текшерилбеген санды айтпайм. Жарыядагы маалыматты жана унаанын документтерин салыштырыңыз."
                    : "AMG is Mercedes-Benz's performance-focused line. Exact output depends on model year and market, so I won't guess specifications. Compare the specific listing and the vehicle documents.";
        } else if (contains(normalized, "favorite", "избран", "тандалган")) {
            answer = language.equals("ru") ? "Нажмите сердечко на карточке автомобиля, чтобы сохранить его в избранное. Войдите в аккаунт, чтобы видеть сохранённые автомобили на других страницах."
                    : language.equals("ky") ? "Унааны сактоо үчүн карточкадагы жүрөк белгисин басыңыз. Башка беттерде көрүү үчүн аккаунтка кириңиз."
                    : "Use the heart on a vehicle card to save it. Sign in to access your saved cars across pages.";
        } else if (contains(normalized, "sell", "прод", "сат")) {
            answer = language.equals("ru") ? "Откройте раздел «Продать свой автомобиль» на странице покупки, заполните характеристики и добавьте фотографии. Новое объявление появится после проверки администратором."
                    : language.equals("ky") ? "Сатып алуу бетиндеги «Унааңызды сатуу» бөлүмүнө өтүп, мүнөздөмөлөрдү жана сүрөттөрдү кошуңуз. Жарыя администратор текшергенден кийин көрсөтүлөт."
                    : "Open Sell Your Car on the sales page, enter the vehicle details and add photos. Your listing becomes public after administrator review.";
        } else if (contains(normalized, "rent", "аренд", "ижара", "каршеринг", "car sharing")) {
            answer = language.equals("ru") ? "На странице Car Sharing можно выбрать один из доступных автомобилей, задать параметры поездки и отправить запрос. Доступность подтверждается для выбранного времени."
                    : language.equals("ky") ? "Каршеринг бетинде жеткиликтүү унааны тандап, сапардын убактысын көрсөтүп, суроо жөнөтсөңүз болот. Убакыттын жеткиликтүүлүгү текшерилет."
                    : "On Car Sharing, choose an available vehicle, set your trip time and send a request. Availability is checked for the selected time.";
        } else {
            answer = language.equals("ru") ? "Я могу помочь сравнить S-Класс и E-Класс, объяснить линейку AMG, подсказать по покупке и каршерингу. Для рекомендации напишите бюджет, город и как вы планируете использовать автомобиль."
                    : language.equals("ky") ? "S-Class менен E-Class моделдерин салыштырып, AMG тууралуу жана сатып алуу же каршеринг боюнча түшүндүрө алам. Сунуш үчүн бюджетиңизди, шаарыңызды жана унааны кандай колдонооруңузду жазыңыз."
                    : "I can compare S-Class and E-Class, explain AMG models and help with buying or car sharing. For a recommendation, tell me your budget, city and how you plan to use the car.";
        }
        String prefix = language.equals("ru") ? "Офлайн-помощник проекта: " : language.equals("ky") ? "Долбоордун офлайн жардамчысы: " : "Project guide: ";
        return prefix + answer;
    }

    private boolean contains(String input, String... phrases) {
        for (String phrase : phrases) if (input.contains(phrase)) return true;
        return false;
    }
}
