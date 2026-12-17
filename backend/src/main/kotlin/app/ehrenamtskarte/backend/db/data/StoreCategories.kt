package app.ehrenamtskarte.backend.db.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Store categories with their ids in [app.ehrenamtskarte.backend.db.entities.Categories]
 */
@Serializable
enum class StoreCategories(val id: Int) {
    @SerialName("vehicles")
    Vehicles(0),

    @SerialName("multimedia")
    Multimedia(1),

    @SerialName("health_sports_wellness")
    HealthSportsWellness(2),

    @SerialName("education_culture_entertainment")
    EducationCultureEntertainment(3),

    @SerialName("services_finances")
    ServicesFinances(4),

    @SerialName("fashion_beauty")
    FashionBeauty(5),

    @SerialName("living_home_garden")
    LivingHomeGarden(6),

    @SerialName("leisure_travel_accommodation")
    LeisureTravelAccommodation(7),

    @SerialName("food_drinks_gastronomy")
    FoodDrinksGastronomy(8),

    @SerialName("other")
    Other(9),

    @SerialName("lunch_tables")
    LunchTables(10),

    @SerialName("clothing_second_hand")
    ClothingSecondHand(11),

    @SerialName("culture_museums_leisure")
    CultureMuseumsLeisure(12),

    @SerialName("education")
    Education(13),

    @SerialName("cinemas_theaters_concerts")
    CinemasTheatersConcerts(14),

    @SerialName("pharmacies_health")
    PharmaciesHealth(15),

    @SerialName("digital_participation")
    DigitalParticipation(16),

    @SerialName("sports_exercise_dance")
    SportsExerciseDance(17),

    @SerialName("mobility")
    Mobility(18),
    ;

    companion object {
        fun fromId(id: Int): StoreCategories? = entries.find { it.id == id }
    }
}
