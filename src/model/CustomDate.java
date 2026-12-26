package model;

import java.io.Serializable;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Custom Serializable Date class representing a calendar date (day, month, year).
 * Provides validation, formatting, and conversion to/from java.time.LocalDate.
 */
public class CustomDate implements Serializable, Comparable<CustomDate> {
    private static final long serialVersionUID = 1L;

    private int day;
    private int month;
    private int year;

    public CustomDate() {
        LocalDate today = LocalDate.now();
        this.day = today.getDayOfMonth();
        this.month = today.getMonthValue();
        this.year = today.getYear();
    }

    public CustomDate(int day, int month, int year) {
        if (!isValid(day, month, year)) {
            throw new IllegalArgumentException(
                String.format("Invalid date: %02d/%02d/%04d", day, month, year)
            );
        }
        this.day = day;
        this.month = month;
        this.year = year;
    }

    public static CustomDate fromLocalDate(LocalDate localDate) {
        if (localDate == null) {
            return new CustomDate();
        }
        return new CustomDate(localDate.getDayOfMonth(), localDate.getMonthValue(), localDate.getYear());
    }

    public static CustomDate parse(String text) {
        if (text == null || text.trim().isEmpty()) {
            return new CustomDate();
        }
        String[] parts = text.trim().split("[/\\-]");
        if (parts.length != 3) {
            throw new IllegalArgumentException("Date must be in dd/MM/yyyy format.");
        }
        int d = Integer.parseInt(parts[0].trim());
        int m = Integer.parseInt(parts[1].trim());
        int y = Integer.parseInt(parts[2].trim());
        return new CustomDate(d, m, y);
    }

    public static boolean isValid(int day, int month, int year) {
        if (year < 1900 || year > 2100) {
            return false;
        }
        try {
            LocalDate.of(year, month, day);
            return true;
        } catch (DateTimeException e) {
            return false;
        }
    }

    public LocalDate toLocalDate() {
        return LocalDate.of(year, month, day);
    }

    public int getDay() {
        return day;
    }

    public void setDay(int day) {
        if (!isValid(day, this.month, this.year)) {
            throw new IllegalArgumentException("Invalid day for current month/year.");
        }
        this.day = day;
    }

    public int getMonth() {
        return month;
    }

    public void setMonth(int month) {
        if (!isValid(this.day, month, this.year)) {
            throw new IllegalArgumentException("Invalid month for current day/year.");
        }
        this.month = month;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        if (!isValid(this.day, this.month, year)) {
            throw new IllegalArgumentException("Invalid year for current day/month.");
        }
        this.year = year;
    }

    @Override
    public int compareTo(CustomDate other) {
        if (other == null) return 1;
        return this.toLocalDate().compareTo(other.toLocalDate());
    }

    @Override
    public String toString() {
        return String.format("%02d/%02d/%04d", day, month, year);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CustomDate)) return false;
        CustomDate that = (CustomDate) o;
        return day == that.day && month == that.month && year == that.year;
    }

    @Override
    public int hashCode() {
        return Objects.hash(day, month, year);
    }
}
