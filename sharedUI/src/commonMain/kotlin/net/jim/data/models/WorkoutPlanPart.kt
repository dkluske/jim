package net.jim.data.models

import kotlinx.datetime.DayOfWeek
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import net.jim.sqldelight.Workout_plan_parts
import kotlin.uuid.Uuid

@Serializable
@SerialName("WorkoutPlanPart")
data class WorkoutPlanPart(
    override val id: Uuid,
    val workoutPlanId: Uuid,
    val name: String,
    val quantity: Int,
    val isFlexible: Boolean,
    val fixedDays: Set<DayOfWeek>,
    val exercises: List<WorkoutPlanExercise>
) : Entity<Uuid, Workout_plan_parts> {
    override fun toDB(): Workout_plan_parts {
        return Workout_plan_parts(
            id = id,
            name = name,
            workout_plan_id = workoutPlanId,
            quantity = if (isFlexible) quantity.toLong() else 100L + fixedDays.sumOf { 1 shl it.ordinal },
            exercises = exercises
        )
    }

    companion object : EntityConvertable<Workout_plan_parts, WorkoutPlanPart> {
        override fun fromDB(db: Workout_plan_parts): WorkoutPlanPart {
            return WorkoutPlanPart(
                id = db.id,
                workoutPlanId = db.workout_plan_id,
                name = db.name,
                quantity = if (db.quantity in 1..7) db.quantity.toInt() else 1,
                isFlexible = db.quantity < 100,
                fixedDays = if (db.quantity >= 100) DayOfWeek.entries.filter { db.quantity.toInt() - 100 and (1 shl it.ordinal) != 0 }
                    .toSet() else emptySet(),
                exercises = db.exercises
            )
        }
    }
}
