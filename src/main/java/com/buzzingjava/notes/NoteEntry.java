package com.buzzingjava.notes;

import java.time.LocalDate;

public record NoteEntry(String title, String link, LocalDate date, String subtitle) {}
