package org.referix.birthDayReload.playerdata;

import java.time.LocalDate;
import java.util.UUID;

public class PlayerData {

    private final UUID uniqueId;
    private volatile LocalDate birthday;
    private volatile int presentYear;
    private volatile int greetedYear;
    private volatile String wishes;

    public PlayerData(UUID uniqueId, LocalDate birthday, int presentYear, int greetedYear, String wishes) {
        this.uniqueId = uniqueId;
        this.birthday = birthday;
        this.presentYear = presentYear;
        this.greetedYear = greetedYear;
        this.wishes = wishes;
    }

    public PlayerData(UUID uniqueId) {
        this(uniqueId, null, 0, 0, "");
    }

    public UUID getUniqueId() {
        return uniqueId;
    }

    public LocalDate getBirthday() {
        return birthday;
    }

    public void setBirthday(LocalDate birthday) {
        this.birthday = birthday;
    }

    /** Рік, у якому гравець востаннє отримав подарунок. */
    public int getPresentYear() {
        return presentYear;
    }

    public void setPresentYear(int presentYear) {
        this.presentYear = presentYear;
    }

    /** Рік, у якому гравця востаннє привітали. */
    public int getGreetedYear() {
        return greetedYear;
    }

    public void setGreetedYear(int greetedYear) {
        this.greetedYear = greetedYear;
    }

    public String getWishes() {
        return wishes;
    }

    public void setWishes(String wishes) {
        this.wishes = wishes;
    }
}
