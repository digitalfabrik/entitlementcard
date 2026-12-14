package app.ehrenamtskarte.backend.graphql.application.types.primitives

import app.ehrenamtskarte.backend.graphql.application.types.JsonField
import app.ehrenamtskarte.backend.graphql.application.types.Type
import app.ehrenamtskarte.backend.graphql.exceptions.InvalidJsonException
import com.expediagroup.graphql.generator.annotations.GraphQLDescription
import kotlinx.datetime.LocalDate

@GraphQLDescription("A local date in the format yyyy-MM-dd")
data class DateInput(val date: String) {
    init {
        try {
            LocalDate.parse(date)
        } catch (e: IllegalArgumentException) {
            throw InvalidJsonException("Invalid date format.")
        }
    }

    fun getDate(): LocalDate = LocalDate.parse(date)

    fun toJsonField(fieldName: String): JsonField = JsonField(fieldName, Type.Date, date)
}
