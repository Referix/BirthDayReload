package org.referix.birthDayReload.playerdata;

import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitRunnable;
import org.referix.birthDayReload.BirthdayService;
import org.referix.birthDayReload.utils.BirthdayCalendar;

import java.time.LocalDate;

/**
 * Щохвилини перевіряє, чи змінилася дата, і вітає іменинників, які вже онлайн.
 * Добовий таймер у тіках збивався б через лаги.
 */
public class PlayerRunnable extends BukkitRunnable {

    public static final long PERIOD_TICKS = 60 * 20L;

    private final BirthdayCalendar calendar;
    private final BirthdayService service;
    private LocalDate lastDate;

    public PlayerRunnable(BirthdayCalendar calendar, BirthdayService service) {
        this.calendar = calendar;
        this.service = service;
        this.lastDate = calendar.today();
    }

    @Override
    public void run() {
        LocalDate today = calendar.today();
        if (today.equals(lastDate)) return;
        lastDate = today;
        Bukkit.getOnlinePlayers().forEach(service::celebrate);
    }
}
