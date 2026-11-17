package cstjean.mobile2.mobile2_tp1.database

import cstjean.mobile2.mobile2_tp1.data.Exercise
import cstjean.mobile2.mobile2_tp1.data.Session
import cstjean.mobile2.mobile2_tp1.database.entity.ExerciseEntity
import cstjean.mobile2.mobile2_tp1.database.entity.SessionEntity
import cstjean.mobile2.mobile2_tp1.database.relation.SessionWithExercises
import cstjean.mobile2.mobile2_tp1.network.MoveBaseExerciseDto

/** Convertit une séance Room et ses exercices en modèle utilisé par l'application. */
fun SessionWithExercises.toModel(): Session = Session(
    id = session.id,
    title = session.title,
    type = session.type,
    place = session.place,
    isOutside = session.isOutside,
    intensity = session.intensity,
    note = session.note,
    completed = session.completed,
    isFavorite = session.isFavorite,
    scheduledAt = session.scheduledAt,
    isReminderEnabled = session.isReminderEnabled,
    isReminderSent = session.isReminderSent,
    distanceMeters = session.distanceMeters,
    duration = session.duration,
    exercises = exercises.map { it.toModel() }
)

/** Convertit un modèle de séance en entité Room, sans ses exercices associés. */
fun Session.toEntity(): SessionEntity = SessionEntity(
    id = id,
    title = title,
    type = type,
    place = place,
    isOutside = isOutside,
    intensity = intensity,
    note = note,
    completed = completed,
    isFavorite = isFavorite,
    scheduledAt = scheduledAt,
    isReminderEnabled = isReminderEnabled,
    isReminderSent = isReminderSent,
    distanceMeters = distanceMeters,
    duration = duration
)

/** Convertit une entité Room d'exercice en modèle utilisé par l'application. */
fun ExerciseEntity.toModel(): Exercise = Exercise(
    id = id,
    title = title,
    moveBaseId = moveBaseId,
    category = category,
    equipment = equipment,
    target = target,
    muscleGroup = muscleGroup,
    secondaryMuscles = secondaryMuscles,
    instructionSteps = instructionSteps,
    imageUrl = imageUrl,
    gifUrl = gifUrl,
    sets = sets,
    reps = reps,
    load = load,
    completed = completed
)

/**
 * Convertit un modèle d'exercice en entité Room rattachée à une séance.
 *
 * @param sessionId Identifiant de la séance propriétaire de l'exercice.
 */
fun Exercise.toEntity(sessionId: Int): ExerciseEntity = ExerciseEntity(
    id = id,
    sessionId = sessionId,
    title = title,
    moveBaseId = moveBaseId,
    category = category,
    equipment = equipment,
    target = target,
    muscleGroup = muscleGroup,
    secondaryMuscles = secondaryMuscles,
    instructionSteps = instructionSteps,
    imageUrl = imageUrl,
    gifUrl = gifUrl,
    sets = sets,
    reps = reps,
    load = load,
    completed = completed
)

/** Convertit un exercice reçu de MoveBase en modèle utilisé par l'application. */
fun MoveBaseExerciseDto.toModel(): Exercise = Exercise(
    title = name.trim(),
    moveBaseId = id,
    category = category,
    equipment = equipment,
    target = target,
    muscleGroup = muscleGroup,
    secondaryMuscles = secondaryMuscles,
    instructionSteps = instructionSteps,
    imageUrl = imageUrl,
    gifUrl = gifUrl
)
