package com.example.taskmanager.util

fun parseNumberedList(text: String): List<String> {
    return text.lines()
        .map { it.trim() }
        .filter { it.isNotBlank() }
        .map { line ->
            // Remove leading numbering patterns like "1.", "1)", "1-", etc.
            var cleaned = line.replace(Regex("""^\s*\d+\s*[.\)|-]?\s*"""), "")
            
            // Remove bullets like "•"
            cleaned = cleaned.replace(Regex("""^[•]\s*"""), "")
            
            // Remove any leading non-letter characters
            cleaned = cleaned.dropWhile { !it.isLetter() }.trim()
            
            cleaned
        }
        .filter { it.isNotEmpty() }
}

