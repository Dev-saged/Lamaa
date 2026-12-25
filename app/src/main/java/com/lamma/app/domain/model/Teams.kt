package com.lamma.app.domain.model

/** فريق [side]: المقعد نفسه وشريكه المقابل. اسم الشريك قد يكون فارغاً. */
fun teamNames(names: List<String>, side: Int): List<String> =
    listOf(names[side], names[side + 2]).filter { it.isNotBlank() }

/** الصيغة المخزّنة لاسم الفريق. */
fun teamLabel(names: List<String>, side: Int): String = teamNames(names, side).joinToString(" & ")

/** طرنيب شراكة بطلب واحد للفريق، بخلاف 400 حيث يطلب كل لاعب. */
fun GameRulesConfig.bidsAsTeam(type: GameType): Boolean =
    !type.isTrix && isPartnership && type != GameType.TARNEEB_400 && type != GameType.TARNEEB_SYRIAN_41
