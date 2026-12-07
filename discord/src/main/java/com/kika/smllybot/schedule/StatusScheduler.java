package com.kika.smllybot.schedule;

import com.kika.Config;
import com.kika.database.sql.user.bank.BankTable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class StatusScheduler {

    private static final Logger log = LoggerFactory.getLogger(StatusScheduler.class);

    public static void start() {
        String statusUrl = Config.getInstance().getString("status.URL");

        HttpClient client = HttpClient.newHttpClient();

        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(statusUrl)).GET().build();

        ScheduledExecutorService schedule = Executors.newScheduledThreadPool(1);

        Runnable reductionTask = () -> {
            try {
                client.sendAsync(request, HttpResponse.BodyHandlers.discarding());
            } catch (Exception e) {
                log.error("❌ Не удалось отправить GET запрос", e);
            }
        };

        schedule.scheduleAtFixedRate(reductionTask, 1, 15, TimeUnit.SECONDS);
    }

}
