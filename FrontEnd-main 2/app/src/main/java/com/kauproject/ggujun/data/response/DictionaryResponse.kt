package com.kauproject.ggujun.data.response

data class DictionaryResponse(
    val channel: Channel
)

data class Channel(
    val title: String,
    val link: String,
    val description: String,
    val lastBuildDate: String,
    val total: Int,
    val start: Int,
    val num: Int,
    val numSense: Int,
    val item: List<Item>
)

data class Item(
    val word: String,
    val supNo: String,
    val sense: Sense // ✅ 단일 객체로 변경
)

data class Sense(
    val senseNo: String,
    val definition: String,
    val pos: String,
    val link: String,
    val type: String,
    val cat: String,
    val origin: String,
    val syntacticArgument: String,
    val syntacticAnnotation: String
)

data class ErrorResponse(
    val error: ErrorDetails
)

data class ErrorDetails(
    val error_code: String,
    val message: String
)