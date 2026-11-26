package com.example.roomlibrary.console

object TestScript {
    val commands = listOf(
        "add author|Лев Толстой|Россия",
        "add author|Фёдор Достоевский|Россия",
        "add author|Джейн Остин|Великобритания",
        "add book|1|Война и мир|1869|1225|PAPER",
        "add book|1|Анна Каренина|1878|864|PAPER",
        "add book|2|Преступление и наказание|1866|671|PAPER",
        "add book|3|Гордость и предубеждение|1813|432|EBOOK",
        "addmany authors|Джордж Оруэлл,Великобритания;Агата Кристи,Великобритания",
        "addmany books|4,1984,1949,328,PAPER;5,Убийство в Восточном экспрессе,1934,256,EBOOK",
        "list",
        "find 1 1850",
        "stat",
        "join",
        "update book|1|1|Война и мир (обновлённое издание)|1869|1225|PAPER",
        "delete book|9999",
        "add author||Россия",
        "delete author|5",
        "list",
        "seed1000 1",
        "find 1 1900",
        "stat"
    )
}
