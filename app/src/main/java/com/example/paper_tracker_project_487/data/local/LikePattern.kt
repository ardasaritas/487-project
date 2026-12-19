package com.example.paper_tracker_project_487.data.local

// Turns the search text into a pattern for SQL LIKE, e.g. "vision" -> "%vision%".
// "%" means "any text" in LIKE, so the word can be anywhere. An empty text gives "%%", which matches all.
// % and _ are special in LIKE. If the user types one, "!" in front makes it a normal character
// (PaperDao.search has ESCAPE '!').
fun likePattern(text: String): String {
    val escaped = text.replace("!", "!!").replace("%", "!%").replace("_", "!_")
    return "%$escaped%"
}
