package com.github.slavikjunior.utils

fun String.filterCyrillic(): String = filter { it !in 'Ѐ'..'ӿ' }