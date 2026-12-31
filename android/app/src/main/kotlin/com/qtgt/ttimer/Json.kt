/*
 * T-timer — interval timer for HIIT, Tabata and circuit training.
 * Copyright (C) 2026 qtgt (https://github.com/qtgt)
 * Free software under the GNU General Public License v3.0 or later (GPL-3.0-or-later).
 * Distributed WITHOUT ANY WARRANTY; see LICENSE for the full terms.
 */
package com.qtgt.ttimer

/**
 * Tiny dependency-free JSON reader/writer. Values map to Map<String, Any?>,
 * List<Any?>, String, Long, Double, Boolean and null. Keeping it in-house means
 * backup parsing and merging can be unit-tested on a plain JVM.
 */
object Json {
    class ParseException(message: String) : Exception(message)

    fun parse(text: String): Any? {
        val p = Parser(text)
        p.skipWs()
        val v = p.value()
        p.skipWs()
        if (!p.eof()) throw ParseException("Trailing characters")
        return v
    }

    fun stringify(value: Any?): String = buildString { write(this, value, -1, 0) }

    fun pretty(value: Any?): String = buildString { write(this, value, 2, 0) }

    private fun write(out: StringBuilder, value: Any?, indent: Int, depth: Int) {
        when (value) {
            null -> out.append("null")
            is Boolean -> out.append(if (value) "true" else "false")
            is Int, is Long -> out.append(value.toString())
            is Float, is Double -> {
                val d = (value as Number).toDouble()
                if (d == Math.floor(d) && !d.isInfinite() && Math.abs(d) < 1e15) out.append(d.toLong().toString())
                else out.append(d.toString())
            }
            is String -> quote(out, value)
            is Map<*, *> -> {
                if (value.isEmpty()) { out.append("{}"); return }
                out.append('{')
                var first = true
                for ((k, v) in value) {
                    if (!first) out.append(',')
                    first = false
                    if (indent >= 0) { out.append('\n'); pad(out, indent * (depth + 1)) }
                    quote(out, k.toString())
                    out.append(if (indent >= 0) ": " else ":")
                    write(out, v, indent, depth + 1)
                }
                if (indent >= 0) { out.append('\n'); pad(out, indent * depth) }
                out.append('}')
            }
            is Iterable<*> -> {
                val items = value.toList()
                if (items.isEmpty()) { out.append("[]"); return }
                out.append('[')
                var first = true
                for (v in items) {
                    if (!first) out.append(',')
                    first = false
                    if (indent >= 0) { out.append('\n'); pad(out, indent * (depth + 1)) }
                    write(out, v, indent, depth + 1)
                }
                if (indent >= 0) { out.append('\n'); pad(out, indent * depth) }
                out.append(']')
            }
            else -> quote(out, value.toString())
        }
    }

    private fun pad(out: StringBuilder, n: Int) {
        for (i in 0 until n) out.append(' ')
    }

    private fun quote(out: StringBuilder, s: String) {
        out.append('"')
        for (ch in s) {
            when (ch) {
                '"' -> out.append("\\\"")
                '\\' -> out.append("\\\\")
                '\n' -> out.append("\\n")
                '\r' -> out.append("\\r")
                '\t' -> out.append("\\t")
                '\b' -> out.append("\\b")
                '\u000C' -> out.append("\\f")
                else -> if (ch < ' ') out.append(String.format("\\u%04x", ch.code)) else out.append(ch)
            }
        }
        out.append('"')
    }

    private class Parser(private val s: String) {
        private var i = 0

        fun eof() = i >= s.length

        fun skipWs() {
            while (i < s.length) {
                val c = s[i]
                if (c == ' ' || c == '\t' || c == '\n' || c == '\r') i++ else break
            }
        }

        fun value(): Any? {
            skipWs()
            if (eof()) throw ParseException("Unexpected end of input")
            return when (val c = s[i]) {
                '{' -> obj()
                '[' -> arr()
                '"' -> str()
                't' -> literal("true", true)
                'f' -> literal("false", false)
                'n' -> literal("null", null)
                else -> if (c == '-' || c in '0'..'9') num() else throw ParseException("Unexpected character '$c'")
            }
        }

        private fun literal(word: String, result: Any?): Any? {
            if (!s.startsWith(word, i)) throw ParseException("Invalid literal")
            i += word.length
            return result
        }

        private fun obj(): Map<String, Any?> {
            i++ // {
            val map = LinkedHashMap<String, Any?>()
            skipWs()
            if (!eof() && s[i] == '}') { i++; return map }
            while (true) {
                skipWs()
                if (eof() || s[i] != '"') throw ParseException("Expected key")
                val key = str()
                skipWs()
                if (eof() || s[i] != ':') throw ParseException("Expected ':'")
                i++
                map[key] = value()
                skipWs()
                if (eof()) throw ParseException("Unterminated object")
                when (s[i]) {
                    ',' -> i++
                    '}' -> { i++; return map }
                    else -> throw ParseException("Expected ',' or '}'")
                }
            }
        }

        private fun arr(): List<Any?> {
            i++ // [
            val list = ArrayList<Any?>()
            skipWs()
            if (!eof() && s[i] == ']') { i++; return list }
            while (true) {
                list.add(value())
                skipWs()
                if (eof()) throw ParseException("Unterminated array")
                when (s[i]) {
                    ',' -> i++
                    ']' -> { i++; return list }
                    else -> throw ParseException("Expected ',' or ']'")
                }
            }
        }

        private fun str(): String {
            i++ // opening quote
            val sb = StringBuilder()
            while (true) {
                if (eof()) throw ParseException("Unterminated string")
                val c = s[i++]
                when {
                    c == '"' -> return sb.toString()
                    c == '\\' -> {
                        if (eof()) throw ParseException("Unterminated escape")
                        when (val e = s[i++]) {
                            '"' -> sb.append('"')
                            '\\' -> sb.append('\\')
                            '/' -> sb.append('/')
                            'b' -> sb.append('\b')
                            'f' -> sb.append('\u000C')
                            'n' -> sb.append('\n')
                            'r' -> sb.append('\r')
                            't' -> sb.append('\t')
                            'u' -> {
                                if (i + 4 > s.length) throw ParseException("Bad unicode escape")
                                val hex = s.substring(i, i + 4)
                                val code = hex.toIntOrNull(16) ?: throw ParseException("Bad unicode escape")
                                sb.append(code.toChar())
                                i += 4
                            }
                            else -> throw ParseException("Bad escape '\\$e'")
                        }
                    }
                    else -> sb.append(c)
                }
            }
        }

        private fun num(): Any {
            val start = i
            if (s[i] == '-') i++
            while (i < s.length && s[i] in '0'..'9') i++
            var isFloat = false
            if (i < s.length && s[i] == '.') {
                isFloat = true
                i++
                while (i < s.length && s[i] in '0'..'9') i++
            }
            if (i < s.length && (s[i] == 'e' || s[i] == 'E')) {
                isFloat = true
                i++
                if (i < s.length && (s[i] == '+' || s[i] == '-')) i++
                while (i < s.length && s[i] in '0'..'9') i++
            }
            val raw = s.substring(start, i)
            if (!isFloat) raw.toLongOrNull()?.let { return it }
            return raw.toDoubleOrNull() ?: throw ParseException("Bad number '$raw'")
        }
    }
}
