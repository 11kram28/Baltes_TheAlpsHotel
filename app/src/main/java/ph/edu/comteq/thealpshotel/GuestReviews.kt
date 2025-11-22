package ph.edu.comteq.thealpshotel

data class GuestReviews(
    val ratings_categories: List<Map<String, Double>>,
    val reviews_objects: List<ReviewObject>
)