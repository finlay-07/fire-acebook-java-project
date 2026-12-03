package com.makersacademy.acebook.util;

import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component("timeAgo")   // lets templates call it as @timeAgo
public class TimeAgo {

    private static final DateTimeFormatter OLDER = DateTimeFormatter.ofPattern("d MMM yyyy");

    public String format(LocalDateTime time) {
        if (time == null) {
            return "";
        }

        long seconds = Duration.between(time, LocalDateTime.now()).getSeconds();

        if (seconds < 60) {
            return "Just now";
        }
        if (seconds < 3600) { // under an hour
            return (seconds / 60) + "m";
        }
        if (seconds < 86400) { // under 24 hours
            return (seconds / 3600) + "h";
        }
        if (seconds < 7 * 86400) { // in days
            return (seconds / 86400) + "d";
        }
        return time.format(OLDER);                 // e.g. "3 Dec 2026"
    }
}