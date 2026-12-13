package ru.notes;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.CompletableFuture;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** Получает вид дня по производственному календарю РФ. */
public class HolidayService {
    private static final Logger LOG = LogManager.getLogger(HolidayService.class);
    private final HttpClient client;

    /** Ограничивает время установки соединения с сервисом. */
    public HolidayService() {
        client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(4)).build();
    }

    /**
     * Запрашивает код дня без блокировки графического интерфейса.
     * @param date выбранный день
     * @return будущая строка состояния
     */
    public CompletableFuture<String> request(LocalDate date) {
        String day = date.format(DateTimeFormatter.BASIC_ISO_DATE);
        URI url = URI.create("https://isdayoff.ru/" + day + "?cc=ru&holiday=1&pre=1");
        HttpRequest request = HttpRequest.newBuilder(url)
                .timeout(Duration.ofSeconds(8)).GET().build();
        return client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(reply -> readReply(date, reply))
                .exceptionally(error -> {
                    LOG.warn("Нет ответа isDayOff за {}", date, error);
                    return offline(date);
                });
    }

    /**
     * Отделяет успешный ответ от ошибки протокола HTTP.
     * @param date запрошенная дата
     * @param reply ответ сервиса
     * @return описание дня
     */
    private String readReply(LocalDate date, HttpResponse<String> reply) {
        if (reply.statusCode() != 200) {
            LOG.warn("isDayOff: HTTP {} за {}", reply.statusCode(), date);
            return offline(date);
        }
        String code = reply.body().strip();
        LOG.info("Календарь {}: код {}", date, code.length() < 5 ? code : "?");
        return describe(date, code);
    }

    /**
     * Расшифровывает код из документации isDayOff.
     * @param date день календаря
     * @param code код дня
     * @return сообщение для верхней части окна
     */
    static String describe(LocalDate date, String code) {
        String name = holidayName(date);
        return switch (code) {
            case "0" -> "Рабочий день · Праздника нет";
            case "1" -> name.isEmpty() ? "Выходной · Праздника нет" : "Праздник РФ · " + name;
            case "2" -> "Сокращённый рабочий день · Праздника нет";
            case "8" -> name.isEmpty() ? "Праздник РФ" : "Праздник РФ · " + name;
            default -> offline(date);
        };
    }

    /**
     * При недоступности API не делает предположений о переносах.
     * @param date выбранная дата
     * @return название известного праздника или предупреждение
     */
    static String offline(LocalDate date) {
        String name = holidayName(date);
        return name.isEmpty() ? "Нет данных isDayOff · Статус дня не проверен"
                : "Праздник РФ · " + name + " (по справочнику)";
    }

    /**
     * Находит название по перечню из статьи 112 ТК РФ.
     * @param date календарная дата
     * @return название праздника или пустая строка
     */
    static String holidayName(LocalDate date) {
        int key = date.getMonthValue() * 100 + date.getDayOfMonth();
        return switch (key) {
            case 101, 102, 103, 104, 105, 106, 108 -> "Новогодние каникулы";
            case 107 -> "Рождество Христово";
            case 223 -> "День защитника Отечества";
            case 308 -> "Международный женский день";
            case 501 -> "Праздник Весны и Труда";
            case 509 -> "День Победы";
            case 612 -> "День России";
            case 1104 -> "День народного единства";
            default -> "";
        };
    }
}
