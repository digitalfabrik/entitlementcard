package app.ehrenamtskarte.backend.db.columns

import org.jetbrains.exposed.v1.core.Column
import org.jetbrains.exposed.v1.core.Table

interface EnumerationWithDbValue {
    val dbValue: String
}

/**
 * Creates a column of type [T] where `T` is an enumeration with a `dbValue` property.
 */
inline fun <reified T> Table.enumerationByValue(
    name: String,
): Column<T> where T : Enum<T>, T : EnumerationWithDbValue {
    val constants = enumValues<T>()
    val byDbValue = constants.associateBy { it.dbValue }

    require(byDbValue.size == constants.size) {
        "Duplicate dbValue in ${T::class.simpleName}"
    }

    return customEnumeration(
        name = name,
        sql = "VARCHAR",
        fromDb = {
            byDbValue[it as String]
                ?: error("Unknown ${T::class.simpleName} dbValue '$it' in column '$name'")
        },
        toDb = { it.dbValue },
    )
}
